package com.unimart.service;

import com.unimart.dao.StudentDAO;
import com.unimart.exception.DuplicateRegistrationException;
import com.unimart.exception.InvalidEmailException;
import com.unimart.model.Student;
import com.unimart.util.InputValidator;
import com.unimart.util.Result;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.Optional;

public class AuthService {

    private final StudentDAO studentDAO;
    private Student currentStudent;

    public AuthService(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    // Student Registration
    public Result<Student> register(String name, String email, String password)
            throws InvalidEmailException, DuplicateRegistrationException {

        if (!InputValidator.isValidName(name)) {
            return Result.failure(
                "Invalid name! Please enter between 2 and 100 alphabetical characters."
            );
        }

        String validatedEmail = InputValidator.validateChitkaraEmail(email);

        if (password == null || password.length() < 6) {
            return Result.failure(
                "Password must be at least 6 characters long."
            );
        }

        try {
            HashSet<String> existingEmails = studentDAO.getAllEmailsSet();

            if (existingEmails.contains(validatedEmail)) {
                throw new DuplicateRegistrationException(
                    "An account with this email already exists!"
                );
            }

            Student newStudent = new Student(
                name.trim(),
                validatedEmail,
                password
            );

            int id = studentDAO.save(newStudent);

            if (id > 0) {
                newStudent.setStudentId(id);

                return Result.success(
                    newStudent,
                    "Registration successful! Welcome to UniMart."
                );
            }

            return Result.failure(
                "Failed to save student record to database."
            );

        } catch (SQLException e) {
            return Result.failure(
                "Database error during registration: " + e.getMessage()
            );
        }
    }

    // Student Login
    public Result<Student> login(String email, String password) {

        if (email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {

            return Result.failure(
                "Email and password cannot be empty."
            );
        }

        try {
            String cleanEmail = email.trim().toLowerCase();

            Optional<Student> studentOpt =
                    studentDAO.findByEmail(cleanEmail);

            if (studentOpt.isEmpty()) {
                return Result.failure(
                    "No account found. Please register first."
                );
            }

            Student student = studentOpt.get();

            if (!password.equals(student.getPassword())) {
                return Result.failure(
                    "Incorrect password! Please try again."
                );
            }

            this.currentStudent = student;

            return Result.success(
                student,
                "Login successful! Welcome back, " + student.getName() + "."
            );

        } catch (SQLException e) {
            return Result.failure(
                "Database error during login: " + e.getMessage()
            );
        }
    }

    // Update Student Profile
    public Result<Student> updateProfile(
            int studentId, String newName, String newPassword) {

        if (!InputValidator.isValidName(newName)) {
            return Result.failure("Invalid name provided.");
        }

        try {
            Optional<Student> currentOpt =
                    studentDAO.findById(studentId);

            if (currentOpt.isEmpty()) {
                return Result.failure("Student not found.");
            }

            Student student = currentOpt.get();

            String password = student.getPassword();

            if (newPassword != null && !newPassword.trim().isEmpty()) {

                if (newPassword.length() < 6) {
                    return Result.failure(
                        "New password must be at least 6 characters."
                    );
                }

                password = newPassword;
            }

            boolean updated = studentDAO.updateProfile(
                studentId,
                newName.trim(),
                password
            );

            if (updated) {
                student.setName(newName.trim());
                student.setPassword(password);

                this.currentStudent = student;

                return Result.success(
                    student,
                    "Profile updated successfully."
                );
            }

            return Result.failure(
                "Failed to update profile in database."
            );

        } catch (SQLException e) {
            return Result.failure(
                "Database error during profile update: " + e.getMessage()
            );
        }
    }

    public Student getCurrentStudent() {
        return currentStudent;
    }

    public boolean isLoggedIn() {
        return currentStudent != null;
    }

    public void logout() {
        this.currentStudent = null;
    }
}
