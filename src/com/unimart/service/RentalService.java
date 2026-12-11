package com.unimart.service;

import com.unimart.console.ConsoleUI;
import com.unimart.dao.RentalRequestDAO;
import com.unimart.exception.InvalidRequestException;
import com.unimart.exception.ProductNotFoundException;
import com.unimart.model.Notification;
import com.unimart.model.Product;
import com.unimart.model.RentalRequest;
import com.unimart.model.Request;
import com.unimart.model.Student;
import com.unimart.util.InputValidator;
import com.unimart.util.NotificationProcessor;
import com.unimart.util.Result;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service managing the RENT workflow, rental date validation, daily price calculations,
 * and conflict prevention.
 * Covers: Lectures 7–8 (Inheritance & Polymorphism), Lecture 15 (Exceptions),
 * Lectures 26–33 (Notification Processor Integration).
 */
public class RentalService {

    private final RentalRequestDAO rentalRequestDAO;
    private final ProductService productService;
    private final NotificationProcessor notificationProcessor;

    public RentalService(RentalRequestDAO rentalRequestDAO,
                         ProductService productService,
                         NotificationProcessor notificationProcessor) {
        this.rentalRequestDAO = rentalRequestDAO;
        this.productService = productService;
        this.notificationProcessor = notificationProcessor;
    }

    /**
     * Submits a rental request after computing total cost and verifying availability.
     */
    public Result<RentalRequest> submitRentalRequest(int productId, Student renter,
                                                     LocalDate startDate, LocalDate endDate) {
        if (renter == null) {
            return Result.failure("You must be logged in to rent products.");
        }

        // Validate rental dates (InputValidator)
        if (!InputValidator.isValidRentalDates(startDate, endDate)) {
            return Result.failure("Invalid rental period! Start date must be today or later, and end date must be after start date.");
        }

        try {
            Product product = productService.getProductById(productId);

            // Cannot rent own product
            if (product.getSellerId() == renter.getStudentId()) {
                throw new InvalidRequestException("You cannot rent your own product!");
            }

            if (product.getStatus() != Product.Status.AVAILABLE) {
                return Result.failure("Product is currently not available for rent (Status: " + product.getStatus() + ").");
            }
            if (product.getListingType() != Product.ListingType.RENT) {
                return Result.failure("This product is not listed for rent.");
            }

            // Calculate total days and cost
            long days = ChronoUnit.DAYS.between(startDate, endDate);
            if (days <= 0) days = 1;

           double ratePerDay = product.getRentalPricePerDay() != null
        ? product.getRentalPricePerDay() : 0.0;

if (!InputValidator.isValidPrice(ratePerDay) || ratePerDay <= 0.0) {
    return Result.failure("Invalid rental price. Please contact the product owner.");
}

double totalCost = ratePerDay * days;

            Date sqlStart = Date.valueOf(startDate);
            Date sqlEnd = Date.valueOf(endDate);

            // Check for booking schedule conflicts
            if (rentalRequestDAO.hasConflictingRental(productId, sqlStart, sqlEnd)) {
                return Result.failure("This item is already booked by another student during the selected dates.");
            }

            RentalRequest req = new RentalRequest();
            req.setProductId(productId);
            req.setRenterId(renter.getStudentId());
            req.setStartDate(sqlStart);
            req.setEndDate(sqlEnd);
            req.setTotalCost(totalCost);
            req.setStatus(Request.RequestStatus.PENDING);

            int reqId = rentalRequestDAO.save(req);
            if (reqId > 0) {
                req.setRequestId(reqId);

                // Notify seller
                if (notificationProcessor != null) {
                    Notification notice = new Notification(
                            product.getSellerId(),
                            "New rental request for '" + product.getName() + "' from " + renter.getName() +
                            " (" + ConsoleUI.formatDate(startDate) + " to " + ConsoleUI.formatDate(endDate) +
                            ", Total: Rs." + String.format("%.2f", totalCost) + ").",
                            Notification.NotificationType.RENTAL
                    );
                    notificationProcessor.enqueue(notice);
                }

                return Result.success(req, "Rental request submitted! Total cost for " + days + " days: Rs." + String.format("%.2f", totalCost));
            } else {
                return Result.failure("Failed to record rental request.");
            }
        } catch (ProductNotFoundException e) {
            return Result.failure(e.getMessage());
        } catch (InvalidRequestException e) {
            return Result.failure("Invalid Request: " + e.getMessage());
        } catch (SQLException e) {
            return Result.failure("Database error: " + e.getMessage());
        }
    }

    public List<RentalRequest> getIncomingRequests(int sellerId) {
        try {
            return rentalRequestDAO.findBySellerId(sellerId);
        } catch (SQLException e) {
            System.err.println("Error fetching rental requests: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<RentalRequest> getRenterHistory(int renterId) {
        try {
            return rentalRequestDAO.findByRenterId(renterId);
        } catch (SQLException e) {
            System.err.println("Error fetching renter history: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public Result<Void> acceptRentalRequest(int requestId, Student seller) {
        try {
            Optional<RentalRequest> reqOpt = rentalRequestDAO.findById(requestId);
            if (reqOpt.isEmpty()) {
                return Result.failure("Rental request #" + requestId + " not found.");
            }

            RentalRequest req = reqOpt.get();
            Product product = productService.getProductById(req.getProductId());

            if (product.getSellerId() != seller.getStudentId()) {
                return Result.failure("Unauthorized: You do not own this product.");
            }

            boolean success = rentalRequestDAO.acceptRentalWithTransaction(requestId, product.getProductId());
            if (success) {
                if (notificationProcessor != null) {
                    Notification renterNotice = new Notification(
                            req.getRenterId(),
                            "Your rental request for '" + product.getName() + "' (" + ConsoleUI.formatDate(req.getStartDate()) + " to " + ConsoleUI.formatDate(req.getEndDate()) + ") was ACCEPTED by " + seller.getName() + "!",
                            Notification.NotificationType.RENTAL
                    );
                    notificationProcessor.enqueue(renterNotice);
                }
                return Result.success(null, "Rental request accepted! The product is marked as RENTED.");
            } else {
                return Result.failure("Failed to accept rental. The product may no longer be available.");
            }
        } catch (Exception e) {
            return Result.failure("Error accepting rental request: " + e.getMessage());
        }
    }

    public Result<Void> rejectRentalRequest(int requestId, Student seller) {
        try {
            Optional<RentalRequest> reqOpt = rentalRequestDAO.findById(requestId);
            if (reqOpt.isEmpty()) {
                return Result.failure("Rental request not found.");
            }

            RentalRequest req = reqOpt.get();
            Product product = productService.getProductById(req.getProductId());

            if (product.getSellerId() != seller.getStudentId()) {
                return Result.failure("Unauthorized: You do not own this product.");
            }

            boolean rejected = rentalRequestDAO.rejectRequest(requestId);
            if (rejected) {
                if (notificationProcessor != null) {
                    Notification renterNotice = new Notification(
                            req.getRenterId(),
                            "Your rental request for '" + product.getName() + "' was declined by the owner.",
                            Notification.NotificationType.RENTAL
                    );
                    notificationProcessor.enqueue(renterNotice);
                }
                return Result.success(null, "Rental request rejected.");
            } else {
                return Result.failure("Failed to reject rental request.");
            }
        } catch (Exception e) {
            return Result.failure("Error rejecting rental request: " + e.getMessage());
        }
    }
}
