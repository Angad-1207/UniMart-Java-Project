package com.unimart.model;

import java.sql.Timestamp;

/**
 * Abstract base class for all marketplace transactions/requests.
 * Covers: Lectures 7–10 — Inheritance, Polymorphism, Abstraction, Abstract Methods.
 */
public abstract class Request {

    public enum RequestStatus {
        PENDING, ACCEPTED, REJECTED
    }

    protected int requestId;
    protected int productId;
    protected String productName;
    protected String categoryName;
    protected int requesterId;
    protected String requesterName;
    protected String requesterEmail;
    protected int ownerId;
    protected String ownerName;
    protected String ownerEmail;
    protected RequestStatus status;
    protected Timestamp createdAt;
    protected Timestamp updatedAt;

    public Request() {
        this.status = RequestStatus.PENDING;
    }

    public Request(int requestId, int productId, int requesterId, RequestStatus status,
                   Timestamp createdAt, Timestamp updatedAt) {
        this.requestId = requestId;
        this.productId = productId;
        this.requesterId = requesterId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Abstract method demonstrating Abstraction & Polymorphism (Lectures 7–10)
    public abstract String getRequestType();

    public abstract String getRequestSummary();

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(int requesterId) {
        this.requesterId = requesterId;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getRequesterEmail() {
        return requesterEmail;
    }

    public void setRequesterEmail(String requesterEmail) {
        this.requesterEmail = requesterEmail;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }

    @Override
    public String toString() {
        return String.format("[%s #%d] Product #%d by Requester #%d [%s]",
                getRequestType(), requestId, productId, requesterId, status);
    }
}
