package com.unimart.dao;

import com.unimart.model.Product;
import com.unimart.model.PurchaseRequest;
import com.unimart.model.Request;
import com.unimart.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for managing Purchase Requests.
 * Demonstrates JDBC Transactions with setAutoCommit(false), commit(), and rollback().
 * Covers: Lectures 38–42 — JDBC PreparedStatements, ResultSets, Transaction Management.
 */
public class PurchaseRequestDAO {

    /**
     * Inserts a new purchase request.
     */
    public int save(PurchaseRequest request) throws SQLException {
        String sql = "INSERT INTO purchase_requests (product_id, buyer_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, request.getProductId());
            stmt.setInt(2, request.getBuyerId());
            stmt.setString(3, request.getStatus().name());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    request.setRequestId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    /**
     * Checks if a buyer already has an active PENDING request for a product.
     */
    public boolean hasPendingRequest(int productId, int buyerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM purchase_requests WHERE product_id = ? AND buyer_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.setInt(2, buyerId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public Optional<PurchaseRequest> findById(int requestId) throws SQLException {
        String sql = "SELECT pr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM purchase_requests pr " +
                     "JOIN products p ON pr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON pr.buyer_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE pr.request_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requestId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToRequest(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Finds incoming purchase requests for products owned by a seller.
     */
    public List<PurchaseRequest> findBySellerId(int sellerId) throws SQLException {
        List<PurchaseRequest> list = new ArrayList<>();
        String sql = "SELECT pr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM purchase_requests pr " +
                     "JOIN products p ON pr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON pr.buyer_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE p.seller_id = ? AND pr.status = 'PENDING' " +
                     "ORDER BY pr.request_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sellerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToRequest(rs));
                }
            }
        }
        return list;
    }

    /**
     * Finds purchase history initiated by a specific buyer.
     */
    public List<PurchaseRequest> findByBuyerId(int buyerId) throws SQLException {
        List<PurchaseRequest> list = new ArrayList<>();
        String sql = "SELECT pr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM purchase_requests pr " +
                     "JOIN products p ON pr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON pr.buyer_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE pr.buyer_id = ? " +
                     "ORDER BY pr.request_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, buyerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToRequest(rs));
                }
            }
        }
        return list;
    }

    /**
     * Rejects a purchase request.
     */
    public boolean rejectRequest(int requestId) throws SQLException {
        String sql = "UPDATE purchase_requests SET status = 'REJECTED' WHERE request_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Accepts a purchase request within a multi-step ACID transaction:
     * 1. Mark accepted request as ACCEPTED.
     * 2. Mark product status as SOLD.
     * 3. Mark all other competing PENDING requests for this product as REJECTED.
     * Demonstrates: Lecture 42 — JDBC Transaction Management (setAutoCommit(false), commit, rollback).
     */
    public boolean acceptPurchaseWithTransaction(int requestId, int productId) throws SQLException {
        String updateRequestSql = "UPDATE purchase_requests SET status = 'ACCEPTED' WHERE request_id = ? AND status = 'PENDING'";
        String updateProductSql = "UPDATE products SET status = 'SOLD' WHERE product_id = ? AND status = 'AVAILABLE'";
        String rejectOthersSql = "UPDATE purchase_requests SET status = 'REJECTED' WHERE product_id = ? AND request_id != ? AND status = 'PENDING'";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin Transaction (Lecture 42)

            // Step 1: Accept the selected request
            int updatedRequests;
            try (PreparedStatement stmtReq = conn.prepareStatement(updateRequestSql)) {
                stmtReq.setInt(1, requestId);
                updatedRequests = stmtReq.executeUpdate();
            }

            if (updatedRequests == 0) {
                conn.rollback(); // Rollback if request not found or not PENDING
                return false;
            }

            // Step 2: Mark product as SOLD
            int updatedProducts;
            try (PreparedStatement stmtProd = conn.prepareStatement(updateProductSql)) {
                stmtProd.setInt(1, productId);
                updatedProducts = stmtProd.executeUpdate();
            }

            if (updatedProducts == 0) {
                conn.rollback(); // Rollback if product wasn't AVAILABLE
                return false;
            }

            // Step 3: Reject all competing pending requests
            try (PreparedStatement stmtReject = conn.prepareStatement(rejectOthersSql)) {
                stmtReject.setInt(1, productId);
                stmtReject.setInt(2, requestId);
                stmtReject.executeUpdate();
            }

            conn.commit(); // Commit Transaction (Lecture 42)
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    System.err.println("Transaction rollback failed: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private PurchaseRequest mapResultSetToRequest(ResultSet rs) throws SQLException {
        PurchaseRequest pr = new PurchaseRequest();
        pr.setRequestId(rs.getInt("request_id"));
        pr.setProductId(rs.getInt("product_id"));
        pr.setBuyerId(rs.getInt("buyer_id"));
        pr.setStatus(Request.RequestStatus.valueOf(rs.getString("status")));
        pr.setCreatedAt(rs.getTimestamp("created_at"));
        pr.setUpdatedAt(rs.getTimestamp("updated_at"));

        try {
            pr.setProductName(rs.getString("product_name"));
            pr.setCategoryName(rs.getString("category_name"));
            pr.setRequesterName(rs.getString("requester_name"));
            pr.setRequesterEmail(rs.getString("requester_email"));
            pr.setOwnerId(rs.getInt("owner_id"));
            pr.setOwnerName(rs.getString("owner_name"));
            pr.setOwnerEmail(rs.getString("owner_email"));
        } catch (SQLException ignored) {
        }

        return pr;
    }
}
