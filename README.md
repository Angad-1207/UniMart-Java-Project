# UniMart – Chitkara University Student Marketplace

![Java](https://img.shields.io/badge/Java-JDK%2021%2F26-orange)
![MySQL](https://img.shields.io/badge/Database-MySQL%208.0-blue)
![Architecture](https://img.shields.io/badge/Architecture-Console%20Layered%20(DAO%2BService)-green)
![Status](https://img.shields.io/badge/Status-Fully%20Functional%20%26%20Verified-brightgreen)

UniMart is a Java console-based marketplace application developed exclusively for students of **Chitkara University**. It enables students to **Buy, Sell, Rent, and Donate** products (academic textbooks, lab kits, electronics, sports gear, drafters, stationery) within their campus community.

---

## 🌟 Key Features & Architecture

1. **Clean Marketplace Menus & Navigation**
   - Professional, user-friendly labels with technical syllabus terminology completely removed from all console screens.
   - Separate, direct access from the **Main Menu** to:
     - **Browse Products**
     - **Community Rentals**
     - **Community Donations**
   - Nested student dashboard with intuitive navigation across all student operations.

2. **Unlimited Student Product Listings**
   - Students can list as many products as they want without any arbitrary limit or 2-product restriction.
   - Comprehensive **My Listings** feature to view, edit, and delete listings.

3. **Community Donations & Rentals (30 Predefined Listings)**
   - Dedicated **UniMart Community** student identity (`community@chitkara.edu.in`).
   - **Exactly 15 Default Donation Products**: Engineering Mathematics, DSA books, drafting kits, calculators, lab manuals, and notes—all at Rs.0.00 (`DONATE`) with status `AVAILABLE`.
   - **Exactly 15 Default Rental Products**: Advanced scientific/graphing calculators, Arduino/Raspberry Pi kits, digital multimeters, badminton rackets, basketballs, and presentation remotes (`RENT`) with nominal daily rates and status `AVAILABLE`.
   - 100% idempotent database seeding via `DatabaseSeeder.java` and SQL seed scripts.

4. **Product Ownership & Meaningful Display via SQL JOINs**
   - Related database information is retrieved through existing foreign key relationships:
     - `rental_requests.product_id → products.seller_id → students.student_id` (Owner)
     - `rental_requests.renter_id → students.student_id` (Requester)
     - `products.category_id → categories.category_id` (Category)
   - Console displays meaningful names for products, categories, requesters, and owners instead of bare IDs.
   - Clear ownership indicator in tables (`[MY LISTING]`, `[OTHER STUDENT]`, `[COMMUNITY LISTING]`).
   - Self-action blocking prevents purchasing, renting, or claiming one's own products.

5. **Direct Password Authentication**
   - Direct password comparison during login for academic project evaluation and demonstration.
   - Preserves existing student accounts and passwords without data corruption or hashing conflicts.

6. **Chitkara University Domain Validation**
   - Enforces the `@chitkara.edu.in` university email domain during registration.
   - Rejects non-university domains via custom checked `InvalidEmailException`.

7. **Multithreaded Background Notification System**
   - Background daemon worker thread following the Producer-Consumer pattern with synchronized queue and guarded blocks (`wait()` / `notifyAll()`).

8. **Session-Based Student Wishlist (Feature 10)**
   - Students can add products to their wishlist while browsing the catalog (`[W]`) or by Product ID.
   - Prevents duplicate entries and blocks adding own listings.
   - View sorted wishlist items and safely remove items using `Iterator`.

9. **Reports & Data Export (Feature 11)**
   - Dedicated **Reports & Data Export** submenu in the Student Dashboard with three options:
     1. **Export My Listings to CSV**: Exports the logged-in student's product listings to `data/reports/` using `FileWriter` and `BufferedWriter`.
     2. **View Saved Reports**: Lists saved CSV reports in `data/reports/` and displays their contents line by line using `FileReader` and `BufferedReader`.
     3. **Back to Main Dashboard**: Returns to the main Student Dashboard.

10. **Indian Date Format (`DD/MM/YYYY`)**
    - All displayed dates across product tables, product details, profile membership, rental periods, request history, and CSV exports use the Indian `DD/MM/YYYY` format (and `DD/MM/YYYY hh:mm a` for timestamps) via `DateTimeFormatter`.

---

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| **Language** | Java (JDK 21 / 26 compatible) |
| **Paradigm** | Core Java, OOP, Generics, Collections (`ArrayList`, `Iterator`), File I/O (`BufferedWriter`/`BufferedReader`), `DateTimeFormatter` |
| **Database** | MySQL 8.0 (InnoDB engine with 7 relational tables, Foreign Keys and Indexes) |
| **Driver** | MySQL Connector/J 8.3.0 |
| **Interface** | Formatted ANSI Console UI |
| **Tooling** | Pure `javac` / `java` (no external build engines like Maven or Gradle required) |

---

## 🗄️ Database Tables (Preserved 7 Tables)

The database schema preserves exactly seven core relational tables:

1. `students`: Student user accounts, login credentials, and registration timestamps.
2. `categories`: Product category definitions (Electronics, Books, Stationery, Clothing, Accessories, Sports, Other).
3. `products`: Marketplace items listed for sale, rent, or donation, linked to `students(seller_id)` and `categories(category_id)`.
4. `purchase_requests`: Purchase requests from buyers to sellers with ACID transaction status.
5. `rental_requests`: Daily rental booking requests with date ranges and conflict checks.
6. `donation_requests`: Free giveaway requests with recipient message and status.
7. `notifications`: Real-time student alerts processed by the background thread.

---

## 📁 Project Directory Structure

```
UniMart/
├── src/
│   └── com/unimart/
│       ├── Main.java                          # Bootstrap, daemon launcher, shutdown hooks
│       ├── VerificationTest.java              # 8-test automated compliance verification suite
│       ├── model/
│       │   ├── Student.java                   # Student entity (encapsulation)
│       │   ├── Product.java                   # Product entity (implements Comparable)
│       │   ├── Request.java                   # Abstract base class with joined owner/category
│       │   ├── PurchaseRequest.java           # Purchase request (inheritance/polymorphism)
│       │   ├── RentalRequest.java             # Rental booking request
│       │   ├── DonationRequest.java           # Donation claim request
│       │   ├── Notification.java              # Priority-based notification (Comparable)
│       │   └── Searchable.java                # Interface for catalog searching
│       ├── dao/
│       │   ├── StudentDAO.java                # Student JDBC CRUD & email HashSet
│       │   ├── ProductDAO.java                # Product JDBC CRUD, category & price sets
│       │   ├── PurchaseRequestDAO.java        # Purchase requests with SQL JOINs (Owner/Category)
│       │   ├── RentalRequestDAO.java          # Rental requests with SQL JOINs & date checks
│       │   ├── DonationRequestDAO.java        # Donation requests with SQL JOINs & transactions
│       │   └── NotificationDAO.java           # Notification persistence
│       ├── service/
│       │   ├── AuthService.java               # Authentication, direct password comparison
│       │   ├── ProductService.java            # Product management, search, filtering, sorting
│       │   ├── PurchaseService.java           # Buy request workflow & producer logic
│       │   ├── RentalService.java             # Rent calculations & schedule validation
│       │   └── DonationService.java           # Non-profit donation claim processing
│       ├── console/
│       │   ├── ConsoleUI.java                 # Formatted banners, tables, ANSI colors, prompts
│       │   ├── MainMenu.java                  # Main menu with direct Rentals/Donations options
│       │   └── DashboardMenu.java             # Authenticated student dashboard (12 options incl. Wishlist & Reports)
│       ├── util/
│       │   ├── DatabaseConnection.java        # Singleton connection manager
│       │   ├── DatabaseSeeder.java            # Idempotent community seeder (15 donations + 15 rentals)
│       │   ├── FileManager.java               # CSV export & saved report file reader (data/reports/)
│       │   ├── InputValidator.java            # Regex validation & Chitkara domain checks
│       │   ├── NotificationProcessor.java     # Multithreading worker (Producer-Consumer)
│       │   └── Result.java                    # Generic Result<T> wrapper
│       ├── exception/
│       │   ├── InvalidEmailException.java     # Checked custom exception
│       │   ├── DuplicateRegistrationException.java
│       │   ├── ProductNotFoundException.java  # Unchecked custom exception
│       │   └── InvalidRequestException.java
│       └── generic/
│           └── Paginator.java                 # Generic in-memory Paginator<T>
├── lib/
│   └── mysql-connector-j-8.3.0.jar           # Official MySQL JDBC Driver
├── database/
│   ├── schema.sql                             # DDL table creation script (7 tables)
│   ├── seed.sql                               # Initial demo dataset (80 products: 50 student, 15 rentals, 15 donations)
│   └── migration_update.sql                   # Safe non-destructive update script for existing DB
├── docs/
│   ├── PROJECT_DOCUMENTATION.md               # Complete architectural specifications
│   ├── SYLLABUS_MAPPING.md                    # Syllabus concept mapping
│   └── TEST_CASES.md                          # Comprehensive test execution records
├── .gitignore
├── build.bat                                  # Windows 1-click compilation script
└── run.bat                                    # Windows 1-click execution script
```

---

## ⚙️ Prerequisites & Setup Instructions

### 1. Requirements
- **Java Development Kit (JDK 21 or later)**: Ensure `javac` and `java` are available on your system `PATH`.
- **MySQL Server 8.0**: Ensure the MySQL service is running on `localhost:3306`.

### 2. Database Initialization

#### For a Fresh Database Setup (Initial Demo Dataset - Exactly 80 Products):
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

#### For Updating an Existing Database Safely (Non-Destructive Migration):
```powershell
Get-Content -Path database/migration_update.sql -Raw | mysql -u root -p unimart_db
```
*(Preserves all genuine student accounts, passwords, requests, and listings while removing only unreferenced test duplicates).*

---

## 🚀 Compilation & Running

### Windows (1-Click Batch Files)
- **Compile:** Run `build.bat` (or `./build.bat` in PowerShell).
- **Launch Application:** Run `run.bat` (or `./run.bat` in PowerShell).

### Running the Automated Verification Suite
```cmd
java -cp "bin;lib/*" com.unimart.VerificationTest
```
*(Executes all 8 comprehensive verification checks testing 100% of requirements).*
