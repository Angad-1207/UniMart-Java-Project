package com.unimart.util;

import com.unimart.console.ConsoleUI;
import com.unimart.model.Product;
import com.unimart.model.Student;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class for File Handling operations in UniMart.
 * Demonstrates: File, FileWriter, BufferedWriter, FileReader, BufferedReader,
 * IOException handling with try-catch blocks, and Indian date formatting.
 */
public class FileManager {

    // Directory where exported CSV reports are stored
    private static final String REPORTS_DIR = "data/reports";
    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("ddMMyyyy");

    private FileManager() {
        // Private constructor to prevent instantiation of utility class
    }

    /**
     * Ensures the reports directory exists using File methods.
     */
    private static File ensureReportsDirectory() {
        File dir = new File(REPORTS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Escapes special characters (commas/quotes) for safe CSV formatting.
     */
    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Exports a logged-in student's product listings into a CSV file.
     *
     * @param student  Currently logged-in student
     * @param listings List of products owned by the student
     * @return File path of the generated CSV, or null if an error occurs
     */
    public static String exportListingsToCSV(Student student, List<Product> listings) {
        File dir = ensureReportsDirectory();
        String datePart = LocalDate.now().format(FILE_DATE_FORMAT);
        String fileName = "listings_student_" + student.getStudentId() + "_" + datePart + ".csv";
        File csvFile = new File(dir, fileName);

        // Try-with-resources automatically closes BufferedWriter and FileWriter
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {
            // Write CSV header row
            writer.write("Product ID,Title,Category,Listing Type,Price (Rs),Rental/Day (Rs),Condition,Status,Listed Date");
            writer.newLine();

            // Write each product as a CSV row
            for (Product p : listings) {
                String category = p.getCategoryName() != null ? p.getCategoryName() : "General";
                String rentalRate = p.getRentalPricePerDay() != null
                        ? String.format("%.2f", p.getRentalPricePerDay())
                        : "N/A";
                String listedDate = ConsoleUI.formatDate(p.getCreatedAt());

                String line = String.format("%d,%s,%s,%s,%.2f,%s,%s,%s,%s",
                        p.getProductId(),
                        escapeCsv(p.getName()),
                        escapeCsv(category),
                        p.getListingType(),
                        p.getPrice(),
                        rentalRate,
                        p.getCondition(),
                        p.getStatus(),
                        listedDate);

                writer.write(line);
                writer.newLine();
            }

            return csvFile.getPath();
        } catch (IOException e) {
            ConsoleUI.printError("Failed to export listings to CSV: " + e.getMessage());
            return null;
        }
    }

    /**
     * Lists all previously generated CSV reports.
     *
     * @return List of saved CSV report files
     */
    public static List<File> getSavedReports() {
        List<File> reportFiles = new ArrayList<>();
        File dir = new File(REPORTS_DIR);

        if (!dir.exists() || !dir.isDirectory()) {
            return reportFiles;
        }

        File[] files = dir.listFiles((d, name) ->
                name.toLowerCase().endsWith(".csv"));

        if (files != null) {
            Arrays.sort(files);
            reportFiles.addAll(Arrays.asList(files));
        }
        return reportFiles;
    }

    /**
     * Reads the contents of a saved report file line by line using FileReader and BufferedReader.
     *
     * @param file The file to read
     * @return List of lines from the file
     */
    public static List<String> readReportFile(File file) {
        List<String> lines = new ArrayList<>();
        if (file == null || !file.exists()) {
            ConsoleUI.printError("Selected report file does not exist.");
            return lines;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            ConsoleUI.printError("Error reading file '" + file.getName() + "': " + e.getMessage());
        }

        return lines;
    }
}
