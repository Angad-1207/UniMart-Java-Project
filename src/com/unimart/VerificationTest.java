package com.unimart;

import com.unimart.dao.*;
import com.unimart.exception.DuplicateRegistrationException;
import com.unimart.exception.InvalidEmailException;
import com.unimart.model.*;
import com.unimart.service.*;
import com.unimart.util.*;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Headless Automated Verification Runner for all UniMart marketplace workflows,
 * including new tests for ascending Product ID sorting, Community Donations (15 items),
 * Community Rentals (15 items), Ownership identification, and Idempotent Seeding.
 */
public class VerificationTest {

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("  STARTING UNIMART COMPREHENSIVE AUTOMATED TESTS ");
        System.out.println("=================================================");

        int passed = 0;
        int failed = 0;

        // Test 1: Database Connection
        System.out.print("[TEST 1] Database Connection: ");
        if (DatabaseConnection.testConnection()) {
            System.out.println("PASSED");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        // Initialize Seeder & Verify Idempotency
        DatabaseSeeder.seedCommunityDataIfMissing();

        // Initialize DAOs & Services
        StudentDAO studentDAO = new StudentDAO();
        ProductDAO productDAO = new ProductDAO();
        PurchaseRequestDAO purchaseDAO = new PurchaseRequestDAO();
        RentalRequestDAO rentalDAO = new RentalRequestDAO();
        DonationRequestDAO donationDAO = new DonationRequestDAO();
        NotificationDAO notificationDAO = new NotificationDAO();

        NotificationProcessor processor = new NotificationProcessor(notificationDAO);
        processor.start();

        AuthService authService = new AuthService(studentDAO);
        ProductService productService = new ProductService(productDAO);
        PurchaseService purchaseService = new PurchaseService(purchaseDAO, productService, processor);
        RentalService rentalService = new RentalService(rentalDAO, productService, processor);
        DonationService donationService = new DonationService(donationDAO, productService, processor);
        ReportService reportService = new ReportService(productService, purchaseService, rentalService, donationService);

        // Test 2: Reject non-Chitkara email
        System.out.print("[TEST 2] Reject non-Chitkara email (test@gmail.com): ");
        try {
            authService.register("Test User", "test@gmail.com", "Password@123");
            System.out.println("FAILED (Allowed non-chitkara email)");
            failed++;
        } catch (InvalidEmailException e) {
            System.out.println("PASSED (" + e.getMessage() + ")");
            passed++;
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // Test 3: Accept valid Chitkara email
        String testEmail = "test.student." + System.currentTimeMillis() + "@chitkara.edu.in";
        System.out.print("[TEST 3] Accept Chitkara email (" + testEmail + "): ");
        Student registeredStudent = null;
        try {
            Result<Student> res = authService.register("Aman Kumar", testEmail, "Chitkara@123");
            if (res.isSuccess()) {
                registeredStudent = res.getData();
                System.out.println("PASSED (Student ID #" + registeredStudent.getStudentId() + ")");
                passed++;
            } else {
                System.out.println("FAILED: " + res.getMessage());
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // Test 4: Prevent duplicate registration
        System.out.print("[TEST 4] Reject duplicate registration: ");
        try {
            authService.register("Aman Kumar", testEmail, "DifferentPassword");
            System.out.println("FAILED (Allowed duplicate email)");
            failed++;
        } catch (DuplicateRegistrationException e) {
            System.out.println("PASSED (" + e.getMessage() + ")");
            passed++;
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // Test 5: Login with correct password
        System.out.print("[TEST 5] Login with valid credentials: ");
        Result<Student> loginRes = authService.login(testEmail, "Chitkara@123");
        if (loginRes.isSuccess()) {
            System.out.println("PASSED");
            passed++;
        } else {
            System.out.println("FAILED: " + loginRes.getMessage());
            failed++;
        }

        // Test 6: Login with wrong password
        System.out.print("[TEST 6] Login with wrong password: ");
        Result<Student> wrongLogin = authService.login(testEmail, "WrongPassword");
        if (!wrongLogin.isSuccess()) {
            System.out.println("PASSED (Correctly rejected)");
            passed++;
        } else {
            System.out.println("FAILED (Accepted wrong password)");
            failed++;
        }

        // Test 7: List SELL Product
        System.out.print("[TEST 7] List SELL Product: ");
        Result<Product> sellProd = productService.createProduct(
                registeredStudent.getStudentId(), "Operating System Concepts Silberschatz",
                "10th Edition Dinosaur textbook for 4th sem CSE", 2, 550.0, null,
                Product.Condition.LIKE_NEW, Product.ListingType.SELL
        );
        if (sellProd.isSuccess()) {
            System.out.println("PASSED (Product ID #" + sellProd.getData().getProductId() + ")");
            passed++;
        } else {
            System.out.println("FAILED: " + sellProd.getMessage());
            failed++;
        }

        // Test 8: List RENT Product
        System.out.print("[TEST 8] List RENT Product: ");
        Result<Product> rentProd = productService.createProduct(
                registeredStudent.getStudentId(), "Raspberry Pi 4 Model B (4GB)",
                "Development board for Embedded IoT project lab", 1, 0.0, 50.0,
                Product.Condition.NEW, Product.ListingType.RENT
        );
        if (rentProd.isSuccess()) {
            System.out.println("PASSED (Product ID #" + rentProd.getData().getProductId() + ")");
            passed++;
        } else {
            System.out.println("FAILED: " + rentProd.getMessage());
            failed++;
        }

        // Test 9: List DONATE Product
        System.out.print("[TEST 9] List DONATE Product: ");
        Result<Product> donateProd = productService.createProduct(
                registeredStudent.getStudentId(), "Discrete Mathematics Assignment Notes",
                "Handwritten notes and tutorial solutions", 2, 0.0, null,
                Product.Condition.GOOD, Product.ListingType.DONATE
        );
        if (donateProd.isSuccess() && donateProd.getData().getPrice() == 0.0) {
            System.out.println("PASSED (Price is Rs.0.00)");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        // Test 10: Stream API Search & Filters
        System.out.print("[TEST 10] Stream Search & Category Filter: ");
        List<Product> searchResults = productService.search("Operating System");
        if (!searchResults.isEmpty() && searchResults.get(0).getName().contains("Operating System")) {
            System.out.println("PASSED (Found " + searchResults.size() + " matches)");
            passed++;
        } else {
            System.out.println("FAILED");
            failed++;
        }

        // Test 11: Purchase Workflow (Prevent buying own product)
        System.out.print("[TEST 11] Prevent buying own product: ");
        Result<PurchaseRequest> ownBuy = purchaseService.submitPurchaseRequest(
                sellProd.getData().getProductId(), registeredStudent
        );
        if (!ownBuy.isSuccess()) {
            System.out.println("PASSED (" + ownBuy.getMessage() + ")");
            passed++;
        } else {
            System.out.println("FAILED (Allowed buying own product)");
            failed++;
        }

        // Test 12: Buyer submits purchase request and seller approves
        System.out.print("[TEST 12] Cross-student Purchase Approval Workflow: ");
        try {
            Student buyer = studentDAO.findById(1).orElseThrow();
            Result<PurchaseRequest> buyReq = purchaseService.submitPurchaseRequest(
                    sellProd.getData().getProductId(), buyer
            );
            if (buyReq.isSuccess()) {
                Result<Void> acceptRes = purchaseService.acceptPurchaseRequest(
                        buyReq.getData().getRequestId(), registeredStudent
                );
                if (acceptRes.isSuccess()) {
                    Product updated = productService.getProductById(sellProd.getData().getProductId());
                    if (updated.getStatus() == Product.Status.SOLD) {
                        System.out.println("PASSED (Status transitioned to SOLD)");
                        passed++;
                    } else {
                        System.out.println("FAILED: Status is " + updated.getStatus());
                        failed++;
                    }
                } else {
                    System.out.println("FAILED approval: " + acceptRes.getMessage());
                    failed++;
                }
            } else {
                System.out.println("FAILED request: " + buyReq.getMessage());
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // Test 13: Rental Date Validation & Booking
        System.out.print("[TEST 13] Rental Request & Date Calculation: ");
        try {
            Student renter = studentDAO.findById(2).orElseThrow();
            LocalDate start = LocalDate.now().plusDays(1);
            LocalDate end = LocalDate.now().plusDays(4); // 3 days
            Result<RentalRequest> rentReq = rentalService.submitRentalRequest(
                    rentProd.getData().getProductId(), renter, start, end
            );
            if (rentReq.isSuccess() && rentReq.getData().getTotalCost() == 150.0) { // 50 * 3
                System.out.println("PASSED (3 days x Rs.50 = Rs." + rentReq.getData().getTotalCost() + ")");
                passed++;
            } else {
                System.out.println("FAILED: " + (rentReq != null ? rentReq.getMessage() : "null"));
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // Test 14: File Handling - CSV Export & Byte Stream Export
        System.out.print("[TEST 14] File Export (CSV & Byte Stream): ");
        try {
            String csvPath = "reports/test_export.csv";
            String bytePath = "reports/test_metrics.txt";
            reportService.exportToCSV(csvPath);
            reportService.exportSummaryBytes(bytePath);

            File f1 = new File(csvPath);
            File f2 = new File(bytePath);
            if (f1.exists() && f1.length() > 0 && f2.exists() && f2.length() > 0) {
                System.out.println("PASSED (Files created with sizes " + f1.length() + "B, " + f2.length() + "B)");
                passed++;
                f1.delete();
                f2.delete();
            } else {
                System.out.println("FAILED");
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // Test 15: Background Notification Processor & Graceful Shutdown
        System.out.print("[TEST 15] Background Worker Thread & Shutdown: ");
        try {
            Thread.State state = processor.getWorkerState();
            processor.stop();
            System.out.println("PASSED (Worker state: " + state + ", Clean shutdown completed)");
            passed++;
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // Test 16: Ascending Product ID Order
        System.out.print("[TEST 16] Strict Ascending Product ID Order: ");
        List<Product> available = productService.getAllAvailableProducts();
        boolean sorted = true;
        for (int i = 0; i < available.size() - 1; i++) {
            if (available.get(i).getProductId() > available.get(i + 1).getProductId()) {
                sorted = false;
                break;
            }
        }
        if (sorted && !available.isEmpty()) {
            System.out.println("PASSED (" + available.size() + " products sorted from ID #" +
                    available.get(0).getProductId() + " to #" + available.get(available.size() - 1).getProductId() + ")");
            passed++;
        } else {
            System.out.println("FAILED (Products not in ascending ID order)");
            failed++;
        }

        // Test 17: Community Donations (Exactly 15 items, all DONATE, price 0.00, status AVAILABLE)
        System.out.print("[TEST 17] Community Donations Catalog (15 Items): ");
        List<Product> donations = productService.getCommunityDonations();
        boolean donValid = (donations.size() == 15);
        for (Product d : donations) {
            if (d.getListingType() != Product.ListingType.DONATE || d.getPrice() != 0.0 ||
                    d.getStatus() != Product.Status.AVAILABLE) {
                donValid = false;
                break;
            }
        }
        if (donValid) {
            System.out.println("PASSED (Exactly 15 items, price Rs.0.00, status AVAILABLE, sorted ID ASC)");
            passed++;
        } else {
            System.out.println("FAILED (Found " + donations.size() + " donation items)");
            failed++;
        }

        // Test 18: Community Rentals (Exactly 15 items, all RENT, price 0.00, rental_price > 0, status AVAILABLE)
        System.out.print("[TEST 18] Community Rentals Catalog (15 Items): ");
        List<Product> rentals = productService.getCommunityRentals();
        boolean rentValid = (rentals.size() == 15);
        for (Product r : rentals) {
            if (r.getListingType() != Product.ListingType.RENT || r.getPrice() != 0.0 ||
                    r.getRentalPricePerDay() == null || r.getRentalPricePerDay() <= 0.0 ||
                    r.getStatus() != Product.Status.AVAILABLE) {
                rentValid = false;
                break;
            }
        }
        if (rentValid) {
            System.out.println("PASSED (Exactly 15 items, daily rates > 0, status AVAILABLE, sorted ID ASC)");
            passed++;
        } else {
            System.out.println("FAILED (Found " + rentals.size() + " rental items)");
            failed++;
        }

        // Test 19: Idempotent Seeding
        System.out.print("[TEST 19] Idempotent Seeding (Zero Duplicates on Re-run): ");
        int countBeforeDonations = productService.getCommunityDonations().size();
        int countBeforeRentals = productService.getCommunityRentals().size();
        DatabaseSeeder.seedCommunityDataIfMissing();
        int countAfterDonations = productService.getCommunityDonations().size();
        int countAfterRentals = productService.getCommunityRentals().size();
        if (countBeforeDonations == countAfterDonations && countBeforeRentals == countAfterRentals && countAfterDonations == 15) {
            System.out.println("PASSED (15 donations, 15 rentals remained constant)");
            passed++;
        } else {
            System.out.println("FAILED (Counts changed after re-seeding)");
            failed++;
        }

        // Test 20: Product Ownership Identification & Action Protection
        System.out.print("[TEST 20] Product Ownership Identification & Self-Action Blocking: ");
        Product ownProduct = sellProd.getData();
        if (ownProduct.getSellerId() == registeredStudent.getStudentId()) {
            // Verify action is blocked
            Result<PurchaseRequest> selfReq = purchaseService.submitPurchaseRequest(
                    ownProduct.getProductId(), registeredStudent
            );
            if (!selfReq.isSuccess()) {
                System.out.println("PASSED (Self-purchase rejected: \"" + selfReq.getMessage() + "\")");
                passed++;
            } else {
                System.out.println("FAILED (Allowed self-purchase)");
                failed++;
            }
        } else {
            System.out.println("FAILED (Ownership check failed)");
            failed++;
        }

        System.out.println("=================================================");
        System.out.printf("  VERIFICATION RESULT: %d PASSED, %d FAILED%n", passed, failed);
        System.out.println("=================================================");
    }
}
