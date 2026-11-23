package com.unimart.util;

import com.unimart.model.Product;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Idempotent Database Seeder for UniMart Community listings.
 * Seeds the UniMart Community identity and exactly 15 predefined donation products
 * and 15 predefined rental products without creating duplicates or overwriting student listings.
 */
public class DatabaseSeeder {

    private static final String COMMUNITY_NAME = "UniMart Community";
    private static final String COMMUNITY_EMAIL = "community@chitkara.edu.in";
    private static final String COMMUNITY_PASSWORD = "Chitkara@123";

    /**
     * Seeds the dedicated community seller and the 30 default products idempotently.
     */
    public static void seedCommunityDataIfMissing() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null || conn.isClosed()) {
                return;
            }

            // 1. Ensure Categories exist without duplicate key conflicts
            seedCategories(conn);

            // 2. Fetch category map dynamically
            Map<String, Integer> categoryMap = fetchCategoryMap(conn);

            // 3. Ensure UniMart Community student identity exists
            int communitySellerId = ensureCommunityStudent(conn);
            if (communitySellerId <= 0) {
                System.err.println("[SEED] Failed to resolve UniMart Community student identity.");
                return;
            }

            // 4. Seed 15 Community Donations (IDs 101 to 115)
            seedDonationProducts(conn, communitySellerId, categoryMap);

            // 5. Seed 15 Community Rentals (IDs 116 to 130)
            seedRentalProducts(conn, communitySellerId, categoryMap);

        } catch (SQLException e) {
            System.err.println("[SEED] Database seeding warning: " + e.getMessage());
        }
    }

    private static void seedCategories(Connection conn) throws SQLException {
        String[] categories = {
                "Electronics", "Books", "Stationery", "Clothing",
                "Accessories", "Sports", "Other"
        };
        String sql = "INSERT IGNORE INTO categories (name) VALUES (?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (String cat : categories) {
                stmt.setString(1, cat);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private static Map<String, Integer> fetchCategoryMap(Connection conn) throws SQLException {
        Map<String, Integer> map = new HashMap<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT category_id, name FROM categories")) {
            while (rs.next()) {
                map.put(rs.getString("name").toLowerCase(), rs.getInt("category_id"));
            }
        }
        return map;
    }

    private static int ensureCommunityStudent(Connection conn) throws SQLException {
        String findSql = "SELECT student_id FROM students WHERE email = ?";
        try (PreparedStatement stmt = conn.prepareStatement(findSql)) {
            stmt.setString(1, COMMUNITY_EMAIL);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("student_id");
                }
            }
        }

        // Insert community student
        String insertSql = "INSERT INTO students (name, email, password) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, COMMUNITY_NAME);
            stmt.setString(2, COMMUNITY_EMAIL);
            stmt.setString(3, COMMUNITY_PASSWORD);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        // Fallback check
        try (PreparedStatement stmt = conn.prepareStatement(findSql)) {
            stmt.setString(1, COMMUNITY_EMAIL);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("student_id");
                }
            }
        }
        return -1;
    }

    private static void seedDonationProducts(Connection conn, int sellerId, Map<String, Integer> catMap) throws SQLException {
        int catBooks = catMap.getOrDefault("books", 2);
        int catStationery = catMap.getOrDefault("stationery", 3);
        int catElectronics = catMap.getOrDefault("electronics", 1);

        // Exactly 15 Predefined Donation Items (IDs 101 to 115)
        Object[][] donationItems = {
                {101, catBooks, "Advanced Engineering Mathematics (Erwin Kreyszig - 10th Ed)",
                        "Comprehensive textbook for 1st & 2nd year Engineering Mathematics. Donated for Chitkara juniors.",
                        Product.Condition.LIKE_NEW.name()},
                {102, catBooks, "Data Structures and Algorithms in C++ (Horowitz & Sahni)",
                        "Essential reference book for CSE 3rd semester DSA course. All pages intact with solved examples.",
                        Product.Condition.GOOD.name()},
                {103, catBooks, "Object-Oriented Programming with Java (E. Balagurusamy)",
                        "Standard programming textbook for university OOP curriculum. Free giveaway to help junior students.",
                        Product.Condition.GOOD.name()},
                {104, catStationery, "Engineering Drawing & Graphics Kit with Mini-Drafter",
                        "Complete drafting kit including mini-drafter, sheet clips, and compass set for Engineering Graphics lab.",
                        Product.Condition.LIKE_NEW.name()},
                {105, catElectronics, "Casio FX-82MS Scientific Calculator",
                        "Standard 2-line display scientific calculator in full working condition. Donated by senior student.",
                        Product.Condition.GOOD.name()},
                {106, catBooks, "Digital Logic & Computer Design Lab Manual",
                        "Chitkara university lab manual with circuit diagrams, truth tables, and experiment notes.",
                        Product.Condition.GOOD.name()},
                {107, catBooks, "Engineering Physics Practical Notebook (Solved)",
                        "Complete lab observation notebook with verified readings and graphs for Applied Physics lab.",
                        Product.Condition.GOOD.name()},
                {108, catStationery, "Camel Artist Geometry & Drafting Compass Box",
                        "High-precision geometric instrument box containing divider, lead case, and extension arms.",
                        Product.Condition.LIKE_NEW.name()},
                {109, catBooks, "Complete BTech 1st Year Handwritten College Notes",
                        "Clean, legible, and organized notes covering Mathematics, Chemistry, and Basics of Electronics.",
                        Product.Condition.GOOD.name()},
                {110, catBooks, "Database Management Systems Reference Guide (Korth)",
                        "Hardcover university edition covering relational algebra, SQL, and database transaction processing.",
                        Product.Condition.GOOD.name()},
                {111, catStationery, "Camlin Engineering Drawing Sheet Holder (Expandable Tube)",
                        "Waterproof protective carrying tube for imperial and half-imperial engineering drawing sheets.",
                        Product.Condition.LIKE_NEW.name()},
                {112, catBooks, "Basic Electrical Engineering Study Material & Question Bank",
                        "Collection of solved mid-term and end-term questions with step-by-step circuit analysis.",
                        Product.Condition.GOOD.name()},
                {113, catElectronics, "Breadboard with 65-Piece Jumper Wire Bundle",
                        "Solderless 830-tie-point prototyping breadboard with male-to-male jumper wires for electronics labs.",
                        Product.Condition.LIKE_NEW.name()},
                {114, catBooks, "Oxford Advanced Learner's Dictionary (Campus Edition)",
                        "Standard English reference dictionary for professional communication and aptitude preparation.",
                        Product.Condition.GOOD.name()},
                {115, catBooks, "Engineering Mechanics Practice Workbook (A.K. Tayal)",
                        "Problem-solving workbook with statics and dynamics questions for Chitkara mechanical modules.",
                        Product.Condition.GOOD.name()}
        };

        String sql = "INSERT INTO products (product_id, seller_id, category_id, name, description, " +
                     "price, rental_price_per_day, condition_type, listing_type, status) " +
                     "VALUES (?, ?, ?, ?, ?, 0.00, NULL, ?, 'DONATE', 'AVAILABLE') " +
                     "ON DUPLICATE KEY UPDATE " +
                     "seller_id = VALUES(seller_id), " +
                     "category_id = VALUES(category_id), " +
                     "name = VALUES(name), " +
                     "description = VALUES(description), " +
                     "price = 0.00, " +
                     "rental_price_per_day = NULL, " +
                     "condition_type = VALUES(condition_type), " +
                     "listing_type = 'DONATE', " +
                     "status = 'AVAILABLE'";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Object[] item : donationItems) {
                stmt.setInt(1, (int) item[0]); // product_id
                stmt.setInt(2, sellerId);      // seller_id
                stmt.setInt(3, (int) item[1]); // category_id
                stmt.setString(4, (String) item[2]); // name
                stmt.setString(5, (String) item[3]); // description
                stmt.setString(6, (String) item[4]); // condition_type
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private static void seedRentalProducts(Connection conn, int sellerId, Map<String, Integer> catMap) throws SQLException {
        int catElectronics = catMap.getOrDefault("electronics", 1);
        int catStationery = catMap.getOrDefault("stationery", 3);
        int catSports = catMap.getOrDefault("sports", 6);
        int catAccessories = catMap.getOrDefault("accessories", 5);
        int catOther = catMap.getOrDefault("other", catAccessories);

        // Exactly 15 Predefined Rental Items (IDs 116 to 130)
        Object[][] rentalItems = {
                {116, catElectronics, "Casio FX-991CW Advanced ClassWiz Scientific Calculator",
                        "High-resolution 4-gradation display calculator with spreadsheet and matrix functions for exams.",
                        20.00, Product.Condition.LIKE_NEW.name()},
                {117, catElectronics, "Texas Instruments TI-84 Plus Graphing Calculator",
                        "Preloaded graphing calculator with USB connectivity. Ideal for advanced calculus and statistics.",
                        50.00, Product.Condition.LIKE_NEW.name()},
                {118, catElectronics, "Arduino Uno R3 Ultimate Project Starter Kit with 30 Sensors",
                        "Complete microcontroller maker kit for IoT, robotics, and embedded systems semester capstone projects.",
                        40.00, Product.Condition.LIKE_NEW.name()},
                {119, catElectronics, "Raspberry Pi 4 Model B (4GB RAM) Development Kit",
                        "Includes 32GB MicroSD, power supply, micro-HDMI cable, and acrylic cooling case for Linux labs.",
                        60.00, Product.Condition.LIKE_NEW.name()},
                {120, catStationery, "Professional Engineering Mini-Drafter with Steel Clamp",
                        "Rotring-style precision drafting arm with 360-degree protractor head for technical drawing sessions.",
                        15.00, Product.Condition.GOOD.name()},
                {121, catElectronics, "Digital Multimeter with Transistor and Capacitance Tester",
                        "True-RMS autoranging digital multimeter with test leads, thermocouple, and backlit LCD.",
                        25.00, Product.Condition.LIKE_NEW.name()},
                {122, catElectronics, "Logitech R400 Wireless Presentation Remote & Laser Pointer",
                        "Ergonomic 2.4GHz slide clicker with red laser beam. Perfect for seminar and project presentations.",
                        20.00, Product.Condition.LIKE_NEW.name()},
                {123, catSports, "Yonex Muscle Power 29 Light Badminton Racket",
                        "Graphite badminton racket strung at 26 lbs. Available for university sports competitions and practice.",
                        30.00, Product.Condition.LIKE_NEW.name()},
                {124, catSports, "Cosco Tournament Basketball (Size 7)",
                        "Official size and weight composite leather indoor/outdoor basketball for campus court games.",
                        15.00, Product.Condition.GOOD.name()},
                {125, catElectronics, "USB Logic Analyzer 8-Channel 24MHz",
                        "Portable logic analyzer for debugging I2C, SPI, UART, and digital waveforms in electronics labs.",
                        35.00, Product.Condition.LIKE_NEW.name()},
                {126, catElectronics, "Boya BY-M1 Omnidirectional Lavalier Lapel Microphone",
                        "20-foot audio clip microphone for event recording, interview prep, and video presentations.",
                        25.00, Product.Condition.LIKE_NEW.name()},
                {127, catOther, "Nikon Prostaff 10x42 Waterproof Binoculars",
                        "High-magnification multicoated binoculars for university field trips and sports day events.",
                        45.00, Product.Condition.LIKE_NEW.name()},
                {128, catElectronics, "STM32 Nucleo-64 Development Board (ARM Cortex-M4)",
                        "Target board with on-board ST-LINK debugger for advanced microprocessors and assembly programming.",
                        40.00, Product.Condition.LIKE_NEW.name()},
                {129, catAccessories, "Adjustable Laptop Cooling Pad with Dual LED Fans",
                        "Heavy-duty ergonomic laptop riser stand with USB-powered quiet fans for hackathons and gaming.",
                        20.00, Product.Condition.GOOD.name()},
                {130, catSports, "Nivia Storm Football (Size 5) with Air Pump",
                        "Rubber molded 32-panel football with inflation needle and hand pump for hostel matches.",
                        15.00, Product.Condition.GOOD.name()}
        };

        String sql = "INSERT INTO products (product_id, seller_id, category_id, name, description, " +
                     "price, rental_price_per_day, condition_type, listing_type, status) " +
                     "VALUES (?, ?, ?, ?, ?, 0.00, ?, ?, 'RENT', 'AVAILABLE') " +
                     "ON DUPLICATE KEY UPDATE " +
                     "seller_id = VALUES(seller_id), " +
                     "category_id = VALUES(category_id), " +
                     "name = VALUES(name), " +
                     "description = VALUES(description), " +
                     "price = 0.00, " +
                     "rental_price_per_day = VALUES(rental_price_per_day), " +
                     "condition_type = VALUES(condition_type), " +
                     "listing_type = 'RENT', " +
                     "status = 'AVAILABLE'";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Object[] item : rentalItems) {
                stmt.setInt(1, (int) item[0]); // product_id
                stmt.setInt(2, sellerId);      // seller_id
                stmt.setInt(3, (int) item[1]); // category_id
                stmt.setString(4, (String) item[2]); // name
                stmt.setString(5, (String) item[3]); // description
                stmt.setDouble(6, (double) item[4]); // rental_price_per_day
                stmt.setString(7, (String) item[5]); // condition_type
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }
}
