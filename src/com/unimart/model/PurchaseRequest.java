package com.unimart.model;

import java.sql.Timestamp;

/**
 * Model class for Purchase Requests.
 * Extends Request to demonstrate Inheritance and Polymorphism.
 * Covers: Lectures 7–8 — Inheritance, Method Overriding (Polymorphism).
 */
public class PurchaseRequest extends Request {
    private double offeredPrice;

    public PurchaseRequest() {
        super();
    }

    public PurchaseRequest(int requestId, int productId, int buyerId, RequestStatus status,
                           Timestamp createdAt, Timestamp updatedAt) {
        super(requestId, productId, buyerId, status, createdAt, updatedAt);
    }

    @Override
    public String getRequestType() {
        return "PURCHASE";
    }

    @Override
    public String getRequestSummary() {
        return String.format("Purchase Request #%d | Product: %s | Buyer: %s | Seller: %s | Status: %s",
                requestId, productName != null ? productName : ("#" + productId),
                requesterName != null ? requesterName : ("ID:" + requesterId),
                ownerName != null ? ownerName : ("ID:" + ownerId), status);
    }

    public int getBuyerId() {
        return requesterId;
    }

    public void setBuyerId(int buyerId) {
        this.requesterId = buyerId;
    }

    public double getOfferedPrice() {
        return offeredPrice;
    }

    public void setOfferedPrice(double offeredPrice) {
        this.offeredPrice = offeredPrice;
    }
}
