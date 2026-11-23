
package com.unimart;

import com.unimart.console.ConsoleUI;
import com.unimart.console.DashboardMenu;
import com.unimart.console.MainMenu;
import com.unimart.dao.*;
import com.unimart.service.*;
import com.unimart.util.DatabaseConnection;
import com.unimart.util.NotificationProcessor;

/**
 * Main application entrypoint for UniMart – Chitkara University Student Marketplace.
 * Bootstraps the application, starts background daemon threads, registers JVM shutdown hooks,
 * and launches the console interface.
 *
 * Covers: Lectures 1–54 syllabus concepts, including Multithreading daemon management,
 * JDBC connectivity, and Layered architecture.
 */
public class Main {

    public static void main(String[] args) {
        ConsoleUI.printBanner();

        // 1. Verify Database Connectivity (Lectures 34–37)
        System.out.println("[INIT] Connecting to MySQL Database (unimart_db)...");

        boolean dbConnected = DatabaseConnection.testConnection();

        if (!dbConnected) {
            ConsoleUI.printWarning(
                    "Unable to connect to MySQL database at: "
                    + DatabaseConnection.getDbUrl()
            );

            System.out.println("  * Please ensure MySQL Server 8 is running on port 3306.");
            System.out.println("  * Database 'unimart_db' should be created using 'database/schema.sql'.");
            System.out.println("  * Default credentials used: User = 'root', Password = '12345'.");
            System.out.println("  * You can customize credentials by setting environment variables:");
            System.out.println("      set UNIMART_DB_USER=root");
            System.out.println("      set UNIMART_DB_PASS=your_password");
            System.out.println();

            String customPass = ConsoleUI.readString(
                    "Enter MySQL root password now to retry (or press ENTER to continue anyway)"
            );

            if (!customPass.isEmpty()) {
                DatabaseConnection.setDbPassword(customPass);
                dbConnected = DatabaseConnection.testConnection();
            }
        }

        if (dbConnected) {
            ConsoleUI.printSuccess(
                    "Database connected successfully to 'unimart_db'!"
            );
            // Idempotent seeding of UniMart Community 15 donations and 15 rentals
            com.unimart.util.DatabaseSeeder.seedCommunityDataIfMissing();
        } else {
            ConsoleUI.printWarning(
                    "Proceeding without verified database connection. "
                    + "Ensure DB is setup before transactions."
            );
        }

        // 2. Initialize Data Access Layer (DAOs)
        StudentDAO studentDAO = new StudentDAO();
        ProductDAO productDAO = new ProductDAO();
        PurchaseRequestDAO purchaseRequestDAO = new PurchaseRequestDAO();
        RentalRequestDAO rentalRequestDAO = new RentalRequestDAO();
        DonationRequestDAO donationRequestDAO = new DonationRequestDAO();
        NotificationDAO notificationDAO = new NotificationDAO();

        // 3. Initialize & Start Background Multithreading Worker (Lectures 26–33)
        NotificationProcessor notificationProcessor =
                new NotificationProcessor(notificationDAO);

        notificationProcessor.start();

        ConsoleUI.printInfo(
                "Background Notification Worker Thread started [State: "
                + notificationProcessor.getWorkerState() + "]."
        );

        // Register JVM Shutdown Hook for clean thread termination
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println(
                    "\n[SHUTDOWN] Stopping background notification processor..."
            );

            notificationProcessor.stop();

            System.out.println(
                    "[SHUTDOWN] UniMart shutdown complete. Goodbye!"
            );
        }));

        // 4. Initialize Business Logic Layer (Services)
        AuthService authService = new AuthService(studentDAO);

        ProductService productService = new ProductService(productDAO);

        PurchaseService purchaseService = new PurchaseService(
                purchaseRequestDAO,
                productService,
                notificationProcessor
        );

        RentalService rentalService = new RentalService(
                rentalRequestDAO,
                productService,
                notificationProcessor
        );

        DonationService donationService = new DonationService(
                donationRequestDAO,
                productService,
                notificationProcessor
        );

        ReportService reportService = new ReportService(
                productService,
                purchaseService,
                rentalService,
                donationService
        );

        // 5. Initialize Presentation Layer (Menus)
        DashboardMenu dashboardMenu = new DashboardMenu(
                authService,
                productService,
                purchaseService,
                rentalService,
                donationService,
                reportService,
                notificationDAO
        );

        MainMenu mainMenu = new MainMenu(
                authService,
                productService,
                dashboardMenu,
                notificationProcessor
        );

        // 6. Launch Main Navigation Loop
        mainMenu.display();
    }
}
