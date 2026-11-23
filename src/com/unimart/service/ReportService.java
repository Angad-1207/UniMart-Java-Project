package com.unimart.service;

import com.unimart.model.Exportable;
import com.unimart.model.Product;
import com.unimart.model.Request;
import com.unimart.model.Student;
import com.unimart.util.FileManager;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing analytics, aggregated marketplace summaries, and file export operations.
 * Implements Exportable interface (Lectures 9–10).
 * Demonstrates Stream API reductions, grouping, averaging (Lectures 45–46),
 * TreeMap for sorted frequency buckets (Lecture 20), and StringBuilder (Lecture 13).
 */
public class ReportService implements Exportable {

    private final ProductService productService;
    private final PurchaseService purchaseService;
    private final RentalService rentalService;
    private final DonationService donationService;

    public ReportService(ProductService productService,
                         PurchaseService purchaseService,
                         RentalService rentalService,
                         DonationService donationService) {
        this.productService = productService;
        this.purchaseService = purchaseService;
        this.rentalService = rentalService;
        this.donationService = donationService;
    }

    /**
     * Generates a comprehensive marketplace statistical report.
     * Demonstrates: StringBuilder (Lecture 13), Stream API (Lectures 45–46),
     * and TreeMap (Lecture 20).
     */
    public String generateMarketplaceSummary() {
        List<Product> allAvailable = productService.getAllAvailableProducts();

        // StringBuilder for high-performance string assembly (Lecture 13: String immutability vs StringBuilder)
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("       UNIMART MARKETPLACE METRICS REPORT           \n");
        sb.append("   Chitkara University Student Marketplace          \n");
        sb.append("====================================================\n\n");

        sb.append(String.format("Total Active Listings: %d\n", allAvailable.size()));

        // Stream Pipeline: Count listings per type (Lecture 45)
        long sellCount = allAvailable.stream().filter(p -> p.getListingType() == Product.ListingType.SELL).count();
        long rentCount = allAvailable.stream().filter(p -> p.getListingType() == Product.ListingType.RENT).count();
        long donateCount = allAvailable.stream().filter(p -> p.getListingType() == Product.ListingType.DONATE).count();

        sb.append(String.format(" - For Sale:   %d\n", sellCount));
        sb.append(String.format(" - For Rent:   %d\n", rentCount));
        sb.append(String.format(" - Donations:  %d\n\n", donateCount));

        // Stream Pipeline: Calculate average selling price (Lectures 45–46: mapToDouble, average, orElse)
        double avgSellPrice = allAvailable.stream()
                .filter(p -> p.getListingType() == Product.ListingType.SELL)
                .mapToDouble(Product::getPrice)
                .average()
                .orElse(0.0);

        double maxSellPrice = allAvailable.stream()
                .filter(p -> p.getListingType() == Product.ListingType.SELL)
                .mapToDouble(Product::getPrice)
                .max()
                .orElse(0.0);

        sb.append(String.format("Average Sale Price: Rs.%.2f\n", avgSellPrice));
        sb.append(String.format("Highest Sale Price: Rs.%.2f\n\n", maxSellPrice));

        // Stream Pipeline: Group listings by category using Collectors.groupingBy (Lecture 46)
        Map<String, Long> categoryCounts = allAvailable.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCategoryName() != null ? p.getCategoryName() : "General",
                        Collectors.counting()
                ));

        sb.append("Listings By Category:\n");
        categoryCounts.forEach((cat, count) ->
                sb.append(String.format("  * %-15s : %d items\n", cat, count)));
        sb.append("\n");

        // TreeMap for sorted price distribution buckets (Lecture 20: TreeMap natural sorted order)
        Map<String, Integer> priceBrackets = new TreeMap<>();
        priceBrackets.put("1. Under Rs.100", 0);
        priceBrackets.put("2. Rs.100 - Rs.500", 0);
        priceBrackets.put("3. Rs.500 - Rs.1000", 0);
        priceBrackets.put("4. Above Rs.1000", 0);

        for (Product p : allAvailable) {
            if (p.getListingType() == Product.ListingType.SELL) {
                double pr = p.getPrice();
                if (pr < 100) priceBrackets.put("1. Under Rs.100", priceBrackets.get("1. Under Rs.100") + 1);
                else if (pr <= 500) priceBrackets.put("2. Rs.100 - Rs.500", priceBrackets.get("2. Rs.100 - Rs.500") + 1);
                else if (pr <= 1000) priceBrackets.put("3. Rs.500 - Rs.1000", priceBrackets.get("3. Rs.500 - Rs.1000") + 1);
                else priceBrackets.put("4. Above Rs.1000", priceBrackets.get("4. Above Rs.1000") + 1);
            }
        }

        sb.append("Price Distribution (For Sale):\n");
        priceBrackets.forEach((bracket, count) ->
                sb.append(String.format("  * %-16s : %d\n", bracket, count)));

        sb.append("\n====================================================\n");
        sb.append("Report generated on: ").append(new Date()).append("\n");
        sb.append("====================================================\n");

        return sb.toString();
    }

    /**
     * Implementation of Exportable interface (Lecture 9–10: Interfaces).
     * Exports all available products to CSV via Character Streams.
     */
    @Override
    public void exportToCSV(String filePath) throws IOException {
        List<Product> products = productService.getAllAvailableProducts();
        FileManager.exportProductsToCSV(products, filePath);
    }

    /**
     * Exports complete student transaction history (Purchases, Rentals, Donations)
     * using generic wildcard List<? extends Request>.
     * Covers: Lecture 48 (Generics Wildcard), Lectures 51–52 (Character Streams).
     */
    public int exportStudentTransactions(Student student, String filePath) throws IOException {
        List<Request> combined = new ArrayList<>();
        combined.addAll(purchaseService.getBuyerHistory(student.getStudentId()));
        combined.addAll(rentalService.getRenterHistory(student.getStudentId()));
        combined.addAll(donationService.getRequesterHistory(student.getStudentId()));

        // Sort transaction requests by Request ID ascending
        combined.sort(Comparator.comparingInt(Request::getRequestId));

        return FileManager.exportRequestsToCSV(combined, filePath);
    }

    /**
     * Exports metrics summary using Byte Streams (FileOutputStream).
     * Covers: Lectures 49–50 (Byte Streams).
     */
    public void exportSummaryBytes(String filePath) throws IOException {
        String report = generateMarketplaceSummary();
        FileManager.exportMarketplaceReportBytes(report, filePath);
    }
}
