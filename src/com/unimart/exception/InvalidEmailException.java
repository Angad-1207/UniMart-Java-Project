package com.unimart.exception;

/**
 * Custom checked exception thrown when an email fails validation.
 * Covers: Lecture 15 — Custom exceptions, checked exceptions, throw/throws.
 */
public class InvalidEmailException extends Exception {

    public InvalidEmailException(String message) {
        super(message);
    }

    public InvalidEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
