package com.unimart.model;

import java.sql.Timestamp;

/**
 * Model class for Student Notifications.
 * Implements Comparable to support PriorityQueue processing
 * where high-priority notification types (PURCHASE > RENTAL > DONATION > SYSTEM)
 * or timestamp ordering take precedence.
 * Covers: Lecture 22 — PriorityQueue, Lecture 24 — Comparable.
 */
public class Notification implements Comparable<Notification> {

    public enum NotificationType {
        PURCHASE(1),
        RENTAL(2),
        DONATION(3),
        SYSTEM(4);

        private final int priorityWeight; // Lower number = higher priority

        NotificationType(int priorityWeight) {
            this.priorityWeight = priorityWeight;
        }

        public int getPriorityWeight() {
            return priorityWeight;
        }
    }

    private int notificationId;
    private int studentId;
    private String message;
    private NotificationType type;
    private boolean read;
    private Timestamp createdAt;

    public Notification() {
        this.type = NotificationType.SYSTEM;
        this.read = false;
    }

    public Notification(int notificationId, int studentId, String message,
                        NotificationType type, boolean read, Timestamp createdAt) {
        this.notificationId = notificationId;
        this.studentId = studentId;
        this.message = message;
        this.type = type;
        this.read = read;
        this.createdAt = createdAt;
    }

    public Notification(int studentId, String message, NotificationType type) {
        this(0, studentId, message, type, false, new Timestamp(System.currentTimeMillis()));
    }

    /**
     * Comparable implementation for PriorityQueue processing:
     * Higher priority notification types (lower priorityWeight) come first.
     * Ties are broken by createdAt timestamp (earlier first).
     */
    @Override
    public int compareTo(Notification other) {
        if (other == null) return -1;
        int weightComparison = Integer.compare(this.type.getPriorityWeight(), other.type.getPriorityWeight());
        if (weightComparison != 0) {
            return weightComparison;
        }
        if (this.createdAt != null && other.createdAt != null) {
            return this.createdAt.compareTo(other.createdAt);
        }
        return Integer.compare(this.notificationId, other.notificationId);
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", type, message, read ? "Read" : "Unread");
    }
}
