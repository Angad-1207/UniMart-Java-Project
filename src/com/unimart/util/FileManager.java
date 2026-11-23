package com.unimart.util;

import com.unimart.model.Product;
import com.unimart.model.Request;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * File I/O manager for UniMart.
 * Implements export and import operations using Byte Streams, Character Streams,
 * Buffered Streams, and StreamTokenizer.
 *
 * Covers: Lectures 49–54 (File Handling):
 * - Byte streams: FileInputStream, FileOutputStream (Lectures 49–50)
 * - Character streams: FileReader, FileWriter (Lectures 51–52)
 * - Buffered wrappers: BufferedReader, BufferedWriter
 * - StreamTokenizer for CSV parsing (Lecture 53)
 * - Collection import/export, validation, try-with-resources (Lecture 54)
 */
public class FileManager {

    /**
     * Exports a list of products to a CSV file using Character Streams (FileWriter & BufferedWriter).
     * Covers: Lectures 51–52 & 54.
     */
    public static int exportProductsToCSV(List<Product> products, String filePath) throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        int writtenCount = 0;
        try (FileWriter fw = new FileWriter(file, StandardCharsets.UTF_8);
             BufferedWriter bw = new BufferedWriter(fw)) {

            // CSV Header
            bw.write("ProductID,Name,Category,Price,RentalPricePerDay,Condition,ListingType,Status,SellerEmail");
            bw.newLine();

            for (Product p : products) {
                StringBuilder line = new StringBuilder();
                line.append(p.getProductId()).append(",");
                line.append(escapeCSV(p.getName())).append(",");
                line.append(escapeCSV(p.getCategoryName() != null ? p.getCategoryName() : "General")).append(",");
                line.append(String.format("%.2f", p.getPrice())).append(",");
                line.append(p.getRentalPricePerDay() != null ? String.format("%.2f", p.getRentalPricePerDay()) : "").append(",");
                line.append(p.getCondition().name()).append(",");
                line.append(p.getListingType().name()).append(",");
                line.append(p.getStatus().name()).append(",");
                line.append(escapeCSV(p.getSellerEmail() != null ? p.getSellerEmail() : ""));

                bw.write(line.toString());
                bw.newLine();
                writtenCount++;
            }
        }
        return writtenCount;
    }

    /**
     * Exports transaction request history using generic wildcard List<? extends Request>.
     * Covers: Lecture 48 (Generics Wildcards), Lectures 51–52 (Character Streams).
     */
    public static int exportRequestsToCSV(List<? extends Request> requests, String filePath) throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        int count = 0;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            bw.write("RequestID,Type,ProductID,ProductName,RequesterID,RequesterName,RequesterEmail,Status,CreatedAt");
            bw.newLine();

            for (Request r : requests) {
                StringBuilder sb = new StringBuilder();
                sb.append(r.getRequestId()).append(",");
                sb.append(r.getRequestType()).append(",");
                sb.append(r.getProductId()).append(",");
                sb.append(escapeCSV(r.getProductName() != null ? r.getProductName() : "")).append(",");
                sb.append(r.getRequesterId()).append(",");
                sb.append(escapeCSV(r.getRequesterName() != null ? r.getRequesterName() : "")).append(",");
                sb.append(escapeCSV(r.getRequesterEmail() != null ? r.getRequesterEmail() : "")).append(",");
                sb.append(r.getStatus().name()).append(",");
                sb.append(r.getCreatedAt());

                bw.write(sb.toString());
                bw.newLine();
                count++;
            }
        }
        return count;
    }

    /**
     * Exports raw text/binary marketplace statistics using Byte Streams (FileOutputStream).
     * Covers: Lectures 49–50 (Byte Streams, FileOutputStream).
     */
    public static void exportMarketplaceReportBytes(String reportContent, String filePath) throws IOException {
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] bytes = reportContent.getBytes(StandardCharsets.UTF_8);
            fos.write(bytes);
            fos.flush();
        }
    }

    /**
     * Reads a report file using Byte Streams (FileInputStream).
     * Covers: Lectures 49–50 (Byte Streams, FileInputStream).
     */
    public static String readReportBytes(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) return "";

        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toString(StandardCharsets.UTF_8);
        }
    }

    /**
     * Imports products from a CSV file using BufferedReader.
     * Validates each row, skips corrupt records, and reports bad lines.
     * Covers: Lecture 54 — Collection Import, Data Validation, try-with-resources.
     */
    public static List<Product> importProductsCSV(String filePath, int sellerId) throws IOException {
        List<Product> products = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("Import file not found: " + filePath);
        }

        try (FileReader fr = new FileReader(file, StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(fr)) {

            String line;
            boolean firstLine = true;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip CSV header
                }

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                if (parts.length < 5) {
                    System.err.println("Skipping malformed CSV line #" + lineNumber + ": " + line);
                    continue;
                }

                try {
                    String name = unescapeCSV(parts[0].trim());
                    int categoryId = Integer.parseInt(parts[1].trim());
                    double price = Double.parseDouble(parts[2].trim());
                    String conditionStr = parts[3].trim().toUpperCase().replace(" ", "_");
                    String listingTypeStr = parts[4].trim().toUpperCase();

                    Product.Condition condition = Product.Condition.valueOf(conditionStr);
                    Product.ListingType listingType = Product.ListingType.valueOf(listingTypeStr);

                    Double rentalPrice = null;
                    if (parts.length > 5 && !parts[5].trim().isEmpty()) {
                        rentalPrice = Double.parseDouble(parts[5].trim());
                    }

                    String description = parts.length > 6 ? unescapeCSV(parts[6].trim()) : "Imported product";

                    Product p = new Product();
                    p.setSellerId(sellerId);
                    p.setName(name);
                    p.setCategoryId(categoryId);
                    p.setPrice(price);
                    p.setRentalPricePerDay(rentalPrice);
                    p.setCondition(condition);
                    p.setListingType(listingType);
                    p.setDescription(description);
                    p.setStatus(Product.Status.AVAILABLE);

                    products.add(p);
                } catch (Exception e) {
                    System.err.println("Validation failed on CSV line #" + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return products;
    }

    /**
     * Demonstrates parsing a simple CSV/config file using StreamTokenizer.
     * Covers: Lecture 53 — StreamTokenizer.
     *
     * @param filePath path to CSV file
     * @return List of parsed tokens
     */
    public static List<String> parseWithStreamTokenizer(String filePath) throws IOException {
        List<String> tokens = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return tokens;

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(reader)) {

            StreamTokenizer tokenizer = new StreamTokenizer(br);
            // Configure tokenizer for CSV comma delimiters
            tokenizer.ordinaryChar('/');
            tokenizer.ordinaryChar('\'');
            tokenizer.wordChars('a', 'z');
            tokenizer.wordChars('A', 'Z');
            tokenizer.wordChars('0', '9');
            tokenizer.wordChars('@', '@');
            tokenizer.wordChars('.', '.');
            tokenizer.wordChars('_', '_');
            tokenizer.wordChars('-', '-');
            tokenizer.whitespaceChars(',', ','); // Treat comma as delimiter

            int token;
            while ((token = tokenizer.nextToken()) != StreamTokenizer.TT_EOF) {
                if (token == StreamTokenizer.TT_WORD) {
                    tokens.add(tokenizer.sval);
                } else if (token == StreamTokenizer.TT_NUMBER) {
                    tokens.add(String.valueOf(tokenizer.nval));
                } else if (token == '"') {
                    tokens.add(tokenizer.sval);
                }
            }
        }
        return tokens;
    }

    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static String unescapeCSV(String value) {
        if (value == null) return "";
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
            value = value.substring(1, value.length() - 1);
            return value.replace("\"\"", "\"");
        }
        return value;
    }
}
