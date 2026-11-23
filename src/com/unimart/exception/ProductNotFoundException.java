package com.unimart.exception;

/**
 * Custom unchecked exception thrown when a product cannot be found.
 * Covers: Lecture 15 — Unchecked (runtime) exceptions.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }

    public ProductNotFoundException(int productId) {
        super("Product with ID " + productId + " not found.");
    }
}
