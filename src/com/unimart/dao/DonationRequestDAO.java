package com.unimart.dao;

import com.unimart.model.DonationRequest;
import com.unimart.model.Request;
import com.unimart.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for managing Donation Requests.
 * Demonstrates JDBC transaction management for donation handovers.
 * Covers: Lectures 38–42 — PreparedStatement, ResultSet mapping, Transactions.
 */
public class DonationRequestDAO {

    public int save(DonationRequest request) throws SQLException {
        String sql = "INSERT INTO donation_requests (product_id, requester_id, message, status) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, request.getProductId());
            stmt.setInt(2, request.getRequesterId());
            stmt.setString(3, request.getMessage());
            stmt.setString(4, request.getStatus().name());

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

    public boolean hasPendingRequest(int productId, int requesterId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM donation_requests WHERE product_id = ? AND requester_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.setInt(2, requesterId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public Optional<DonationRequest> findById(int requestId) throws SQLException {
        String sql = "SELECT dr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM donation_requests dr " +
                     "JOIN products p ON dr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON dr.requester_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE dr.request_id = ?";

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

    public List<DonationRequest> findBySellerId(int sellerId) throws SQLException {
        List<DonationRequest> list = new ArrayList<>();
        String sql = "SELECT dr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM donation_requests dr " +
                     "JOIN products p ON dr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON dr.requester_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE p.seller_id = ? AND dr.status = 'PENDING' " +
                     "ORDER BY dr.request_id ASC";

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

    public List<DonationRequest> findByRequesterId(int requesterId) throws SQLException {
        List<DonationRequest> list = new ArrayList<>();
        String sql = "SELECT dr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM donation_requests dr " +
                     "JOIN products p ON dr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON dr.requester_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE dr.requester_id = ? " +
                     "ORDER BY dr.request_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requesterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToRequest(rs));
                }
            }
        }
        return list;
    }

    public boolean rejectRequest(int requestId) throws SQLException {
        String sql = "UPDATE donation_requests SET status = 'REJECTED' WHERE request_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Atomically accepts donation request and marks product as DONATED.
     * Rejects all other competing pending claims.
     */
    public boolean acceptDonationWithTransaction(int requestId, int productId) throws SQLException {
        String updateReqSql = "UPDATE donation_requests SET status = 'ACCEPTED' WHERE request_id = ? AND status = 'PENDING'";
        String updateProdSql = "UPDATE products SET status = 'DONATED' WHERE product_id = ? AND status = 'AVAILABLE'";
        String rejectOthersSql = "UPDATE donation_requests SET status = 'REJECTED' WHERE product_id = ? AND request_id != ? AND status = 'PENDING'";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int updated;
            try (PreparedStatement stmtReq = conn.prepareStatement(updateReqSql)) {
                stmtReq.setInt(1, requestId);
                updated = stmtReq.executeUpdate();
            }

            if (updated == 0) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement stmtProd = conn.prepareStatement(updateProdSql)) {
                stmtProd.setInt(1, productId);
                stmtProd.executeUpdate();
            }

            try (PreparedStatement stmtReject = conn.prepareStatement(rejectOthersSql)) {
                stmtReject.setInt(1, productId);
                stmtReject.setInt(2, requestId);
                stmtReject.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    private DonationRequest mapResultSetToRequest(ResultSet rs) throws SQLException {
        DonationRequest dr = new DonationRequest();
        dr.setRequestId(rs.getInt("request_id"));
        dr.setProductId(rs.getInt("product_id"));
        dr.setRequesterId(rs.getInt("requester_id"));
        dr.setMessage(rs.getString("message"));
        dr.setStatus(Request.RequestStatus.valueOf(rs.getString("status")));
        dr.setCreatedAt(rs.getTimestamp("created_at"));
        dr.setUpdatedAt(rs.getTimestamp("updated_at"));

        try {
            dr.setProductName(rs.getString("product_name"));
            dr.setCategoryName(rs.getString("category_name"));
            dr.setRequesterName(rs.getString("requester_name"));
            dr.setRequesterEmail(rs.getString("requester_email"));
            dr.setOwnerId(rs.getInt("owner_id"));
            dr.setOwnerName(rs.getString("owner_name"));
            dr.setOwnerEmail(rs.getString("owner_email"));
        } catch (SQLException ignored) {
        }

        return dr;
    }
}
