package com.unimart.service;

import com.unimart.dao.DonationRequestDAO;
import com.unimart.exception.InvalidRequestException;
import com.unimart.exception.ProductNotFoundException;
import com.unimart.model.DonationRequest;
import com.unimart.model.Notification;
import com.unimart.model.Product;
import com.unimart.model.Request;
import com.unimart.model.Student;
import com.unimart.util.NotificationProcessor;
import com.unimart.util.Result;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service managing the DONATE workflow, community giveaways, and non-profit product claims.
 * Covers: Lectures 7–8 (Inheritance & Polymorphism), Lecture 15 (Custom Exceptions),
 * Lectures 26–33 (Notification Processor Integration).
 */
public class DonationService {

    private final DonationRequestDAO donationRequestDAO;
    private final ProductService productService;
    private final NotificationProcessor notificationProcessor;

    public DonationService(DonationRequestDAO donationRequestDAO,
                           ProductService productService,
                           NotificationProcessor notificationProcessor) {
        this.donationRequestDAO = donationRequestDAO;
        this.productService = productService;
        this.notificationProcessor = notificationProcessor;
    }

    /**
     * Submits a claim for a donated item.
     */
    public Result<DonationRequest> submitDonationRequest(int productId, Student requester, String message) {
        if (requester == null) {
            return Result.failure("You must be logged in to claim donated products.");
        }

        try {
            Product product = productService.getProductById(productId);

            // Cannot claim own donation
            if (product.getSellerId() == requester.getStudentId()) {
                throw new InvalidRequestException("You cannot request your own donation listing!");
            }

            if (product.getStatus() != Product.Status.AVAILABLE) {
                return Result.failure("This donation item is no longer available (Status: " + product.getStatus() + ").");
            }
            if (product.getListingType() != Product.ListingType.DONATE) {
                return Result.failure("This item is not listed as a donation.");
            }

            if (donationRequestDAO.hasPendingRequest(productId, requester.getStudentId())) {
                return Result.failure("You have already submitted a request for this donated item.");
            }

            DonationRequest req = new DonationRequest();
            req.setProductId(productId);
            req.setRequesterId(requester.getStudentId());
            req.setMessage(message != null ? message.trim() : "");
            req.setStatus(Request.RequestStatus.PENDING);

            int reqId = donationRequestDAO.save(req);
            if (reqId > 0) {
                req.setRequestId(reqId);

                // Notify donor
                if (notificationProcessor != null) {
                    Notification donorNotice = new Notification(
                            product.getSellerId(),
                            "Someone requested your donation: '" + product.getName() + "' by " + requester.getName() + " (\"" + message + "\").",
                            Notification.NotificationType.DONATION
                    );
                    notificationProcessor.enqueue(donorNotice);
                }

                return Result.success(req, "Donation request submitted! Awaiting donor approval.");
            } else {
                return Result.failure("Failed to record donation request.");
            }
        } catch (ProductNotFoundException e) {
            return Result.failure(e.getMessage());
        } catch (InvalidRequestException e) {
            return Result.failure("Invalid Request: " + e.getMessage());
        } catch (SQLException e) {
            return Result.failure("Database error: " + e.getMessage());
        }
    }

    public List<DonationRequest> getIncomingRequests(int donorId) {
        try {
            return donationRequestDAO.findBySellerId(donorId);
        } catch (SQLException e) {
            System.err.println("Error fetching donation requests: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<DonationRequest> getRequesterHistory(int requesterId) {
        try {
            return donationRequestDAO.findByRequesterId(requesterId);
        } catch (SQLException e) {
            System.err.println("Error fetching donation history: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public Result<Void> acceptDonationRequest(int requestId, Student donor) {
        try {
            Optional<DonationRequest> reqOpt = donationRequestDAO.findById(requestId);
            if (reqOpt.isEmpty()) {
                return Result.failure("Donation request #" + requestId + " not found.");
            }

            DonationRequest req = reqOpt.get();
            Product product = productService.getProductById(req.getProductId());

            if (product.getSellerId() != donor.getStudentId()) {
                return Result.failure("Unauthorized: You do not own this donation listing.");
            }

            boolean success = donationRequestDAO.acceptDonationWithTransaction(requestId, product.getProductId());
            if (success) {
                if (notificationProcessor != null) {
                    Notification requesterNotice = new Notification(
                            req.getRequesterId(),
                            "Great news! Your request for donated item '" + product.getName() + "' was ACCEPTED by " + donor.getName() + "!",
                            Notification.NotificationType.DONATION
                    );
                    notificationProcessor.enqueue(requesterNotice);
                }
                return Result.success(null, "Donation handover confirmed! Product marked as DONATED.");
            } else {
                return Result.failure("Failed to complete donation. Item may already be assigned.");
            }
        } catch (Exception e) {
            return Result.failure("Error accepting donation: " + e.getMessage());
        }
    }

    public Result<Void> rejectDonationRequest(int requestId, Student donor) {
        try {
            Optional<DonationRequest> reqOpt = donationRequestDAO.findById(requestId);
            if (reqOpt.isEmpty()) {
                return Result.failure("Donation request not found.");
            }

            DonationRequest req = reqOpt.get();
            Product product = productService.getProductById(req.getProductId());

            if (product.getSellerId() != donor.getStudentId()) {
                return Result.failure("Unauthorized: You do not own this donation listing.");
            }

            boolean rejected = donationRequestDAO.rejectRequest(requestId);
            if (rejected) {
                if (notificationProcessor != null) {
                    Notification notice = new Notification(
                            req.getRequesterId(),
                            "Your request for donated item '" + product.getName() + "' was not accepted by the donor.",
                            Notification.NotificationType.DONATION
                    );
                    notificationProcessor.enqueue(notice);
                }
                return Result.success(null, "Donation request rejected.");
            } else {
                return Result.failure("Failed to reject donation request.");
            }
        } catch (Exception e) {
            return Result.failure("Error rejecting donation request: " + e.getMessage());
        }
    }
}
