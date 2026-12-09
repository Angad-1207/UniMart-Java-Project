package com.unimart.model;

import com.unimart.console.ConsoleUI;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model class for Rental Requests.
 * Extends Request to demonstrate Inheritance, date handling, and cost computation.
 * Covers: Lectures 7–8 — Inheritance, Polymorphism.
 */
public class RentalRequest extends Request {
    private Date startDate;
    private Date endDate;
    private double totalCost;

    public RentalRequest() {
        super();
    }

    public RentalRequest(int requestId, int productId, int renterId, Date startDate, Date endDate,
                         double totalCost, RequestStatus status, Timestamp createdAt, Timestamp updatedAt) {
        super(requestId, productId, renterId, status, createdAt, updatedAt);
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalCost = totalCost;
    }

    @Override
    public String getRequestType() {
        return "RENTAL";
    }

    @Override
    public String getRequestSummary() {
        return String.format("Rental Request #%d | Product: %s | Renter: %s | Owner: %s | Period: %s to %s | Total: Rs.%.2f | Status: %s",
                requestId, productName != null ? productName : ("#" + productId),
                requesterName != null ? requesterName : ("ID:" + requesterId),
                ownerName != null ? ownerName : ("ID:" + ownerId),
                ConsoleUI.formatDate(startDate), ConsoleUI.formatDate(endDate), totalCost, status);
    }

    public int getRenterId() {
        return requesterId;
    }

    public void setRenterId(int renterId) {
        this.requesterId = renterId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }
}
