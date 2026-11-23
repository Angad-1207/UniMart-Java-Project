package com.unimart.service;

import com.unimart.dao.PurchaseRequestDAO;
import com.unimart.exception.InvalidRequestException;
import com.unimart.exception.ProductNotFoundException;
import com.unimart.model.Notification;
import com.unimart.model.Product;
import com.unimart.model.PurchaseRequest;
import com.unimart.model.Request;
import com.unimart.model.Student;
import com.unimart.util.NotificationProcessor;
import com.unimart.util.Result;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service managing the BUY workflow, approval flows, and transaction notifications.
 * Covers: Lectures 7–8 (Inheritance & Polymorphism via Request/PurchaseRequest),
 * Lecture 15 (InvalidRequestException), and Lectures 26–33 (Notification Processor Integration).
 */
public class PurchaseService {

    private final PurchaseRequestDAO purchaseRequestDAO;
    private final ProductService productService;
    private final NotificationProcessor notificationProcessor;

    public PurchaseService(PurchaseRequestDAO purchaseRequestDAO,
                           ProductService productService,
                           NotificationProcessor notificationProcessor) {
        this.purchaseRequestDAO = purchaseRequestDAO;
        this.productService = productService;
        this.notificationProcessor = notificationProcessor;
    }

    /**
     * Submits a purchase request for an available product.
     * Enforces marketplace business rules:
     * 1. Cannot buy own product.
     * 2. Cannot buy sold or removed product.
     * 3. Cannot submit duplicate pending requests.
     */
    public Result<PurchaseRequest> submitPurchaseRequest(int productId, Student buyer) {
        if (buyer == null) {
            return Result.failure("You must be logged in to buy products.");
        }

        try {
            Product product = productService.getProductById(productId);

            // Rule 1: Cannot buy own listing
            if (product.getSellerId() == buyer.getStudentId()) {
                throw new InvalidRequestException("You cannot purchase your own product!");
            }

            // Rule 2: Must be available and for sale
            if (product.getStatus() != Product.Status.AVAILABLE) {
                return Result.failure("This product is no longer available (Status: " + product.getStatus() + ").");
            }
            if (product.getListingType() != Product.ListingType.SELL) {
                return Result.failure("This product is listed for " + product.getListingType() + ", not for SALE.");
            }

            // Rule 3: Check duplicate pending request
            if (purchaseRequestDAO.hasPendingRequest(productId, buyer.getStudentId())) {
                return Result.failure("You already have an active pending purchase request for this product.");
            }

            PurchaseRequest req = new PurchaseRequest();
            req.setProductId(productId);
            req.setBuyerId(buyer.getStudentId());
            req.setStatus(Request.RequestStatus.PENDING);

            int reqId = purchaseRequestDAO.save(req);
            if (reqId > 0) {
                req.setRequestId(reqId);

                // Produce notification for Seller (Producer-Consumer, Lectures 26–33)
                if (notificationProcessor != null) {
                    Notification sellerNotice = new Notification(
                            product.getSellerId(),
                            "New purchase request for '" + product.getName() + "' from " + buyer.getName() + " (" + buyer.getEmail() + ").",
                            Notification.NotificationType.PURCHASE
                    );
                    notificationProcessor.enqueue(sellerNotice);
                }

                return Result.success(req, "Purchase request submitted successfully! Awaiting seller approval.");
            } else {
                return Result.failure("Failed to record purchase request.");
            }
        } catch (ProductNotFoundException e) {
            return Result.failure(e.getMessage());
        } catch (InvalidRequestException e) {
            return Result.failure("Invalid Request: " + e.getMessage());
        } catch (SQLException e) {
            return Result.failure("Database error: " + e.getMessage());
        }
    }

    /**
     * Seller views incoming purchase requests for their listed products.
     */
    public List<PurchaseRequest> getIncomingRequests(int sellerId) {
        try {
            return purchaseRequestDAO.findBySellerId(sellerId);
        } catch (SQLException e) {
            System.err.println("Error fetching incoming purchase requests: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Buyer views their own purchase history.
     */
    public List<PurchaseRequest> getBuyerHistory(int buyerId) {
        try {
            return purchaseRequestDAO.findByBuyerId(buyerId);
        } catch (SQLException e) {
            System.err.println("Error fetching buyer history: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Seller accepts a purchase request, marking product as SOLD atomically via ACID transaction.
     */
    public Result<Void> acceptPurchaseRequest(int requestId, Student seller) {
        try {
            Optional<PurchaseRequest> reqOpt = purchaseRequestDAO.findById(requestId);
            if (reqOpt.isEmpty()) {
                return Result.failure("Purchase request #" + requestId + " not found.");
            }

            PurchaseRequest req = reqOpt.get();
            Product product = productService.getProductById(req.getProductId());

            if (product.getSellerId() != seller.getStudentId()) {
                return Result.failure("Unauthorized: You are not the seller of this product.");
            }

            boolean success = purchaseRequestDAO.acceptPurchaseWithTransaction(requestId, product.getProductId());
            if (success) {
                // Enqueue notification for buyer
                if (notificationProcessor != null) {
                    Notification buyerNotice = new Notification(
                            req.getBuyerId(),
                            "Congratulations! Your purchase request for '" + product.getName() + "' was ACCEPTED by " + seller.getName() + ".",
                            Notification.NotificationType.PURCHASE
                    );
                    notificationProcessor.enqueue(buyerNotice);
                }
                return Result.success(null, "Purchase request accepted! The product is now marked as SOLD.");
            } else {
                return Result.failure("Failed to accept request. Product may already be sold.");
            }
        } catch (Exception e) {
            return Result.failure("Error accepting purchase request: " + e.getMessage());
        }
    }

    /**
     * Seller rejects a purchase request.
     */
    public Result<Void> rejectPurchaseRequest(int requestId, Student seller) {
        try {
            Optional<PurchaseRequest> reqOpt = purchaseRequestDAO.findById(requestId);
            if (reqOpt.isEmpty()) {
                return Result.failure("Purchase request not found.");
            }

            PurchaseRequest req = reqOpt.get();
            Product product = productService.getProductById(req.getProductId());

            if (product.getSellerId() != seller.getStudentId()) {
                return Result.failure("Unauthorized: You are not the seller of this product.");
            }

            boolean rejected = purchaseRequestDAO.rejectRequest(requestId);
            if (rejected) {
                if (notificationProcessor != null) {
                    Notification buyerNotice = new Notification(
                            req.getBuyerId(),
                            "Your purchase request for '" + product.getName() + "' was declined by the seller.",
                            Notification.NotificationType.PURCHASE
                    );
                    notificationProcessor.enqueue(buyerNotice);
                }
                return Result.success(null, "Purchase request rejected.");
            } else {
                return Result.failure("Failed to reject request. It may no longer be pending.");
            }
        } catch (Exception e) {
            return Result.failure("Error rejecting request: " + e.getMessage());
        }
    }
}
