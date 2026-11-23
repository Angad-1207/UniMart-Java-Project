package com.unimart.console;

import com.unimart.exception.DuplicateRegistrationException;
import com.unimart.exception.InvalidEmailException;
import com.unimart.generic.Paginator;
import com.unimart.model.Product;
import com.unimart.model.Student;
import com.unimart.service.*;
import com.unimart.util.NotificationProcessor;
import com.unimart.util.Result;

import java.util.List;

/**
 * Pre-authentication main menu handling student onboarding, login, public catalog browsing,
 * community donations & rentals, and project information.
 * Covers: Lectures 14–15 (Exception handling, Wrapper classes),
 * strict Chitkara University email registration rules, and nested menu navigation.
 */
public class MainMenu {

    private final AuthService authService;
    private final ProductService productService;
    private final DashboardMenu dashboardMenu;
    private final NotificationProcessor notificationProcessor;

    public MainMenu(AuthService authService,
                    ProductService productService,
                    DashboardMenu dashboardMenu) {
        this(authService, productService, dashboardMenu, null);
    }

    public MainMenu(AuthService authService,
                    ProductService productService,
                    DashboardMenu dashboardMenu,
                    NotificationProcessor notificationProcessor) {
        this.authService = authService;
        this.productService = productService;
        this.dashboardMenu = dashboardMenu;
        this.notificationProcessor = notificationProcessor;
    }

    public void display() {
        boolean running = true;
        while (running) {
            ConsoleUI.printSectionHeader("Main Navigation");
            System.out.println("  1. Student Registration (Chitkara Only)");
            System.out.println("  2. Student Login");
            System.out.println("  3. Browse Available Products (Public Catalog)");
            System.out.println("  4. Browse Community Donations & Rentals");
            System.out.println("  5. About UniMart");
            System.out.println("  6. Exit");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 6);
            switch (choice) {
                case 1 -> handleRegistration();
                case 2 -> handleLogin();
                case 3 -> handleBrowsePublic();
                case 4 -> handleCommunityMenu();
                case 5 -> handleAbout();
                case 6 -> {
                    ConsoleUI.printInfo("Thank you for using UniMart. Have a great day at Chitkara University!");
                    if (notificationProcessor != null) {
                        notificationProcessor.stop();
                    }
                    running = false;
                }
            }
        }
    }

    private void handleRegistration() {
        ConsoleUI.printSectionHeader("Chitkara Student Registration");
        System.out.println("NOTE: UniMart is exclusively available to Chitkara University students.");
        System.out.println("Please register using your @chitkara.edu.in email address.");
        System.out.println();

        String name = ConsoleUI.readNonEmptyString("Enter your Full Name");
        String email = ConsoleUI.readNonEmptyString("Enter your Chitkara Email (@chitkara.edu.in)");
        String password = ConsoleUI.readNonEmptyString("Create a Password (min 6 chars)");

        try {
            Result<Student> result = authService.register(name, email, password);
            if (result.isSuccess()) {
                ConsoleUI.printSuccess(result.getMessage());
                ConsoleUI.printInfo("You can now log in using your newly created account.");
            } else {
                ConsoleUI.printError(result.getMessage());
            }
        } catch (InvalidEmailException e) {
            ConsoleUI.printError("Domain Validation Rejected: " + e.getMessage());
        } catch (DuplicateRegistrationException e) {
            ConsoleUI.printError("Registration Error: " + e.getMessage());
        } catch (Exception e) {
            ConsoleUI.printError("Unexpected error during registration: " + e.getMessage());
        }

        ConsoleUI.pressEnterToContinue();
    }

    private void handleLogin() {
        ConsoleUI.printSectionHeader("Student Login");
        String email = ConsoleUI.readNonEmptyString("Enter Chitkara Email");
        String password = ConsoleUI.readNonEmptyString("Enter Password");

        Result<Student> result = authService.login(email, password);
        if (result.isSuccess()) {
            ConsoleUI.printSuccess(result.getMessage());
            // Transition to authenticated student dashboard
            dashboardMenu.display(result.getData());
        } else {
            ConsoleUI.printError(result.getMessage());
            ConsoleUI.pressEnterToContinue();
        }
    }

    /**
     * Browse Available Products (Public Catalog) in strictly ascending Product ID order.
     * Includes SELL, RENT, and DONATE listings with Owner column and pagination.
     */
    private void handleBrowsePublic() {
        List<Product> products = productService.getAllAvailableProducts();
        if (products.isEmpty()) {
            ConsoleUI.printSectionHeader("Available Marketplace Listings");
            ConsoleUI.printInfo("No active products currently available in the marketplace.");
            ConsoleUI.pressEnterToContinue();
            return;
        }

        Paginator<Product> paginator = new Paginator<>(products, 8);
        int currentPage = 1;
        boolean browsing = true;

        while (browsing) {
            ConsoleUI.printSectionHeader("Available Marketplace Products - Page " + currentPage + " of " + paginator.getTotalPages() +
                    " (Total: " + paginator.getTotalItems() + " items)");

            List<Product> pageItems = paginator.getPage(currentPage);
            ConsoleUI.displayProductTable(pageItems);

            ConsoleUI.printInfo("Showing products in ascending Product ID order.");
            ConsoleUI.printInfo("Log in with your Chitkara student account to purchase, rent, or claim items.");
            System.out.println("Navigation: [N]ext Page | [P]revious Page | [V]iew All | [B]ack to Main Navigation");
            String nav = ConsoleUI.readString("Choose navigation action").toUpperCase();

            switch (nav) {
                case "N" -> {
                    if (currentPage < paginator.getTotalPages()) {
                        currentPage++;
                    } else {
                        ConsoleUI.printWarning("Already on the last page.");
                    }
                }
                case "P" -> {
                    if (currentPage > 1) {
                        currentPage--;
                    } else {
                        ConsoleUI.printWarning("Already on the first page.");
                    }
                }
                case "V" -> {
                    ConsoleUI.printSectionHeader("All Available Marketplace Listings (" + products.size() + " items)");
                    ConsoleUI.displayProductTable(products);
                    ConsoleUI.pressEnterToContinue();
                }
                case "B", "E" -> browsing = false;
                default -> ConsoleUI.printError("Invalid navigation choice. Please enter N, P, V, or B.");
            }
        }
    }

    /**
     * Community Marketplace Submenu (Option 4).
     * Displays community donations and rentals separately, in ascending Product ID order.
     */
    private void handleCommunityMenu() {
        boolean inCommunity = true;
        while (inCommunity) {
            ConsoleUI.printSectionHeader("Community Marketplace (Donations & Rentals)");
            System.out.println("  1. Browse Community Donations (15 default items)");
            System.out.println("  2. Browse Community Rentals (15 default items)");
            System.out.println("  3. Back to Main Navigation");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 3);
            switch (choice) {
                case 1 -> browseCommunityDonations();
                case 2 -> browseCommunityRentals();
                case 3 -> inCommunity = false;
            }
        }
    }

    private void browseCommunityDonations() {
        List<Product> donations = productService.getCommunityDonations();
        ConsoleUI.printSectionHeader("Community Free Donations (" + donations.size() + " default items)");
        if (donations.isEmpty()) {
            ConsoleUI.printInfo("No community donation items found.");
        } else {
            ConsoleUI.displayProductTable(donations);
            ConsoleUI.printInfo("All 15 community donation items are FREE of charge for Chitkara students.");
            ConsoleUI.printInfo("Log in to your account to submit claim requests for these items.");
        }
        ConsoleUI.pressEnterToContinue();
    }

    private void browseCommunityRentals() {
        List<Product> rentals = productService.getCommunityRentals();
        ConsoleUI.printSectionHeader("Community Equipment Rentals (" + rentals.size() + " default items)");
        if (rentals.isEmpty()) {
            ConsoleUI.printInfo("No community rental items found.");
        } else {
            ConsoleUI.displayProductTable(rentals);
            ConsoleUI.printInfo("All 15 community rental items are available at nominal daily student rates.");
            ConsoleUI.printInfo("Log in to your account to book rental items for academic projects & events.");
        }
        ConsoleUI.pressEnterToContinue();
    }

    private void handleAbout() {
        ConsoleUI.printAboutUniMart();
        ConsoleUI.pressEnterToContinue();
    }
}
