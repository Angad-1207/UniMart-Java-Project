
package com.unimart.util;

import com.unimart.dao.NotificationDAO;
import com.unimart.model.Notification;

import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * Background notification processor implementing the Producer-Consumer pattern.
 * Runs as a daemon worker thread, processing marketplace notifications from an
 * in-memory synchronized queue and persisting them into MySQL.
 *
 * Covers: Lectures 26–33 (Multithreading & Concurrency):
 * - Thread, Runnable, start(), run()
 * - Daemon thread configuration
 * - Thread priorities (NORM_PRIORITY vs MIN_PRIORITY)
 * - Thread lifecycle states (NEW, RUNNABLE, TIMED_WAITING, WAITING, TERMINATED)
 * - Critical section & intrinsic locks (synchronized blocks on shared queue)
 * - Guarded blocks pattern using wait(), notify(), notifyAll()
 * - sleep(), join(), interrupt() for thread lifecycle control
 * - PriorityQueue & LinkedList (Lectures 16–22)
 */
public class NotificationProcessor implements Runnable {

    // Shared thread-safe queue (Lecture 16: LinkedList as Queue, Lecture 31: Race Conditions)
    private final Queue<Notification> notificationQueue = new LinkedList<>();

    // Priority-based auxiliary queue (Lecture 22: PriorityQueue, Lecture 24: Comparable)
    private final PriorityQueue<Notification> priorityBuffer = new PriorityQueue<>();

    private final NotificationDAO notificationDAO;
    private volatile boolean running = true;
    private Thread workerThread;

    public NotificationProcessor(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    /**
     * Starts the background processor thread.
     * Sets daemon status and thread priority.
     */
    public synchronized void start() {
        if (workerThread == null) {
            workerThread = new Thread(this, "UniMart-Notification-Worker");
            // Lecture 30: Daemon threads & Thread priorities
            workerThread.setDaemon(true);
            workerThread.setPriority(Thread.NORM_PRIORITY - 1);
            workerThread.start();
        }
    }

    /**
     * Producer method: Enqueues a notification and wakes up waiting consumers.
     */
    public void enqueue(Notification notification) {
        if (notification == null) return;
        synchronized (notificationQueue) {
            notificationQueue.offer(notification);
            notificationQueue.notifyAll();
        }
    }

    /**
     * Consumer thread loop: Processes notifications from the shared queue.
     */
    @Override
    public void run() {
        while (running) {
            Notification item = null;

            synchronized (notificationQueue) {
                // Guarded block: wait until an item arrives or shutdown is requested
                while (notificationQueue.isEmpty() && running) {
                    try {
                        notificationQueue.wait(2000);
                    } catch (InterruptedException e) {
                        // Stop the worker cleanly when interrupted
                        running = false;
                        break;
                    }
                }

                if (!notificationQueue.isEmpty()) {
                    // Pull item into priority buffer to process highest priority first
                    while (!notificationQueue.isEmpty()) {
                        priorityBuffer.offer(notificationQueue.poll());
                    }
                }
            }

            // Process buffered notifications
            while (!priorityBuffer.isEmpty()) {
                item = priorityBuffer.poll();
                if (item != null && notificationDAO != null) {
                    try {
                        notificationDAO.save(item);
                    } catch (Exception e) {
                        System.err.println("[NotificationWorker] Failed to persist notification: " + e.getMessage());
                    }
                }
            }

            // Short sleep between processing cycles
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                running = false;
                break;
            }
        }

        // Drain any remaining items upon shutdown
        flushRemaining();
    }

    private void flushRemaining() {
        synchronized (notificationQueue) {
            while (!notificationQueue.isEmpty()) {
                Notification n = notificationQueue.poll();
                if (n != null && notificationDAO != null) {
                    try {
                        notificationDAO.save(n);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    /**
     * Gracefully stops the worker thread using interrupt() and join().
     */
    public void stop() {
        running = false;
        if (workerThread != null) {
            synchronized (notificationQueue) {
                notificationQueue.notifyAll();
            }
            workerThread.interrupt();
            try {
                workerThread.join(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Inspects worker thread state for syllabus verification.
     */
    public Thread.State getWorkerState() {
        if (workerThread == null) return Thread.State.NEW;
        return workerThread.getState();
    }

    public int getPendingCount() {
        synchronized (notificationQueue) {
            return notificationQueue.size();
        }
    }
}
