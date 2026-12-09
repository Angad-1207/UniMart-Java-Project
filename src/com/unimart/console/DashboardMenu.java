package com.unimart.console;

import com.unimart.dao.NotificationDAO;
import com.unimart.generic.Paginator;
import com.unimart.model.*;
import com.unimart.service.*;
import com.unimart.util.FileManager;
import com.unimart.util.Result;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Authenticated Student Dashboard menu with comprehensive nested-menu navigation.
 */
public class DashboardMenu {

    private final AuthService authService;
    private final ProductService productService;
    private final PurchaseService purchaseService;
    private final RentalService rentalService;
    private final DonationService donationService;
    private final NotificationDAO notificationDAO;

    // Session-based Wishlist (stores products added by the logged-in student)
    private final List<Product> wishlist = new ArrayList<>();

    public DashboardMenu(AuthService authService,
                         ProductService productService,
                         PurchaseService purchaseService,
                         RentalService rentalService,
                         DonationService donationService,
                         NotificationDAO notificationDAO) {
        this.authService = authService;
        this.productService = productService;
        this.purchaseService = purchaseService;
        this.rentalService = rentalService;
        this.donationService = donationService;
        this.notificationDAO = notificationDAO;
    }

    public void display(Student student) {
        boolean active = true;
        while (active && authService.isLoggedIn()) {
            int unreadNotifications = 0;
            try {
                unreadNotifications = notificationDAO.getUnreadCount(student.getStudentId());
            } catch (Exception ignored) {
            }

            ConsoleUI.printSectionHeader("Student Dashboard | User: " + student.getName() + " (" + student.getEmail() + ")");
            System.out.println("  1.  View My Profile");
            System.out.println("  2.  Update My Profile");
            System.out.println("  3.  Browse Products");
            System.out.println("  4.  Search & Filter Products");
            System.out.println("  5.  List a Product");
            System.out.println("  6.  My Listings");
            System.out.println("  7.  Incoming Requests");
            System.out.println("  8.  Transaction History");
            System.out.println("  9.  Notifications " + (unreadNotifications > 0 ? "[" + unreadNotifications + " NEW!]" : "[0]"));
            System.out.println("  10. My Wishlist [" + wishlist.size() + "]");
            System.out.println("  11. Reports & Data Export");
            System.out.println("  12. Logout");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 12);
            switch (choice) {
                case 1 -> viewProfileMenu(student);
                case 2 -> updateProfileMenu(student);
                case 3 -> browseProductsMenu(student);
                case 4 -> searchAndFilterMenu(student);
                case 5 -> listProductMenu(student);
                case 6 -> manageMyListingsMenu(student);
                case 7 -> incomingRequestsMenu(student);
                case 8 -> transactionHistoryMenu(student);
                case 9 -> notificationsMenu(student);
                case 10 -> wishlistMenu(student);
                case 11 -> reportsAndExportMenu(student);
                case 12 -> {
                    wishlist.clear(); // Reset session wishlist on logout
                    authService.logout();
                    ConsoleUI.printSuccess("Logged out successfully.");
                    active = false;
                }
            }
        }
    }

    // =========================================================================
    // FEATURE 1: VIEW MY PROFILE SUBMENU
    // =========================================================================
    private void viewProfileMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("View My Profile");
            System.out.println("  1. Display Profile Details");
            System.out.println("  2. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 2);
            switch (choice) {
                case 1 -> {
                    ConsoleUI.printSectionHeader("My Profile Details");
                    System.out.println("  Student ID   : #" + student.getStudentId());
                    System.out.println("  Full Name    : " + student.getName());
                    System.out.println("  Email        : " + student.getEmail());
                    System.out.println("  Domain       : Chitkara University (@chitkara.edu.in)");
                    System.out.println("  Member Since : " + (student.getCreatedAt() != null ? ConsoleUI.formatDate(student.getCreatedAt()) : "Active Session"));
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> inSubmenu = false;
            }
        }
    }

    // =========================================================================
    // FEATURE 2: UPDATE MY PROFILE SUBMENU
    // =========================================================================
    private void updateProfileMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("Update My Profile");
            System.out.println("  1. Update Name and Password");
            System.out.println("  2. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 2);
            switch (choice) {
                case 1 -> {
                    ConsoleUI.printSectionHeader("Update Profile Information");
                    String newName = ConsoleUI.readString("Enter New Name (or press ENTER to keep '" + student.getName() + "')");
                    if (newName.isEmpty()) newName = student.getName();

                    String changePass = ConsoleUI.readString("Do you want to change password? (yes/no)");
                    String newPassword = null;
                    if (changePass.equalsIgnoreCase("yes") || changePass.equalsIgnoreCase("y")) {
                        newPassword = ConsoleUI.readNonEmptyString("Enter New Password (min 6 chars)");
                    }

                    Result<Student> res = authService.updateProfile(student.getStudentId(), newName, newPassword);
                    if (res.isSuccess()) {
                        ConsoleUI.printSuccess(res.getMessage());
                        student.setName(res.getData().getName());
                    } else {
                        ConsoleUI.printError(res.getMessage());
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> inSubmenu = false;
            }
        }
    }

    // =========================================================================
    // FEATURE 3: BROWSE PRODUCTS SUBMENU & CATALOG ACTIONS
    // =========================================================================
    private void browseProductsMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("Browse Products");
            System.out.println("  1. View Product Catalog");
            System.out.println("  2. Interact with a Product (Buy / Rent / Claim by ID)");
            System.out.println("  3. Add Product to Wishlist by ID");
            System.out.println("  4. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 4);
            switch (choice) {
                case 1 -> browseCatalog(student);
                case 2 -> {
                    handleProductAction(student);
                    ConsoleUI.pressEnterToContinue();
                }
                case 3 -> {
                    addToWishlistPrompt(student);
                    ConsoleUI.pressEnterToContinue();
                }
                case 4 -> inSubmenu = false;
            }
        }
    }

    private void browseCatalog(Student student) {
        List<Product> products = productService.getAllAvailableProducts();
        if (products.isEmpty()) {
            ConsoleUI.printInfo("No active products available in the marketplace currently.");
            ConsoleUI.pressEnterToContinue();
            return;
        }

        // Generic Paginator (Lecture 47) - 6 products per page
        Paginator<Product> paginator = new Paginator<>(products, 6);
        int currentPage = 1;

        boolean browsing = true;
        while (browsing) {
            ConsoleUI.printSectionHeader("Product Catalog - Page " + currentPage + " of " + paginator.getTotalPages() +
                    " (Total: " + paginator.getTotalItems() + " items)");

            List<Product> pageItems = paginator.getPage(currentPage);
            ConsoleUI.displayProductTable(pageItems, student.getStudentId());

            System.out.println("Navigation: [N]ext Page | [P]revious Page | [A]ction on Product | [W] Add to Wishlist | [B]ack to Browse Menu");
            String nav = ConsoleUI.readString("Choose action").toUpperCase();

            switch (nav) {
                case "N" -> {
                    if (currentPage < paginator.getTotalPages()) currentPage++;
                    else ConsoleUI.printWarning("Already on last page.");
                }
                case "P" -> {
                    if (currentPage > 1) currentPage--;
                    else ConsoleUI.printWarning("Already on first page.");
                }
                case "A" -> {
                    handleProductAction(student);
                    ConsoleUI.pressEnterToContinue();
                    // Refresh product list and paginator
                    products = productService.getAllAvailableProducts();
                    paginator = new Paginator<>(products, 6);
                    if (currentPage > paginator.getTotalPages()) {
                        currentPage = Math.max(1, paginator.getTotalPages());
                    }
                }
                case "W" -> {
                    addToWishlistPrompt(student);
                    ConsoleUI.pressEnterToContinue();
                }
                case "B", "E" -> browsing = false;
                default -> ConsoleUI.printError("Invalid navigation choice. Please enter N, P, A, W, or B.");
            }
        }
    }

    /**
     * Handles product actions: verifies ownership, displays complete product details,
     * prevents interactions on user's own listing, and processes purchases, rentals, or donation claims.
     */
    private void handleProductAction(Student student) {
        int prodId = ConsoleUI.readInt("Enter Product ID to interact with", 1, 999999);
        try {
            Product p = productService.getProductById(prodId);
            boolean isOwn = (p.getSellerId() == student.getStudentId());

            System.out.println();
            System.out.println("============================================================================");
            System.out.println("  Product ID   : #" + p.getProductId());
            System.out.println("  Title        : " + p.getName());
            System.out.println("  Category     : " + (p.getCategoryName() != null ? p.getCategoryName() : "General"));
            System.out.println("  Listing Type : " + p.getListingType());
            System.out.println("  Condition    : " + p.getCondition());
            System.out.println("  Status       : " + p.getStatus());

            String rawOwner = p.getSellerName();
            if (rawOwner == null || rawOwner.trim().isEmpty()) {
                rawOwner = "Student #" + p.getSellerId();
            }

            String ownerLabel;
            if (isOwn) {
                ownerLabel = rawOwner + " [MY LISTING]";
            } else if ("UniMart Community".equalsIgnoreCase(rawOwner) ||
                    (p.getSellerEmail() != null && p.getSellerEmail().toLowerCase().contains("community@"))) {
                ownerLabel = "UniMart Community [COMMUNITY LISTING]";
            } else {
                ownerLabel = rawOwner + " [OTHER STUDENT]";
            }
            System.out.println("  Owner        : " + ownerLabel);
            System.out.println("  Listed On    : " + ConsoleUI.formatDate(p.getCreatedAt()));
            System.out.println("  Description  : " + p.getDescription());
            System.out.println("============================================================================");

            if (isOwn) {
                ConsoleUI.printWarning("This is your own listing. You cannot purchase, rent or claim your own product.");
                return;
            }

            if (p.getStatus() != Product.Status.AVAILABLE) {
                ConsoleUI.printWarning("This product is currently " + p.getStatus() + " and not available for new requests.");
                return;
            }

            if (p.getListingType() == Product.ListingType.SELL) {
                System.out.println("Price: Rs." + String.format("%.2f", p.getPrice()));
                String confirm = ConsoleUI.readString("Submit purchase request for Rs." + String.format("%.2f", p.getPrice()) + "? (yes/no)");
                if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
                    Result<PurchaseRequest> res = purchaseService.submitPurchaseRequest(p.getProductId(), student);
                    if (res.isSuccess()) ConsoleUI.printSuccess(res.getMessage());
                    else ConsoleUI.printError(res.getMessage());
                }
            } else if (p.getListingType() == Product.ListingType.RENT) {
                System.out.println("Rate: Rs." + String.format("%.2f", p.getRentalPricePerDay()) + " per day");
                String startStr = ConsoleUI.readNonEmptyString("Enter Start Date (DD/MM/YYYY)");
                String endStr = ConsoleUI.readNonEmptyString("Enter End Date (DD/MM/YYYY)");

                try {
                    LocalDate start = LocalDate.parse(startStr, ConsoleUI.INDIAN_DATE_FORMAT);
                    LocalDate end = LocalDate.parse(endStr, ConsoleUI.INDIAN_DATE_FORMAT);
                    Result<RentalRequest> res = rentalService.submitRentalRequest(p.getProductId(), student, start, end);
                    if (res.isSuccess()) ConsoleUI.printSuccess(res.getMessage());
                    else ConsoleUI.printError(res.getMessage());
                } catch (DateTimeParseException e) {
                    ConsoleUI.printError("Invalid date format! Please use DD/MM/YYYY (e.g. 07/12/2026).");
                }
            } else if (p.getListingType() == Product.ListingType.DONATE) {
                System.out.println("This item is completely FREE!");
                String msg = ConsoleUI.readString("Enter a message to the donor (why you need it)");
                Result<DonationRequest> res = donationService.submitDonationRequest(p.getProductId(), student, msg);
                if (res.isSuccess()) ConsoleUI.printSuccess(res.getMessage());
                else ConsoleUI.printError(res.getMessage());
            }
        } catch (Exception e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 4: SEARCH & FILTER PRODUCTS (STREAM API) SUBMENU
    // =========================================================================
    private void searchAndFilterMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("Search & Filter Products");
            System.out.println("  1. Keyword Search (Name / Description / Category)");
            System.out.println("  2. Filter by Category");
            System.out.println("  3. Filter by Price Range");
            System.out.println("  4. Sort by Price (Low to High / High to Low)");
            System.out.println("  5. View Recent Search Terms");
            System.out.println("  6. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int opt = ConsoleUI.readInt("Select filter mode", 1, 6);
            if (opt == 6) {
                inSubmenu = false;
                break;
            }

            List<Product> results = productService.getAllAvailableProducts();

            switch (opt) {
                case 1 -> {
                    String kw = ConsoleUI.readNonEmptyString("Enter search keyword");
                    results = productService.search(kw);
                    ConsoleUI.printSectionHeader("Search Results for \"" + kw + "\" (" + results.size() + " matches)");
                    ConsoleUI.displayProductTable(results, student.getStudentId());
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> {
                    Map<Integer, String> cats = productService.getCategories();
                    System.out.println("Available Categories:");
                    cats.forEach((id, name) -> System.out.println("  " + id + ". " + name));
                    int catId = ConsoleUI.readInt("Select Category ID", 1, 20);
                    results = productService.filterByCategory(results, catId);
                    ConsoleUI.printSectionHeader("Category Results (" + results.size() + " matches)");
                    ConsoleUI.displayProductTable(results, student.getStudentId());
                    ConsoleUI.pressEnterToContinue();
                }
                case 3 -> {
                    TreeSet<Double> pricePoints = productService.getAvailablePricePoints();
                    if (!pricePoints.isEmpty()) {
                        System.out.println("Lowest available price: Rs." + pricePoints.first() + " | Highest: Rs." + pricePoints.last());
                    }
                    double min = ConsoleUI.readDouble("Enter Minimum Price (Rs.)", 0, 100000);
                    double max = ConsoleUI.readDouble("Enter Maximum Price (Rs.)", min, 1000000);
                    results = productService.filterByPriceRange(results, min, max);
                    ConsoleUI.printSectionHeader("Price Range Results (" + results.size() + " matches)");
                    ConsoleUI.displayProductTable(results, student.getStudentId());
                    ConsoleUI.pressEnterToContinue();
                }
                case 4 -> {
                    int dir = ConsoleUI.readInt("1. Price Low-to-High | 2. Price High-to-Low", 1, 2);
                    results = productService.sortByPrice(results, dir == 1);
                    ConsoleUI.printSectionHeader("Sorted Products (" + results.size() + " matches)");
                    ConsoleUI.displayProductTable(results, student.getStudentId());
                    ConsoleUI.pressEnterToContinue();
                }
                case 5 -> {
                    Map<String, Integer> cache = productService.getRecentSearches();
                    System.out.println("Recent Search Keywords (Most recent last):");
                    if (cache.isEmpty()) System.out.println("  (No searches recorded yet)");
                    else cache.forEach((term, hits) -> System.out.println("  * \"" + term + "\" (" + hits + " queries)"));
                    ConsoleUI.pressEnterToContinue();
                }
            }
        }
    }

    // =========================================================================
    // FEATURE 5: LIST A PRODUCT SUBMENU
    // =========================================================================
    private void listProductMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("List a Product");
            System.out.println("  1. Create a New Listing (Sell / Rent / Donate)");
            System.out.println("  2. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 2);
            switch (choice) {
                case 1 -> {
                    listProduct(student);
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> inSubmenu = false;
            }
        }
    }

    private void listProduct(Student student) {
        ConsoleUI.printSectionHeader("Create Product Listing");
        System.out.println("Choose Listing Type:");
        System.out.println("  1. SELL (Student to Student purchase)");
        System.out.println("  2. RENT (Daily rental for lab/sports/academics)");
        System.out.println("  3. DONATE (Free giveaway to peers)");

        int typeChoice = ConsoleUI.readInt("Select type", 1, 3);
        Product.ListingType listingType = switch (typeChoice) {
            case 1 -> Product.ListingType.SELL;
            case 2 -> Product.ListingType.RENT;
            case 3 -> Product.ListingType.DONATE;
            default -> Product.ListingType.SELL;
        };

        String name = ConsoleUI.readNonEmptyString("Enter Product Title (e.g. Casio Scientific Calculator)");
        String desc = ConsoleUI.readString("Enter Detailed Description");

        Map<Integer, String> cats = productService.getCategories();
        System.out.println("Categories:");
        cats.forEach((id, cName) -> System.out.println("  " + id + ". " + cName));
        int categoryId = ConsoleUI.readInt("Select Category ID", 1, 20);

        System.out.println("Condition: 1. NEW | 2. LIKE_NEW | 3. GOOD | 4. USED");
        int condChoice = ConsoleUI.readInt("Select Condition", 1, 4);
        Product.Condition condition = switch (condChoice) {
            case 1 -> Product.Condition.NEW;
            case 2 -> Product.Condition.LIKE_NEW;
            case 3 -> Product.Condition.GOOD;
            default -> Product.Condition.USED;
        };

        double price = 0.0;
        Double rentalPrice = null;

        if (listingType == Product.ListingType.SELL) {
            price = ConsoleUI.readDouble("Enter Selling Price in Rs.", 1.0, 500000.0);
        } else if (listingType == Product.ListingType.RENT) {
            rentalPrice = ConsoleUI.readDouble("Enter Rental Price per Day in Rs.", 1.0, 10000.0);
        } else {
            System.out.println("[NOTE] Donated products are listed at Rs.0.00 (Free).");
        }

        Result<Product> res = productService.createProduct(
                student.getStudentId(), name, desc, categoryId, price, rentalPrice, condition, listingType
        );

        if (res.isSuccess()) {
            ConsoleUI.printSuccess(res.getMessage());
        } else {
            ConsoleUI.printError(res.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 6: MANAGE MY LISTINGS SUBMENU
    // =========================================================================
    private void manageMyListingsMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("My Listings");
            System.out.println("  1. View My Active Listings");
            System.out.println("  2. Edit a Listing");
            System.out.println("  3. Delete a Listing");
            System.out.println("  4. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 4);
            switch (choice) {
                case 1 -> {
                    ConsoleUI.printSectionHeader("My Product Listings");
                    List<Product> myListings = productService.getSellerListings(student.getStudentId());
                    ConsoleUI.displayProductTable(myListings, student.getStudentId());
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> {
                    List<Product> myListings = productService.getSellerListings(student.getStudentId());
                    ConsoleUI.displayProductTable(myListings, student.getStudentId());
                    if (!myListings.isEmpty()) {
                        int pId = ConsoleUI.readInt("Enter Product ID to edit (or 0 to cancel)", 0, 999999);
                        if (pId > 0) {
                            try {
                                Product p = productService.getProductById(pId);
                                if (p.getSellerId() != student.getStudentId()) {
                                    ConsoleUI.printError("You do not own this listing.");
                                } else {
                                    String newTitle = ConsoleUI.readString("Enter New Title (ENTER to keep '" + p.getName() + "')");
                                    if (!newTitle.isEmpty()) p.setName(newTitle);

                                    String newDesc = ConsoleUI.readString("Enter New Description");
                                    if (!newDesc.isEmpty()) p.setDescription(newDesc);

                                    if (p.getListingType() == Product.ListingType.SELL) {
                                        double newPrice = ConsoleUI.readDouble("Enter New Price", 1, 500000);
                                        p.setPrice(newPrice);
                                    } else if (p.getListingType() == Product.ListingType.RENT) {
                                        double newRent = ConsoleUI.readDouble("Enter New Daily Rent", 1, 10000);
                                        p.setRentalPricePerDay(newRent);
                                    }

                                    Result<Void> uRes = productService.updateProduct(p);
                                    if (uRes.isSuccess()) ConsoleUI.printSuccess(uRes.getMessage());
                                    else ConsoleUI.printError(uRes.getMessage());
                                }
                            } catch (Exception e) {
                                ConsoleUI.printError(e.getMessage());
                            }
                        }
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 3 -> {
                    List<Product> myListings = productService.getSellerListings(student.getStudentId());
                    ConsoleUI.displayProductTable(myListings, student.getStudentId());
                    if (!myListings.isEmpty()) {
                        int pId = ConsoleUI.readInt("Enter Product ID to remove (or 0 to cancel)", 0, 999999);
                        if (pId > 0) {
                            Result<Void> dRes = productService.deleteProduct(pId, student.getStudentId());
                            if (dRes.isSuccess()) ConsoleUI.printSuccess(dRes.getMessage());
                            else ConsoleUI.printError(dRes.getMessage());
                        }
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 4 -> inSubmenu = false;
            }
        }
    }

    // =========================================================================
    // FEATURE 7: INCOMING REQUESTS SUBMENU
    // =========================================================================
    private void incomingRequestsMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("Incoming Requests");
            System.out.println("  1. Purchase Requests on my listings");
            System.out.println("  2. Rental Requests on my listings");
            System.out.println("  3. Donation Requests on my listings");
            System.out.println("  4. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select category", 1, 4);
            switch (choice) {
                case 1 -> {
                    List<PurchaseRequest> list = purchaseService.getIncomingRequests(student.getStudentId());
                    ConsoleUI.displayRequestsTable(list);
                    if (!list.isEmpty()) {
                        int reqId = ConsoleUI.readInt("Enter Request ID to process (or 0 to cancel)", 0, 999999);
                        if (reqId > 0) {
                            int act = ConsoleUI.readInt("1. ACCEPT Request | 2. REJECT Request", 1, 2);
                            if (act == 1) {
                                Result<Void> r = purchaseService.acceptPurchaseRequest(reqId, student);
                                if (r.isSuccess()) ConsoleUI.printSuccess(r.getMessage());
                                else ConsoleUI.printError(r.getMessage());
                            } else {
                                Result<Void> r = purchaseService.rejectPurchaseRequest(reqId, student);
                                if (r.isSuccess()) ConsoleUI.printSuccess(r.getMessage());
                                else ConsoleUI.printError(r.getMessage());
                            }
                        }
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> {
                    List<RentalRequest> list = rentalService.getIncomingRequests(student.getStudentId());
                    ConsoleUI.displayRequestsTable(list);
                    if (!list.isEmpty()) {
                        for (RentalRequest rr : list) {
                            System.out.println("  -> Req #" + rr.getRequestId() + " Rental Period: "
                                    + ConsoleUI.formatDate(rr.getStartDate()) + " to "
                                    + ConsoleUI.formatDate(rr.getEndDate())
                                    + " | Total: Rs." + String.format("%.2f", rr.getTotalCost()));
                        }
                        int reqId = ConsoleUI.readInt("Enter Request ID to process (or 0 to cancel)", 0, 999999);
                        if (reqId > 0) {
                            int act = ConsoleUI.readInt("1. ACCEPT Rental | 2. REJECT Rental", 1, 2);
                            if (act == 1) {
                                Result<Void> r = rentalService.acceptRentalRequest(reqId, student);
                                if (r.isSuccess()) ConsoleUI.printSuccess(r.getMessage());
                                else ConsoleUI.printError(r.getMessage());
                            } else {
                                Result<Void> r = rentalService.rejectRentalRequest(reqId, student);
                                if (r.isSuccess()) ConsoleUI.printSuccess(r.getMessage());
                                else ConsoleUI.printError(r.getMessage());
                            }
                        }
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 3 -> {
                    List<DonationRequest> list = donationService.getIncomingRequests(student.getStudentId());
                    ConsoleUI.displayRequestsTable(list);
                    if (!list.isEmpty()) {
                        int reqId = ConsoleUI.readInt("Enter Request ID to process (or 0 to cancel)", 0, 999999);
                        if (reqId > 0) {
                            int act = ConsoleUI.readInt("1. ACCEPT Donation Handover | 2. REJECT Request", 1, 2);
                            if (act == 1) {
                                Result<Void> r = donationService.acceptDonationRequest(reqId, student);
                                if (r.isSuccess()) ConsoleUI.printSuccess(r.getMessage());
                                else ConsoleUI.printError(r.getMessage());
                            } else {
                                Result<Void> r = donationService.rejectDonationRequest(reqId, student);
                                if (r.isSuccess()) ConsoleUI.printSuccess(r.getMessage());
                                else ConsoleUI.printError(r.getMessage());
                            }
                        }
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 4 -> inSubmenu = false;
            }
        }
    }

    // =========================================================================
    // FEATURE 8: TRANSACTION HISTORY SUBMENU
    // =========================================================================
    private void transactionHistoryMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("Transaction History");
            System.out.println("  1. My Purchase Requests & Orders");
            System.out.println("  2. My Rental Bookings");
            System.out.println("  3. My Donation Claims");
            System.out.println("  4. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select category", 1, 4);
            switch (choice) {
                case 1 -> {
                    List<PurchaseRequest> purchases = purchaseService.getBuyerHistory(student.getStudentId());
                    ConsoleUI.displayRequestsTable(purchases);
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> {
                    List<RentalRequest> rentals = rentalService.getRenterHistory(student.getStudentId());
                    ConsoleUI.displayRequestsTable(rentals);
                    for (RentalRequest rr : rentals) {
                        System.out.println("  -> Req #" + rr.getRequestId() + " Rental Period: "
                                + ConsoleUI.formatDate(rr.getStartDate()) + " to "
                                + ConsoleUI.formatDate(rr.getEndDate())
                                + " | Total: Rs." + String.format("%.2f", rr.getTotalCost()));
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 3 -> {
                    List<DonationRequest> donations = donationService.getRequesterHistory(student.getStudentId());
                    ConsoleUI.displayRequestsTable(donations);
                    ConsoleUI.pressEnterToContinue();
                }
                case 4 -> inSubmenu = false;
            }
        }
    }

    // =========================================================================
    // FEATURE 9: NOTIFICATIONS SUBMENU
    // =========================================================================
    private void notificationsMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            int unread = 0;
            try {
                unread = notificationDAO.getUnreadCount(student.getStudentId());
            } catch (Exception ignored) {
            }

            ConsoleUI.printSectionHeader("Notifications " + (unread > 0 ? "[" + unread + " NEW!]" : "[0 NEW]"));
            System.out.println("  1. View All Notifications");
            System.out.println("  2. Mark All Notifications as Read");
            System.out.println("  3. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 3);
            switch (choice) {
                case 1 -> {
                    try {
                        List<Notification> list = notificationDAO.findByStudentId(student.getStudentId());
                        if (list.isEmpty()) {
                            System.out.println("  (You have no notifications currently)");
                        } else {
                            Iterator<Notification> iterator = list.iterator();
                            while (iterator.hasNext()) {
                                Notification n = iterator.next();
                                String status = n.isRead() ? "[Read]" : "[NEW!]";
                                System.out.printf("  %-7s %-10s : %s (%s)%n",
                                        status, "[" + n.getType() + "]",
                                        n.getMessage(), ConsoleUI.formatDateTime(n.getCreatedAt()));
                            }
                        }
                    } catch (Exception e) {
                        ConsoleUI.printError("Error loading notifications: " + e.getMessage());
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> {
                    try {
                        notificationDAO.markAllAsRead(student.getStudentId());
                        ConsoleUI.printSuccess("All notifications marked as read.");
                    } catch (Exception e) {
                        ConsoleUI.printError("Error marking notifications: " + e.getMessage());
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 3 -> inSubmenu = false;
            }
        }
    }

    // =========================================================================
    // FEATURE 10: WISHLIST SUBMENU (SESSION-BASED)
    // =========================================================================
    private void wishlistMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("My Wishlist");
            System.out.println("  1. View My Wishlist");
            System.out.println("  2. Remove Product from Wishlist");
            System.out.println("  3. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 3);
            switch (choice) {
                case 1 -> {
                    if (wishlist.isEmpty()) {
                        ConsoleUI.printInfo("Your wishlist is currently empty. Browse the marketplace to add products!");
                    } else {
                        // Sort wishlist using Collections.sort (newest products first via Product.compareTo)
                        Collections.sort(wishlist);
                        ConsoleUI.printSectionHeader("My Wishlist (" + wishlist.size() + " items)");
                        ConsoleUI.displayProductTable(wishlist, student.getStudentId());
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> {
                    if (wishlist.isEmpty()) {
                        ConsoleUI.printInfo("Your wishlist is empty. There are no products to remove.");
                    } else {
                        ConsoleUI.displayProductTable(wishlist, student.getStudentId());
                        int prodId = ConsoleUI.readInt("Enter Product ID to remove (or 0 to cancel)", 0, 999999);
                        if (prodId > 0) {
                            boolean removed = false;
                            // Use Iterator to safely remove an element while iterating
                            Iterator<Product> iterator = wishlist.iterator();
                            while (iterator.hasNext()) {
                                Product item = iterator.next();
                                if (item.getProductId() == prodId) {
                                    iterator.remove();
                                    removed = true;
                                    ConsoleUI.printSuccess("Removed '" + item.getName() + "' from your wishlist.");
                                    break;
                                }
                            }
                            if (!removed) {
                                ConsoleUI.printWarning("Product #" + prodId + " was not found in your wishlist.");
                            }
                        }
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 3 -> inSubmenu = false;
            }
        }
    }

    /**
     * Prompts the student for a Product ID and adds it to their session wishlist,
     * preventing duplicates and own listings.
     */
    private void addToWishlistPrompt(Student student) {
        int prodId = ConsoleUI.readInt("Enter Product ID to add to Wishlist (or 0 to cancel)", 0, 999999);
        if (prodId == 0) return;

        try {
            Product product = productService.getProductById(prodId);

            if (product.getSellerId() == student.getStudentId()) {
                ConsoleUI.printWarning("You cannot add your own listing to your wishlist.");
                return;
            }

            // Check for duplicate product using a loop
            for (Product existing : wishlist) {
                if (existing.getProductId() == product.getProductId()) {
                    ConsoleUI.printWarning("'" + product.getName() + "' is already in your wishlist!");
                    return;
                }
            }

            wishlist.add(product);
            ConsoleUI.printSuccess("Added '" + product.getName() + "' to your wishlist!");
        } catch (Exception e) {
            ConsoleUI.printError(e.getMessage());
        }
    }

    // =========================================================================
    // FEATURE 11: REPORTS & DATA EXPORT SUBMENU
    // =========================================================================
    private void reportsAndExportMenu(Student student) {
        boolean inSubmenu = true;
        while (inSubmenu && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("Reports & Data Export");
            System.out.println("  1. Export My Listings to CSV");
            System.out.println("  2. View Saved Reports");
            System.out.println("  3. Back to Main Dashboard");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select an option", 1, 3);
            switch (choice) {
                case 1 -> {
                    List<Product> myListings = productService.getSellerListings(student.getStudentId());
                    if (myListings.isEmpty()) {
                        ConsoleUI.printInfo("You have no listings to export.");
                    } else {
                        String filePath = FileManager.exportListingsToCSV(student, myListings);
                        if (filePath != null) {
                            ConsoleUI.printSuccess("Listings exported successfully to: " + filePath);
                        }
                    }
                    ConsoleUI.pressEnterToContinue();
                }
                case 2 -> viewSavedReports();
                case 3 -> inSubmenu = false;
            }
        }
    }

    /**
     * Lists saved CSV reports in data/reports/ and displays the selected file's contents.
     * Returns to the Reports & Data Export submenu when done.
     */
    private void viewSavedReports() {
        boolean viewing = true;
        while (viewing && authService.isLoggedIn()) {
            ConsoleUI.printSectionHeader("View Saved Reports");
            List<File> files = FileManager.getSavedReports();

            if (files.isEmpty()) {
                ConsoleUI.printInfo("No saved CSV reports found in 'data/reports/'.");
                ConsoleUI.printInfo("Use Export My Listings to CSV first.");
                ConsoleUI.pressEnterToContinue();
                return;
            }

            for (int i = 0; i < files.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + files.get(i).getName());
            }
            System.out.println("  0. Back to Reports & Data Export");
            System.out.println("----------------------------------------------------------------------------");

            int choice = ConsoleUI.readInt("Select a file number to view", 0, files.size());
            if (choice == 0) {
                viewing = false;
            } else {
                File selected = files.get(choice - 1);
                ConsoleUI.printSectionHeader("Reading: " + selected.getName());
                List<String> lines = FileManager.readReportFile(selected);
                if (lines.isEmpty()) {
                    ConsoleUI.printInfo("(File is empty)");
                } else {
                    for (String line : lines) {
                        System.out.println("  " + line);
                    }
                }
                ConsoleUI.pressEnterToContinue();
            }
        }
    }
}
