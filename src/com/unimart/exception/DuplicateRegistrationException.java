package com.unimart.exception;

/**
 * Custom checked exception thrown when a student tries to register
 * with an email that already exists in the system.
 * Covers: Lecture 15 — Custom exceptions, checked exceptions.
 */
public class DuplicateRegistrationException extends Exception {

    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
