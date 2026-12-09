package com.unimart.dao;

import com.unimart.model.RentalRequest;
import com.unimart.model.Request;
import com.unimart.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for managing Rental Requests and scheduling validation.
 * Covers: Lectures 38–42 — PreparedStatement, Date types, Transaction handling.
 */
public class RentalRequestDAO {

    public int save(RentalRequest request) throws SQLException {
        String sql = "INSERT INTO rental_requests (product_id, renter_id, start_date, end_date, total_cost, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, request.getProductId());
            stmt.setInt(2, request.getRenterId());
            stmt.setDate(3, request.getStartDate());
            stmt.setDate(4, request.getEndDate());
            stmt.setDouble(5, request.getTotalCost());
            stmt.setString(6, request.getStatus().name());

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
     * Checks if there are any conflicting ACCEPTED rental bookings for this product
     * within the requested date window.
     */
    public boolean hasConflictingRental(int productId, Date start, Date end) throws SQLException {
        String sql = "SELECT COUNT(*) FROM rental_requests " +
                     "WHERE product_id = ? AND status = 'ACCEPTED' " +
                     "AND (start_date <= ? AND end_date >= ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.setDate(2, end);
            stmt.setDate(3, start);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public Optional<RentalRequest> findById(int requestId) throws SQLException {
        String sql = "SELECT rr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM rental_requests rr " +
                     "JOIN products p ON rr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON rr.renter_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE rr.request_id = ?";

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

    public List<RentalRequest> findBySellerId(int sellerId) throws SQLException {
        List<RentalRequest> list = new ArrayList<>();
        String sql = "SELECT rr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM rental_requests rr " +
                     "JOIN products p ON rr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON rr.renter_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE p.seller_id = ? AND rr.status = 'PENDING' " +
                     "ORDER BY rr.request_id ASC";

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

    public List<RentalRequest> findByRenterId(int renterId) throws SQLException {
        List<RentalRequest> list = new ArrayList<>();
        String sql = "SELECT rr.*, p.name AS product_name, c.name AS category_name, " +
                     "s.name AS requester_name, s.email AS requester_email, " +
                     "owner.student_id AS owner_id, owner.name AS owner_name, owner.email AS owner_email " +
                     "FROM rental_requests rr " +
                     "JOIN products p ON rr.product_id = p.product_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON rr.renter_id = s.student_id " +
                     "JOIN students owner ON p.seller_id = owner.student_id " +
                     "WHERE rr.renter_id = ? " +
                     "ORDER BY rr.request_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, renterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToRequest(rs));
                }
            }
        }
        return list;
    }

    public boolean rejectRequest(int requestId) throws SQLException {
        String sql = "UPDATE rental_requests SET status = 'REJECTED' WHERE request_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, requestId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Accepts rental request with transaction to ensure atomicity.
     */
    public boolean acceptRentalWithTransaction(int requestId, int productId) throws SQLException {
        String updateRequestSql = "UPDATE rental_requests SET status = 'ACCEPTED' WHERE request_id = ? AND status = 'PENDING'";
        String updateProductSql = "UPDATE products SET status = 'RENTED' WHERE product_id = ? AND status = 'AVAILABLE'";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            int reqUpdated;
            try (PreparedStatement stmtReq = conn.prepareStatement(updateRequestSql)) {
                stmtReq.setInt(1, requestId);
                reqUpdated = stmtReq.executeUpdate();
            }

            if (reqUpdated == 0) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement stmtProd = conn.prepareStatement(updateProductSql)) {
                stmtProd.setInt(1, productId);
                stmtProd.executeUpdate();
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

    private RentalRequest mapResultSetToRequest(ResultSet rs) throws SQLException {
        RentalRequest rr = new RentalRequest();
        rr.setRequestId(rs.getInt("request_id"));
        rr.setProductId(rs.getInt("product_id"));
        rr.setRenterId(rs.getInt("renter_id"));
        rr.setStartDate(rs.getDate("start_date"));
        rr.setEndDate(rs.getDate("end_date"));
        rr.setTotalCost(rs.getDouble("total_cost"));
        rr.setStatus(Request.RequestStatus.valueOf(rs.getString("status")));
        rr.setCreatedAt(rs.getTimestamp("created_at"));
        rr.setUpdatedAt(rs.getTimestamp("updated_at"));

        try {
            rr.setProductName(rs.getString("product_name"));
            rr.setCategoryName(rs.getString("category_name"));
            rr.setRequesterName(rs.getString("requester_name"));
            rr.setRequesterEmail(rs.getString("requester_email"));
            rr.setOwnerId(rs.getInt("owner_id"));
            rr.setOwnerName(rs.getString("owner_name"));
            rr.setOwnerEmail(rs.getString("owner_email"));
        } catch (SQLException ignored) {
        }

        return rr;
    }
}
