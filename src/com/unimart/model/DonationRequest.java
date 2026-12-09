package com.unimart.model;

import java.sql.Timestamp;

/**
 * Model class for Donation Requests.
 * Extends Request to demonstrate Inheritance and Polymorphism.
 * Donations have zero price and require a statement of intent / message.
 * Covers: Lectures 7–8 — Inheritance, Polymorphism.
 */
public class DonationRequest extends Request {
    private String message;

    public DonationRequest() {
        super();
    }

    public DonationRequest(int requestId, int productId, int requesterId, String message,
                           RequestStatus status, Timestamp createdAt, Timestamp updatedAt) {
        super(requestId, productId, requesterId, status, createdAt, updatedAt);
        this.message = message;
    }

    @Override
    public String getRequestType() {
        return "DONATION";
    }

    @Override
    public String getRequestSummary() {
        return String.format("Donation Request #%d | Product: %s | Requester: %s | Donor: %s | Status: %s",
                requestId, productName != null ? productName : ("#" + productId),
                requesterName != null ? requesterName : ("ID:" + requesterId),
                ownerName != null ? ownerName : ("ID:" + ownerId),
                status);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
