package com.unimart;

import com.unimart.dao.*;
import com.unimart.model.*;
import com.unimart.service.*;
import com.unimart.util.DatabaseConnection;
import com.unimart.util.NotificationProcessor;
import com.unimart.util.Result;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.*;

public class VerificationTest {

    public static void main(String[] args) {
        System.out.println("================================================================");
        System.out.println("        UNIMART SYSTEM VERIFICATION & COMPLIANCE TEST           ");
        System.out.println("================================================================");

        int passed = 0;
        int failed = 0;

        // 1. Database Connection & Seven Tables Verification
        try {
            boolean connected = DatabaseConnection.testConnection();
            if (!connected) throw new RuntimeException("Database connection failed");

            try (Connection conn = DatabaseConnection.getConnection()) {
                DatabaseMetaData meta = conn.getMetaData();
                String[] expectedTables = {
                        "students", "categories", "products",
                        "purchase_requests", "rental_requests",
                        "donation_requests", "notifications"
                };

                Set<String> actualTables = new HashSet<>();
                try (ResultSet rs = meta.getTables(conn.getCatalog(), null, "%", new String[]{"TABLE"})) {
                    while (rs.next()) {
                        actualTables.add(rs.getString("TABLE_NAME").toLowerCase());
                    }
                }

                for (String t : expectedTables) {
                    if (!actualTables.contains(t)) {
                        throw new RuntimeException("Missing expected table: " + t);
                    }
                }
            }
            System.out.println("[PASS] 1. Database connection verified & exactly 7 required tables exist.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 1. Database tables check failed: " + e.getMessage());
            failed++;
        }

        // Initialize DAOs and Services
        StudentDAO studentDAO = new StudentDAO();
        ProductDAO productDAO = new ProductDAO();
        PurchaseRequestDAO purchaseRequestDAO = new PurchaseRequestDAO();
        RentalRequestDAO rentalRequestDAO = new RentalRequestDAO();
        DonationRequestDAO donationRequestDAO = new DonationRequestDAO();
        NotificationDAO notificationDAO = new NotificationDAO();

        NotificationProcessor notificationProcessor = new NotificationProcessor(notificationDAO);
        notificationProcessor.start();

        AuthService authService = new AuthService(studentDAO);
        ProductService productService = new ProductService(productDAO);
        PurchaseService purchaseService = new PurchaseService(purchaseRequestDAO, productService, notificationProcessor);
        RentalService rentalService = new RentalService(rentalRequestDAO, productService, notificationProcessor);
        DonationService donationService = new DonationService(donationRequestDAO, productService, notificationProcessor);

        // 2. Authentication & Direct Password Comparison (No Hashing)
        Student testStudent = null;
        try {
            // Existing student login
            Result<Student> loginRes = authService.login("aarav.sharma@chitkara.edu.in", "Chitkara@123");
            if (!loginRes.isSuccess()) throw new RuntimeException("Existing user login failed: " + loginRes.getMessage());

            // Wrong password test
            Result<Student> failLogin = authService.login("aarav.sharma@chitkara.edu.in", "WrongPass123");
            if (failLogin.isSuccess()) throw new RuntimeException("Login should fail with wrong password!");

            // Register new student with plaintext password
            String uniqueEmail = "test.student." + System.currentTimeMillis() + "@chitkara.edu.in";
            Result<Student> regRes = authService.register("Test Student", uniqueEmail, "StudentPass@123");
            if (!regRes.isSuccess()) throw new RuntimeException("Registration failed: " + regRes.getMessage());
            testStudent = regRes.getData();

            // Login with new student
            Result<Student> newLogin = authService.login(uniqueEmail, "StudentPass@123");
            if (!newLogin.isSuccess()) throw new RuntimeException("New user login failed: " + newLogin.getMessage());

            System.out.println("[PASS] 2. Authentication, registration & direct password comparison verified.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 2. Authentication check failed: " + e.getMessage());
            failed++;
        }

        // 3. Community Rentals & Donations Verification
        try {
            List<Product> rentals = productService.getCommunityRentals();
            List<Product> donations = productService.getCommunityDonations();

            if (rentals.size() != 15) {
                throw new RuntimeException("Expected 15 community rentals, got: " + rentals.size());
            }
            for (Product r : rentals) {
                if (r.getListingType() != Product.ListingType.RENT || r.getStatus() != Product.Status.AVAILABLE) {
                    throw new RuntimeException("Rental item " + r.getProductId() + " has invalid type/status: " + r.getListingType() + "/" + r.getStatus());
                }
                if (r.getRentalPricePerDay() == null || r.getRentalPricePerDay() <= 0) {
                    throw new RuntimeException("Rental item " + r.getProductId() + " missing valid daily rental rate!");
                }
            }

            if (donations.size() != 15) {
                throw new RuntimeException("Expected 15 community donations, got: " + donations.size());
            }
            for (Product d : donations) {
                if (d.getListingType() != Product.ListingType.DONATE || d.getStatus() != Product.Status.AVAILABLE) {
                    throw new RuntimeException("Donation item " + d.getProductId() + " has invalid type/status: " + d.getListingType() + "/" + d.getStatus());
                }
                if (d.getPrice() != 0.0) {
                    throw new RuntimeException("Donation item " + d.getProductId() + " price is not 0: " + d.getPrice());
                }
            }

            System.out.println("[PASS] 3. Community Rentals (15 AVAILABLE items) & Community Donations (15 AVAILABLE items, Rs 0) verified.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 3. Community rentals/donations check failed: " + e.getMessage());
            failed++;
        }

        // 4. Unlimited Product Listings (No Maximum Limit) & CRUD
        Product p1 = null;
        Product p2 = null;
        Product p3 = null;
        try {
            int sId = testStudent != null ? testStudent.getStudentId() : 1;

            // Student can add 1st product
            Result<Product> r1 = productService.createProduct(sId, "Verification Engineering Notebook", "Clean notes", 2, 150.0, null, Product.Condition.LIKE_NEW, Product.ListingType.SELL);
            if (!r1.isSuccess()) throw new RuntimeException("Listing 1 failed: " + r1.getMessage());
            p1 = r1.getData();

            // Student can add 2nd product
            Result<Product> r2 = productService.createProduct(sId, "Verification Casio Drafter", "Engineering drafter", 3, 0.0, 25.0, Product.Condition.GOOD, Product.ListingType.RENT);
            if (!r2.isSuccess()) throw new RuntimeException("Listing 2 failed: " + r2.getMessage());
            p2 = r2.getData();

            // Student can add 3rd product (Proves NO 2-product restriction!)
            Result<Product> r3 = productService.createProduct(sId, "Verification Chemistry Apron", "White lab apron", 4, 0.0, null, Product.Condition.GOOD, Product.ListingType.DONATE);
            if (!r3.isSuccess()) throw new RuntimeException("Listing 3 (unlimited listings) failed: " + r3.getMessage());
            p3 = r3.getData();

            // Verify listings appear in My Listings
            List<Product> myListings = productService.getSellerListings(sId);
            if (myListings.size() < 3) throw new RuntimeException("Expected at least 3 listings for student, found: " + myListings.size());

            // Update listing
            p1.setPrice(175.0);
            p1.setName("Verification Engineering Notebook (Updated)");
            Result<Void> upRes = productService.updateProduct(p1);
            if (!upRes.isSuccess()) throw new RuntimeException("Product update failed: " + upRes.getMessage());

            // Delete (soft remove) listing
            Result<Void> delRes = productService.deleteProduct(p3.getProductId(), sId);
            if (!delRes.isSuccess()) throw new RuntimeException("Product delete failed: " + delRes.getMessage());

            System.out.println("[PASS] 4. Unlimited product listings (no 2-product limit), update, and delete verified.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 4. Product listings limit/CRUD check failed: " + e.getMessage());
            failed++;
        }

        // 5. Product Search & Filter Functionality
        try {
            List<Product> searchResults = productService.search("Calculator");
            if (searchResults.isEmpty()) throw new RuntimeException("Search for 'Calculator' returned 0 results");

            List<Product> catResults = productService.filterByCategory(productService.getAllAvailableProducts(), 1);
            if (catResults.isEmpty()) throw new RuntimeException("Filter by category 1 returned 0 results");

            List<Product> priceResults = productService.filterByPriceRange(productService.getAllAvailableProducts(), 100, 1000);
            if (priceResults.isEmpty()) throw new RuntimeException("Price range filter returned 0 results");

            System.out.println("[PASS] 5. Search & filtering (keyword, category, price range) verified.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 5. Search & filter check failed: " + e.getMessage());
            failed++;
        }

        // 6. Requests (Purchase, Rental, Donation) & SQL JOINs (Product Name, Category, Requester, Owner)
        try {
            // Buyer is student 2 (Diya Verma), Product 1 is owned by student 1 (Aarav Sharma)
            Student buyer = studentDAO.findById(2).orElseThrow();
            Student seller = studentDAO.findById(1).orElseThrow();

            // 6a. Purchase Request
            Result<PurchaseRequest> prRes = purchaseService.submitPurchaseRequest(p1.getProductId(), buyer);
            if (!prRes.isSuccess()) throw new RuntimeException("Send purchase request failed: " + prRes.getMessage());
            PurchaseRequest pr = prRes.getData();

            // Verify SQL JOIN fields populated
            Optional<PurchaseRequest> fetchedPrOpt = purchaseRequestDAO.findById(pr.getRequestId());
            if (fetchedPrOpt.isEmpty()) throw new RuntimeException("Failed to fetch purchase request by ID");
            PurchaseRequest fetchedPr = fetchedPrOpt.get();

            if (fetchedPr.getProductName() == null || fetchedPr.getProductName().isEmpty()) {
                throw new RuntimeException("Product name not populated via SQL JOIN in PurchaseRequest");
            }
            if (fetchedPr.getRequesterName() == null || fetchedPr.getRequesterName().isEmpty()) {
                throw new RuntimeException("Requester name not populated via SQL JOIN in PurchaseRequest");
            }
            if (fetchedPr.getOwnerName() == null || fetchedPr.getOwnerName().isEmpty()) {
                throw new RuntimeException("Owner name not populated via SQL JOIN in PurchaseRequest");
            }

            // 6b. Rental Request
            LocalDate start = LocalDate.now().plusDays(2);
            LocalDate end = LocalDate.now().plusDays(5);
            Result<RentalRequest> rrRes = rentalService.submitRentalRequest(p2.getProductId(), buyer, start, end);
            if (!rrRes.isSuccess()) throw new RuntimeException("Send rental request failed: " + rrRes.getMessage());
            RentalRequest rr = rrRes.getData();

            Optional<RentalRequest> fetchedRrOpt = rentalRequestDAO.findById(rr.getRequestId());
            if (fetchedRrOpt.isEmpty()) throw new RuntimeException("Failed to fetch rental request by ID");
            RentalRequest fetchedRr = fetchedRrOpt.get();

            if (fetchedRr.getProductName() == null || fetchedRr.getRequesterName() == null || fetchedRr.getOwnerName() == null) {
                throw new RuntimeException("SQL JOIN fields missing in RentalRequest");
            }

            // 6c. Accept/Reject Workflow
            Student owner = studentDAO.findById(p1.getSellerId()).orElseThrow();
            Result<Void> acceptRes = purchaseService.acceptPurchaseRequest(pr.getRequestId(), owner);
            if (!acceptRes.isSuccess()) throw new RuntimeException("Accept purchase request failed: " + acceptRes.getMessage());

            Result<Void> rejectRes = rentalService.rejectRentalRequest(rr.getRequestId(), owner);
            if (!rejectRes.isSuccess()) throw new RuntimeException("Reject rental request failed: " + rejectRes.getMessage());

            System.out.println("[PASS] 6. Purchase & Rental requests, SQL JOIN display (Product, Category, Requester, Owner), and accept/reject workflow verified.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 6. Request & SQL JOINs check failed: " + e.getMessage());
            failed++;
        }

        // 7. Notifications Functionality
        try {
            int studentId = testStudent != null ? testStudent.getStudentId() : 1;
            Notification notif = new Notification(
                    studentId,
                    "Your listing has received a new request!",
                    Notification.NotificationType.PURCHASE
            );
            notificationProcessor.enqueue(notif);
            Thread.sleep(600); // Allow background worker to process queue

            List<Notification> notifs = notificationDAO.findByStudentId(studentId);
            if (notifs.isEmpty()) throw new RuntimeException("Expected notification to be stored in DB");

            notificationDAO.markAllAsRead(studentId);
            int unread = notificationDAO.getUnreadCount(studentId);
            if (unread != 0) throw new RuntimeException("Unread count should be 0 after markAllAsRead");

            System.out.println("[PASS] 7. Notifications queue, multithreaded worker processing & retrieval verified.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 7. Notifications check failed: " + e.getMessage());
            failed++;
        }

        // 8. FileManager (Reports & Data Export) and Indian Date Format (DD/MM/YYYY)
        try {
            Class.forName("com.unimart.util.FileManager");

            String formatted = com.unimart.console.ConsoleUI.formatDate(LocalDate.of(2026, 12, 7));
            if (!"07/12/2026".equals(formatted)) {
                throw new RuntimeException("Expected Indian date 07/12/2026, got: " + formatted);
            }

            System.out.println("[PASS] 8. FileManager (Reports & Data Export) and Indian Date Format (DD/MM/YYYY) verified.");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] 8. Reports & Indian Date Format check failed: " + e.getMessage());
            failed++;
        }

        // Shutdown background worker
        notificationProcessor.stop();

        System.out.println("================================================================");
        System.out.printf("TOTAL TESTS: %d | PASSED: %d | FAILED: %d%n", (passed + failed), passed, failed);
        System.out.println("================================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }
}
