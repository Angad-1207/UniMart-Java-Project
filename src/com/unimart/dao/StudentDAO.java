package com.unimart.dao;

import com.unimart.model.Student;
import com.unimart.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public class StudentDAO {

    // Insert student
    public int save(Student student) throws SQLException {

        String sql = "INSERT INTO students (name, email, password) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, student.getName());
            stmt.setString(2, student.getEmail());
            stmt.setString(3, student.getPassword());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    student.setStudentId(id);
                    return id;
                }
            }
        }

        return -1;
    }

    // Find student using email
    public Optional<Student> findByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM students WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        }

        return Optional.empty();
    }

    // Find student using ID
    public Optional<Student> findById(int studentId) throws SQLException {

        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToStudent(rs));
                }
            }
        }

        return Optional.empty();
    }

    // Update student profile
    public boolean updateProfile(int studentId, String name,
                                 String password) throws SQLException {

        String sql = "UPDATE students SET name = ?, password = ? WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, password);
            stmt.setInt(3, studentId);

            return stmt.executeUpdate() > 0;
        }
    }

    // Get all student emails
    public HashSet<String> getAllEmailsSet() throws SQLException {

        HashSet<String> emailSet = new HashSet<>();

        String sql = "SELECT email FROM students";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                emailSet.add(rs.getString("email").toLowerCase());
            }
        }

        return emailSet;
    }

    // Get all students
    public List<Student> findAll() throws SQLException {

        List<Student> list = new ArrayList<>();

        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToStudent(rs));
            }
        }

        return list;
    }

    // Convert ResultSet into Student object
    private Student mapResultSetToStudent(ResultSet rs)
            throws SQLException {

        return new Student(
                rs.getInt("student_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getTimestamp("created_at")
        );
    }
}
