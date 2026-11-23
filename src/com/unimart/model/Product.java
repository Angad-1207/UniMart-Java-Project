package com.unimart.model;

import java.sql.Timestamp;

/**
 * Model class representing a Marketplace Product.
 * Implements Comparable to define natural sorting order by creation date (newest first).
 * Covers: Lectures 1–6 (OOP), Lecture 24 (Comparable & Sorting).
 */
public class Product implements Comparable<Product> {

    public enum Condition {
        NEW, LIKE_NEW, GOOD, USED
    }

    public enum ListingType {
        SELL, RENT, DONATE
    }

    public enum Status {
        AVAILABLE, SOLD, RENTED, DONATED, REMOVED
    }

    private int productId;
    private int sellerId;
    private String sellerName;
    private String sellerEmail;
    private int categoryId;
    private String categoryName;
    private String name;
    private String description;
    private double price;
    private Double rentalPricePerDay; // null for non-rentals
    private Condition condition;
    private ListingType listingType;
    private Status status;
    private Timestamp createdAt;

    public Product() {
        this.status = Status.AVAILABLE;
    }

    public Product(int productId, int sellerId, int categoryId, String name, String description,
                   double price, Double rentalPricePerDay, Condition condition,
                   ListingType listingType, Status status, Timestamp createdAt) {
        this.productId = productId;
        this.sellerId = sellerId;
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.rentalPricePerDay = rentalPricePerDay;
        this.condition = condition;
        this.listingType = listingType;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Natural ordering: newest products first (Lecture 24: Comparable)
    @Override
    public int compareTo(Product other) {
        if (other == null) return 1;
        if (this.createdAt == null && other.createdAt == null) {
            return Integer.compare(other.productId, this.productId);
        }
        if (this.createdAt == null) return -1;
        if (other.createdAt == null) return 1;
        return other.createdAt.compareTo(this.createdAt);
    }

    // Getters and Setters (Encapsulation)
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getSellerId() {
        return sellerId;
    }

    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }

    public String getSellerEmail() {
        return sellerEmail;
    }

    public void setSellerEmail(String sellerEmail) {
        this.sellerEmail = sellerEmail;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Double getRentalPricePerDay() {
        return rentalPricePerDay;
    }

    public void setRentalPricePerDay(Double rentalPricePerDay) {
        this.rentalPricePerDay = rentalPricePerDay;
    }

    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public ListingType getListingType() {
        return listingType;
    }

    public void setListingType(ListingType listingType) {
        this.listingType = listingType;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s) - Rs.%.2f [%s]", productId, name, listingType, price, status);
    }
}
