package com.unimart.util;

import com.unimart.exception.InvalidEmailException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Static utility for validating user inputs throughout UniMart.
 * Demonstrates extensive String manipulation, regex matching, and exception throwing.
 * Covers: Lectures 3–4 (Static methods), Lectures 11–13 (Strings, Immutability),
 * Lecture 15 (Exception Handling & Custom Exceptions).
 */
public class InputValidator {

    public static final String CHITKARA_DOMAIN = "@chitkara.edu.in";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@chitkara\\.edu\\.in$", Pattern.CASE_INSENSITIVE);

    private InputValidator() {
        // Utility class
    }

    /**
     * Sanitizes raw text input by trimming leading and trailing whitespace.
     * Covers: Lectures 11–13 (String immutability and methods).
     */
    public static String sanitizeInput(String input) {
        if (input == null) return "";
        return input.trim();
    }

    /**
     * Validates that an email strictly belongs to the Chitkara University domain.
     * Throws InvalidEmailException if validation fails.
     *
     * @param rawEmail input string
     * @return trimmed and lower-cased valid email
     * @throws InvalidEmailException if format or domain is invalid
     */
    public static String validateChitkaraEmail(String rawEmail) throws InvalidEmailException {
        if (rawEmail == null || rawEmail.trim().isEmpty()) {
            throw new InvalidEmailException("Email cannot be empty. Please enter your Chitkara University email.");
        }

        String email = rawEmail.trim().toLowerCase();

        // Check format
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            if (!email.contains("@")) {
                throw new InvalidEmailException("Invalid email format! Missing '@' symbol.");
            }
            if (!email.endsWith(CHITKARA_DOMAIN)) {
                String domain = email.substring(email.indexOf('@'));
                throw new InvalidEmailException("Domain '" + domain + "' rejected! UniMart is exclusively available to Chitkara University students (@chitkara.edu.in).");
            }
            throw new InvalidEmailException("Invalid email address syntax.");
        }

        return email;
    }

    /**
     * Non-throwing check for email validity.
     */
    public static boolean isValidEmail(String email) {
        try {
            validateChitkaraEmail(email);
            return true;
        } catch (InvalidEmailException e) {
            return false;
        }
    }

    /**
     * Validates a student name (2–100 non-blank characters, letters/spaces only).
     */
    public static boolean isValidName(String name) {
        if (name == null) return false;
        String clean = name.trim();
        return clean.length() >= 2 && clean.length() <= 100 && clean.matches("^[A-Za-z\\s.'-]+$");
    }

    /**
     * Validates product selling price (must be non-negative).
     */
    public static boolean isValidPrice(double price) {
        return price >= 0.0 && price <= 1000000.0;
    }

    /**
     * Validates rental dates:
     * 1. Start date must be today or in the future.
     * 2. End date must be strictly after the start date.
     */
    public static boolean isValidRentalDates(LocalDate start, LocalDate end) {
        if (start == null || end == null) return false;
        LocalDate today = LocalDate.now();
        return (!start.isBefore(today)) && end.isAfter(start);
    }

    /**
     * Validates menu choice bounds.
     */
    public static boolean isValidMenuChoice(int choice, int min, int max) {
        return choice >= min && choice <= max;
    }
}
