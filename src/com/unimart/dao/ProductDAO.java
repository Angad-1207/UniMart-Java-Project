package com.unimart.dao;

import com.unimart.model.Product;
import com.unimart.util.DatabaseConnection;

import java.sql.*;
import java.util.*;

/**
 * Data Access Object for Product entities.
 * Implements CRUD, complex queries, category caching, and collections integration.
 * Covers: Lectures 38–42 (JDBC PreparedStatement, ResultSet, CRUD),
 * Lectures 16–21 (ArrayList, LinkedHashSet, TreeSet, HashMap).
 */
public class ProductDAO {

    /**
     * Inserts a new product into the database.
     */
    public int save(Product product) throws SQLException {
        String sql = "INSERT INTO products (seller_id, category_id, name, description, price, " +
                     "rental_price_per_day, condition_type, listing_type, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, product.getSellerId());
            stmt.setInt(2, product.getCategoryId());
            stmt.setString(3, product.getName());
            stmt.setString(4, product.getDescription());
            stmt.setDouble(5, product.getPrice());

            if (product.getRentalPricePerDay() != null) {
                stmt.setDouble(6, product.getRentalPricePerDay());
            } else {
                stmt.setNull(6, Types.DECIMAL);
            }

            stmt.setString(7, product.getCondition().name());
            stmt.setString(8, product.getListingType().name());
            stmt.setString(9, product.getStatus().name());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    product.setProductId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    /**
     * Finds product by primary key ID.
     */
    public Optional<Product> findById(int productId) throws SQLException {
        String sql = "SELECT p.*, c.name AS category_name, s.name AS seller_name, s.email AS seller_email " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON p.seller_id = s.student_id " +
                     "WHERE p.product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduct(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Finds all AVAILABLE products.
     * Demonstrates: Lecture 16 — ArrayList.
     */
    public List<Product> findAllAvailable() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.name AS category_name, s.name AS seller_name, s.email AS seller_email " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON p.seller_id = s.student_id " +
                     "WHERE p.status = 'AVAILABLE' " +
                     "ORDER BY p.product_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToProduct(rs));
            }
        }
        return list;
    }

    /**
     * Finds all products listed by a specific seller.
     */
    public List<Product> findBySellerId(int sellerId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.name AS category_name, s.name AS seller_name, s.email AS seller_email " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "JOIN students s ON p.seller_id = s.student_id " +
                     "WHERE p.seller_id = ? AND p.status != 'REMOVED' " +
                     "ORDER BY p.product_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sellerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToProduct(rs));
                }
            }
        }
        return list;
    }

    /**
     * Updates editable product details.
     */
    public boolean update(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, " +
                     "rental_price_per_day = ?, condition_type = ?, category_id = ? " +
                     "WHERE product_id = ? AND seller_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setDouble(3, product.getPrice());

            if (product.getRentalPricePerDay() != null) {
                stmt.setDouble(4, product.getRentalPricePerDay());
            } else {
                stmt.setNull(4, Types.DECIMAL);
            }

            stmt.setString(5, product.getCondition().name());
            stmt.setInt(6, product.getCategoryId());
            stmt.setInt(7, product.getProductId());
            stmt.setInt(8, product.getSellerId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Updates product availability status.
     */
    public boolean updateStatus(int productId, Product.Status status) throws SQLException {
        String sql = "UPDATE products SET status = ? WHERE product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setInt(2, productId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Soft-deletes a product by marking it as REMOVED.
     */
    public boolean delete(int productId, int sellerId) throws SQLException {
        String sql = "UPDATE products SET status = 'REMOVED' WHERE product_id = ? AND seller_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.setInt(2, sellerId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Returns a HashMap of Category ID to Category Name.
     * Demonstrates: Lecture 20 — HashMap.
     */
    public Map<Integer, String> getCategoryMap() throws SQLException {
        Map<Integer, String> categoryMap = new HashMap<>();
        String sql = "SELECT category_id, name FROM categories ORDER BY category_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categoryMap.put(rs.getInt("category_id"), rs.getString("name"));
            }
        }
        return categoryMap;
    }

    /**
     * Returns a LinkedHashSet of category names preserving insertion order.
     * Demonstrates: Lecture 19 — LinkedHashSet.
     */
    public Set<String> getCategoriesLinkedHashSet() throws SQLException {
        Set<String> categorySet = new LinkedHashSet<>();
        String sql = "SELECT name FROM categories ORDER BY category_id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categorySet.add(rs.getString("name"));
            }
        }
        return categorySet;
    }

    /**
     * Returns a TreeSet of unique available product prices for dynamic price range filtering.
     * Demonstrates: Lecture 19 — TreeSet (automatic sorted unique set).
     */
    public TreeSet<Double> getAvailablePricesTreeSet() throws SQLException {
        TreeSet<Double> priceTree = new TreeSet<>();
        String sql = "SELECT DISTINCT price FROM products WHERE status = 'AVAILABLE' AND price > 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                priceTree.add(rs.getDouble("price"));
            }
        }
        return priceTree;
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setSellerId(rs.getInt("seller_id"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));

        double rentalPrice = rs.getDouble("rental_price_per_day");
        if (!rs.wasNull()) {
            p.setRentalPricePerDay(rentalPrice);
        } else {
            p.setRentalPricePerDay(null);
        }

        p.setCondition(Product.Condition.valueOf(rs.getString("condition_type")));
        p.setListingType(Product.ListingType.valueOf(rs.getString("listing_type")));
        p.setStatus(Product.Status.valueOf(rs.getString("status")));
        p.setCreatedAt(rs.getTimestamp("created_at"));

        // Joined columns
        try {
            p.setCategoryName(rs.getString("category_name"));
            p.setSellerName(rs.getString("seller_name"));
            p.setSellerEmail(rs.getString("seller_email"));
        } catch (SQLException ignored) {
            // Joined columns optional if query doesn't include them
        }

        return p;
    }
}
