# UniMart – Chitkara University Student Marketplace

![Java](https://img.shields.io/badge/Java-JDK%2021%2F26-orange)
![MySQL](https://img.shields.io/badge/Database-MySQL%208.0-blue)
![Architecture](https://img.shields.io/badge/Architecture-Console%20Layered%20(DAO%2BService)-green)
![Status](https://img.shields.io/badge/Status-Fully%20Functional%20%26%20Tested%20(20%2F20%20Tests%20Passed)-brightgreen)

UniMart is a console-based marketplace application developed exclusively for students of **Chitkara University**. It enables students to **Buy, Sell, Rent, and Donate** products (academic textbooks, lab kits, electronics, sports gear, drafters, stationery) within their campus community.

Developed for the **3rd-Semester BTech CSE "Programming in Java" Continuous Assessment 3 (CA-3)**, UniMart comprehensively integrates every topic from **Lectures 1 to 54** of the official syllabus into real marketplace workflows—without any artificial or disconnected demonstration classes.

---

## 🌟 Key Features & Improvements

1. **Nested Dashboard Navigation System**
   - Implements beginner-friendly `while`-loop submenus across all Student Dashboard features.
   - Users remain within their selected feature until explicitly choosing **Back to Main Dashboard**.
   - After completing any sub-feature operation, pressing `[ENTER]` redisplays the feature submenu.
   - Clear distinction between **Back to Main Dashboard**, **Logout** (returns to guest Main Navigation), and **Exit Application** (graceful shutdown with background thread termination).

2. **Public Marketplace Catalog (Ascending Product ID Sorting)**
   - Displays all available products in strictly ascending order of Product ID (lowest ID first).
   - Includes `SELL`, `RENT`, and `DONATE` listings.
   - Aligned console table with separate **Owner** column.
   - Integrated with generic `Paginator<T>` for clean browsing without logging in.

3. **Community Donations & Rentals (30 Predefined Campus Listings)**
   - Dedicated **UniMart Community** student identity (`community@chitkara.edu.in`).
   - **Exactly 15 Default Donation Products**: Engineering Mathematics, DSA books, drafters, calculators, lab manuals, and notes—all at Rs.0.00 (`DONATE`).
   - **Exactly 15 Default Rental Products**: Advanced scientific/graphing calculators, Arduino/Raspberry Pi kits, digital multimeters, badminton rackets, basketballs, and presentation remotes (`RENT`).
   - 100% idempotent database seeding via `DatabaseSeeder.java` and `database/migration_update.sql` (zero duplicate listings upon multiple runs).

4. **Product Ownership & Self-Action Blocking**
   - Distinct **Owner** column formatted in all product tables:
     - `Angad Singh Walia [MY LISTING]`
     - `Aarav Sharma [OTHER STUDENT]`
     - `UniMart Community [COMMUNITY LISTING]`
   - Displays detailed product information and prevents self-purchasing, self-renting, or self-claiming:
     `[WARNING] This is your own listing. You cannot purchase, rent or claim your own product.`

5. **Professional About UniMart Section**
   - Enhanced console presentation featuring prominent ANSI color styling (Chitkara red/white theme), structured section headers, and formatted borders.

6. **Chitkara University Exclusive Registration & Security**
   - Strictly enforces the `@chitkara.edu.in` domain.
   - Rejects personal domains (`gmail.com`, `yahoo.com`, etc.) via custom checked `InvalidEmailException`.
   - Passwords securely hashed with **PBKDF2WithHmacSHA256** and cryptographic salts.

7. **Multithreaded Notification System**
   - Daemon worker thread following the **Producer-Consumer** pattern with synchronized queue and guarded blocks (`wait()` / `notifyAll()`).

---

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| **Language** | Java (JDK 21 / 26 compatible) |
| **Paradigm** | Core Java, Object-Oriented Programming, Generics |
| **Database** | MySQL 8.0 (InnoDB engine with Foreign Keys and Indexes) |
| **Driver** | MySQL Connector/J 8.3.0 |
| **Interface** | Formatted ANSI Console UI |
| **Tooling** | Pure `javac` / `java` (no external build engines like Maven or Gradle required) |

---

## 📁 Project Directory Structure

```
UniMart/
├── src/
│   └── com/unimart/
│       ├── Main.java                          # Bootstrap, daemon launcher, shutdown hooks
│       ├── VerificationTest.java              # 20-test automated verification suite
│       ├── model/
│       │   ├── Student.java                   # Student entity (encapsulation)
│       │   ├── Product.java                   # Product entity (implements Comparable)
│       │   ├── Request.java                   # Abstract base class
│       │   ├── PurchaseRequest.java           # Purchase request (inheritance/polymorphism)
│       │   ├── RentalRequest.java             # Rental booking request
│       │   ├── DonationRequest.java           # Donation claim request
│       │   ├── Notification.java              # Priority-based notification (Comparable)
│       │   ├── Searchable.java                # Interface for catalog searching
│       │   └── Exportable.java                # Interface for CSV export
│       ├── dao/
│       │   ├── StudentDAO.java                # Student JDBC CRUD & email HashSet
│       │   ├── ProductDAO.java                # Product JDBC CRUD, LinkedHashSet, TreeSet (ID ASC)
│       │   ├── PurchaseRequestDAO.java        # ACID Transactions (commit/rollback, ID ASC)
│       │   ├── RentalRequestDAO.java          # Rental booking & conflict checks (ID ASC)
│       │   ├── DonationRequestDAO.java        # Donation claims & transactions (ID ASC)
│       │   └── NotificationDAO.java           # Notification persistence
│       ├── service/
│       │   ├── AuthService.java               # Auth, domain checks, PBKDF2 hashing
│       │   ├── ProductService.java            # Stream API search, filter, sort, community methods
│       │   ├── PurchaseService.java           # Buy request workflow & producer logic
│       │   ├── RentalService.java             # Rent calculations & schedule validation
│       │   ├── DonationService.java           # Non-profit donation claim processing
│       │   └── ReportService.java             # Metrics aggregation & stream reduction
│       ├── console/
│       │   ├── ConsoleUI.java                 # Formatted banners, 2D array tables, ANSI colors, prompts
│       │   ├── MainMenu.java                  # Guest menu with Community submenu & About UniMart
│       │   └── DashboardMenu.java             # Authenticated student dashboard with nested submenus
│       ├── util/
│       │   ├── DatabaseConnection.java        # Singleton connection manager
│       │   ├── DatabaseSeeder.java            # Idempotent community seeder (15 donations + 15 rentals)
│       │   ├── InputValidator.java            # Regex validation & Chitkara domain checks
│       │   ├── NotificationProcessor.java     # Multithreading worker (Producer-Consumer)
│       │   ├── FileManager.java               # Byte/Char streams, StreamTokenizer, CSV I/O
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
│   ├── schema.sql                             # DDL table creation script
│   ├── seed.sql                               # Complete database seed script (Idempotent)
│   └── migration_update.sql                   # Safe non-destructive update script for existing DB
├── data/
│   └── sample_products.csv                    # Sample file for CSV import
├── reports/                                   # Target directory for exported reports
├── docs/
│   ├── PROJECT_DOCUMENTATION.md               # Complete architectural specifications
│   ├── SYLLABUS_MAPPING.md                    # Line-by-line mapping for Lectures 1–54
│   └── TEST_CASES.md                          # Comprehensive test execution records (20 tests)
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

#### For a Fresh Installation:
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

#### For an Existing Database Installation:
Run the safe, non-destructive migration script which will preserve all existing student accounts and products while adding the UniMart Community identity and the 30 default listings:
```bash
mysql -u root -p unimart_db < database/migration_update.sql
```

*(Note: The Java application also includes automatic idempotent seeding on startup via `DatabaseSeeder.java`).*

---

## 🚀 Compilation & Running

### Windows (1-Click Batch Files)
- **Compile:** Run `build.bat`.
- **Launch Application:** Run `run.bat`.

### Running the Automated Verification Suite
```cmd
java -cp "bin;lib/*" com.unimart.VerificationTest
```
*(All 20 comprehensive unit and workflow tests pass automatically).*

---

## 🎓 Syllabus & Rubric Alignment (CA-3)

- **Problem Statement (3 Marks)**: Addresses fragmentation, safety risks, and waste in university student commerce through an authentic internal network.
- **Objectives & Scope (2 Marks)**: Clear, achievable functional scope covering buy, sell, rent, and donate models.
- **Project Design & Prototype (9 Marks)**: Robust 5-layer decoupled architecture, relational schema with foreign key integrity, and interactive console flow with nested submenus.
- **Course Concepts Integration (6 Marks)**: 100% of Lectures 1 to 54 mapped with line-level code references in `docs/SYLLABUS_MAPPING.md`.
- **Code Quality & Documentation (5 Marks)**: Clean naming conventions, exhaustive test records in `docs/TEST_CASES.md`, and zero compiler warnings.
