package com.unimart.console;

import com.unimart.model.Product;
import com.unimart.model.Request;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Console UI helper for formatting output, rendering tables, and handling input.
 * Demonstrates 2D arrays for tabular output (Lecture 12), StringBuilder (Lecture 13),
 * Generics wildcards List<? extends Request> (Lecture 48), and ANSI console formatting.
 */
public class ConsoleUI {

    private static final Scanner SCANNER = new Scanner(System.in);

    // Indian Date and Date-Time Formatters (DD/MM/YYYY)
    public static final DateTimeFormatter INDIAN_DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter INDIAN_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");

    /**
     * Formats a LocalDate into Indian DD/MM/YYYY format.
     */
    public static String formatDate(LocalDate date) {
        if (date == null) return "N/A";
        return date.format(INDIAN_DATE_FORMAT);
    }

    /**
     * Formats a java.sql.Date into Indian DD/MM/YYYY format.
     */
    public static String formatDate(Date date) {
        if (date == null) return "N/A";
        return date.toLocalDate().format(INDIAN_DATE_FORMAT);
    }

    /**
     * Formats a java.sql.Timestamp into Indian DD/MM/YYYY format.
     */
    public static String formatDate(Timestamp timestamp) {
        if (timestamp == null) return "N/A";
        return timestamp.toLocalDateTime().format(INDIAN_DATE_FORMAT);
    }

    /**
     * Formats a java.sql.Timestamp into Indian DD/MM/YYYY hh:mm a format.
     */
    public static String formatDateTime(Timestamp timestamp) {
        if (timestamp == null) return "N/A";
        return timestamp.toLocalDateTime().format(INDIAN_DATE_TIME_FORMAT);
    }

    // ANSI Escape Codes for Professional Console Styling
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BOLD = "\u001B[1m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";

    public static void printBanner() {
        System.out.println("============================================================================");
        System.out.println("                 _   _          _   __  __             _   ");
        System.out.println("                | | | |        (_) |  \\/  |           | |  ");
        System.out.println("                | | | | _ __   _   | \\  / | __ _ _ __ | |_ ");
        System.out.println("                | | | || '_ \\ | |  | |\\/| |/ _` | '__|| __|");
        System.out.println("                | |_| || | | || |  | |  | | (_| | |   | |_ ");
        System.out.println("                 \\___/ |_| |_||_|  |_|  |_|\\__,_|_|    \\__|");
        System.out.println();
        System.out.println("          CHITKARA UNIVERSITY - STUDENT MARKETPLACE CONSOLE SYSTEM          ");
        System.out.println("            [Buy | Sell | Rent | Donate within Campus Community]            ");
        System.out.println("============================================================================");
    }

    public static void printSectionHeader(String title) {
        System.out.println();
        System.out.println("----------------------------------------------------------------------------");
        System.out.println(" >>> " + title.toUpperCase());
        System.out.println("----------------------------------------------------------------------------");
    }

    public static void printSuccess(String message) {
        System.out.println(ANSI_GREEN + "[SUCCESS] " + message + ANSI_RESET);
    }

    public static void printError(String message) {
        System.out.println(ANSI_RED + "[ERROR] " + message + ANSI_RESET);
    }

    public static void printWarning(String message) {
        System.out.println(ANSI_YELLOW + "[WARNING] " + message + ANSI_RESET);
    }

    public static void printInfo(String message) {
        System.out.println(ANSI_CYAN + "[INFO] " + message + ANSI_RESET);
    }

    /**
     * Renders public table of products for unauthenticated guests.
     */
    public static void displayProductTable(List<Product> products) {
        displayProductTable(products, null);
    }

    /**
     * Renders formatted tabular view of products with separate Owner column.
     * Clearly identifies whether the product belongs to the currently logged-in student,
     * another student, or is a UniMart Community default product.
     * Demonstrates: Multidimensional formatting & String.format (Lectures 11 & 12).
     */
    public static void displayProductTable(List<Product> products, Integer currentStudentId) {
        if (products == null || products.isEmpty()) {
            System.out.println("  (No products to display)");
            return;
        }

        // Header and column widths
        // Columns: ID(4), Title(26), Category(12), Type(6), Price(11), Condition(9), Status(10), Listed On(10), Owner(38)
        String format = "| %-4s | %-26s | %-12s | %-6s | %-11s | %-9s | %-10s | %-10s | %-38s |%n";
        String separator = "+------+----------------------------+--------------+--------+-------------+-----------+------------+------------+----------------------------------------+";

        System.out.println(separator);
        System.out.printf(format, "ID", "Product Title", "Category", "Type", "Price", "Condition", "Status", "Listed On", "Owner");
        System.out.println(separator);

        for (Product p : products) {
            String title = p.getName();
            if (title != null && title.length() > 26) {
                title = title.substring(0, 23) + "...";
            }

            String category = p.getCategoryName() != null ? p.getCategoryName() : "General";
            if (category.length() > 12) {
                category = category.substring(0, 9) + "...";
            }

            String priceStr;
            if (p.getListingType() == Product.ListingType.DONATE) {
                priceStr = "FREE";
            } else if (p.getListingType() == Product.ListingType.RENT) {
                priceStr = p.getRentalPricePerDay() != null ? String.format("Rs.%.0f/d", p.getRentalPricePerDay()) : "N/A";
            } else {
                priceStr = String.format("Rs.%.2f", p.getPrice());
            }

            // Determine Owner display
            String rawOwner = p.getSellerName();
            if (rawOwner == null || rawOwner.trim().isEmpty()) {
                rawOwner = "Student #" + p.getSellerId();
            }

            boolean isCommunity = "UniMart Community".equalsIgnoreCase(rawOwner) ||
                    (p.getSellerEmail() != null && p.getSellerEmail().toLowerCase().contains("community@"));

            String ownerDisplay;
            if (currentStudentId == null) {
                // Public / Guest catalog
                if (isCommunity) {
                    ownerDisplay = rawOwner + " [COMMUNITY LISTING]";
                } else {
                    ownerDisplay = rawOwner;
                }
            } else {
                // Authenticated student browsing
                if (p.getSellerId() == currentStudentId) {
                    ownerDisplay = rawOwner + " [MY LISTING]";
                } else if (isCommunity) {
                    ownerDisplay = rawOwner + " [COMMUNITY LISTING]";
                } else {
                    ownerDisplay = rawOwner + " [OTHER STUDENT]";
                }
            }

            if (ownerDisplay.length() > 38) {
                ownerDisplay = ownerDisplay.substring(0, 35) + "...";
            }

            System.out.printf(format,
                    p.getProductId(),
                    title,
                    category,
                    p.getListingType(),
                    priceStr,
                    p.getCondition(),
                    p.getStatus(),
                    formatDate(p.getCreatedAt()),
                    ownerDisplay
            );
        }
        System.out.println(separator);
    }

    /**
     * Displays a list of requests using generic wildcard List<? extends Request>.
     * Demonstrates: Lecture 48 — Wildcards in Generics.
     */
    public static void displayRequestsTable(List<? extends Request> requests) {
        if (requests == null || requests.isEmpty()) {
            System.out.println("  (No requests to display)");
            return;
        }

        String format = "| %-4s | %-8s | %-24s | %-13s | %-16s | %-16s | %-9s | %-10s |%n";
        String separator = "+------+----------+--------------------------+---------------+------------------+------------------+-----------+------------+";

        System.out.println(separator);
        System.out.printf(format, "Req#", "Type", "Product Name", "Category", "Requester", "Owner", "Status", "Date");
        System.out.println(separator);

        for (Request r : requests) {
            String pName = r.getProductName();
            if (pName != null && pName.length() > 24) {
                pName = pName.substring(0, 21) + "...";
            }

            String catName = r.getCategoryName();
            if (catName != null && catName.length() > 13) {
                catName = catName.substring(0, 10) + "...";
            }

            String rName = r.getRequesterName();
            if (rName != null && rName.length() > 16) {
                rName = rName.substring(0, 13) + "...";
            }

            String oName = r.getOwnerName();
            if (oName != null && oName.length() > 16) {
                oName = oName.substring(0, 13) + "...";
            }

            System.out.printf(format,
                    r.getRequestId(),
                    r.getRequestType(),
                    pName != null ? pName : "#" + r.getProductId(),
                    catName != null ? catName : "-",
                    rName != null ? rName : "#" + r.getRequesterId(),
                    oName != null ? oName : (r.getOwnerId() > 0 ? "#" + r.getOwnerId() : "-"),
                    r.getStatus(),
                    formatDate(r.getCreatedAt())
            );
        }
        System.out.println(separator);
    }

    public static String readString(String prompt) {
        System.out.print(prompt + ": ");
        try {
            if (SCANNER.hasNextLine()) {
                return SCANNER.nextLine().trim();
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    public static String readNonEmptyString(String prompt) {
        while (true) {
            String s = readString(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            printError("Input cannot be empty. Please enter a valid value.");
        }
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " (" + min + "-" + max + "): ");
            String line = "";
            try {
                if (SCANNER.hasNextLine()) {
                    line = SCANNER.nextLine().trim();
                }
            } catch (Exception ignored) {
            }

            if (line.isEmpty()) {
                printError("Input cannot be empty. Please enter a number between " + min + " and " + max + ".");
                continue;
            }

            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) {
                    return val;
                }
                printError("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                printError("Invalid number format. Please enter an integer.");
            }
        }
    }

    public static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt + ": ");
            String line = "";
            try {
                if (SCANNER.hasNextLine()) {
                    line = SCANNER.nextLine().trim();
                }
            } catch (Exception ignored) {
            }

            if (line.isEmpty()) {
                printError("Input cannot be empty. Please enter a valid decimal number.");
                continue;
            }

            try {
                double val = Double.parseDouble(line);
                if (val >= min && val <= max) {
                    return val;
                }
                printError(String.format("Value must be between %.2f and %.2f.", min, max));
            } catch (NumberFormatException e) {
                printError("Invalid number. Please enter a valid decimal number.");
            }
        }
    }

    public static void pressEnterToContinue() {
        System.out.print("\nPress [ENTER] to continue...");
        try {
            if (SCANNER.hasNextLine()) {
                SCANNER.nextLine();
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Professional About UniMart display with ANSI styling, borders, and section headers.
     */
    public static void printAboutUniMart() {
        System.out.println();
        System.out.println("============================================================================");
        System.out.println(ANSI_RED + ANSI_BOLD + "                           WELCOME TO UNIMART                           " + ANSI_RESET);
        System.out.println(ANSI_WHITE + ANSI_BOLD + "                     YOUR CAMPUS. YOUR MARKETPLACE.                     " + ANSI_RESET);
        System.out.println("============================================================================");
        System.out.println(ANSI_CYAN + "               CHITKARA UNIVERSITY STUDENT MARKETPLACE                  " + ANSI_RESET);
        System.out.println();

        System.out.println(ANSI_BOLD + "ABOUT UNIMART" + ANSI_RESET);
        System.out.println("----------------------------------------------------------------------------");
        System.out.println("UniMart is a dedicated student-to-student marketplace");
        System.out.println("designed exclusively for the Chitkara University community.");
        System.out.println();
        System.out.println("It provides a convenient platform where students can");
        System.out.println("exchange useful products, discover affordable deals and");
        System.out.println("make better use of their resources - all within their");
        System.out.println("campus network.");
        System.out.println();

        System.out.println(ANSI_BOLD + "OUR PURPOSE" + ANSI_RESET);
        System.out.println("----------------------------------------------------------------------------");
        System.out.println("We believe that one student's unused item can become");
        System.out.println("another student's valuable resource.");
        System.out.println();
        System.out.println("UniMart aims to make campus commerce simpler, more");
        System.out.println("affordable and more sustainable by connecting students");
        System.out.println("through a shared marketplace.");
        System.out.println();

        System.out.println(ANSI_BOLD + "WHAT CAN YOU DO?" + ANSI_RESET);
        System.out.println("----------------------------------------------------------------------------");
        System.out.println(ANSI_GREEN + "[01] BUY" + ANSI_RESET);
        System.out.println("Find affordable products listed by fellow students.");
        System.out.println();
        System.out.println(ANSI_YELLOW + "[02] SELL" + ANSI_RESET);
        System.out.println("Give your unused items a new purpose and earn money.");
        System.out.println();
        System.out.println(ANSI_BLUE + "[03] RENT" + ANSI_RESET);
        System.out.println("Access useful items without purchasing them permanently.");
        System.out.println();
        System.out.println(ANSI_PURPLE + "[04] DONATE" + ANSI_RESET);
        System.out.println("Share resources and help fellow students in need.");
        System.out.println();

        System.out.println(ANSI_BOLD + "WHY UNIMART?" + ANSI_RESET);
        System.out.println("----------------------------------------------------------------------------");
        System.out.println(" * Exclusive Chitkara University student community.");
        System.out.println(" * Affordable and accessible campus marketplace.");
        System.out.println(" * Simple product discovery and request management.");
        System.out.println(" * Encourages reuse, sharing and sustainability.");
        System.out.println(" * One platform for four ways to exchange resources.");
        System.out.println();

        System.out.println(ANSI_BOLD + "OUR VISION" + ANSI_RESET);
        System.out.println("----------------------------------------------------------------------------");
        System.out.println(ANSI_CYAN + " \"Connecting Students. Sharing Resources." + ANSI_RESET);
        System.out.println(ANSI_CYAN + "  Building a Smarter Campus.\"" + ANSI_RESET);
        System.out.println();

        System.out.println("============================================================================");
        System.out.println(ANSI_RED + "                     A JAVA-POWERED CAMPUS MARKETPLACE                      " + ANSI_RESET);
        System.out.println(ANSI_WHITE + "                        DEVELOPED FOR CHITKARA UNIVERSITY                   " + ANSI_RESET);
        System.out.println("============================================================================");
        System.out.println();
    }
}
