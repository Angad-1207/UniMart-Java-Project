package com.unimart.exception;

/**
 * Custom unchecked exception thrown for business-rule violations
 * such as buying your own product or submitting a duplicate request.
 * Covers: Lecture 15 — Unchecked (runtime) exceptions.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
