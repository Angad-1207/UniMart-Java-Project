# UniMart – Chitkara University Student Marketplace
A student-focused campus marketplace built using Core Java, JDBC and MySQL, following a layered architecture.

![Java](https://img.shields.io/badge/Java-JDK%2021%2B-orange)
![MySQL](https://img.shields.io/badge/Database-MySQL%208.0-blue)
![Architecture](https://img.shields.io/badge/Architecture-Layered%20Architecture-green)

**A Java-Based Campus Marketplace for Buying, Selling, Renting and Donating Products.**

UniMart is a console-based student marketplace developed for **Chitkara University**. It provides a common platform where students can buy, sell, rent and donate academic and everyday products within their university community.

The application is developed using **Core Java, Object-Oriented Programming and MySQL**, following a layered architecture that separates user interaction, business logic, database operations and application models.

UniMart aims to make student-to-student transactions more accessible, organized and convenient while encouraging the reuse of educational resources and other useful products.

---

## Key Features

### 1. Student Registration and Authentication
- Registration restricted to Chitkara University email addresses (`@chitkara.edu.in`).
- Input validation and duplicate account prevention.
- Direct password comparison during login.
- Custom checked exceptions for invalid email addresses and duplicate registration.
- Student login and logout functionality.

### 2. Student Marketplace
- Browse products listed by students and the UniMart Community.
- View product details, prices, listing dates (`DD/MM/YYYY`) and ownership information.
- Search, filter and sort available products.
- Display listings in ascending Product ID order.
- Filter products using categories and available price points.
- Prevent students from purchasing, renting or claiming their own listings.

### 3. Buying and Selling
- Create unlimited product listings for sale.
- Browse available products.
- Submit purchase requests.
- Manage incoming and outgoing purchase requests.
- Accept or reject purchase requests.
- Track request status and transaction history.
- Edit and delete personal product listings.

### 4. Rental Management
- Browse products available for rent.
- Submit rental requests with start and end dates in Indian `DD/MM/YYYY` format.
- Calculate rental costs based on rental duration.
- Validate rental schedules and prevent conflicting bookings.
- Manage incoming and outgoing rental requests.
- Track rental request status and rental periods.

### 5. Community Donations
- Dedicated UniMart Community identity.
- Predefined academic resources available for donation.
- Browse and claim donated products.
- Process donation requests through the application.
- Manage donation requests and their statuses.

### 6. Notification System
- Background notification processing using Java multithreading.
- Producer-Consumer design pattern.
- Synchronized notification queue.
- Thread coordination using `wait()` and `notifyAll()`.
- Background daemon worker thread.
- Notification persistence using MySQL.

### 7. Student Wishlist
- Session-based wishlist allowing students to save products while browsing the marketplace (`[W]`) or by Product ID.
- Prevents duplicate products and blocks adding a student's own listings.
- Displays sorted wishlist items using `Collections.sort()` and shows a clear message when empty.
- Safely removes products from the wishlist using `Iterator`.

### 8. Reports and Data Export
- Export personal marketplace listings into CSV files.
- Generate individual listing reports for logged-in students with Indian `DD/MM/YYYY` listing dates.
- Automatically create the reports directory when required.
- Save exported CSV reports inside `data/reports/`.
- View previously saved CSV reports.
- Read and display report contents line by line.
- File handling using Java I/O classes such as `File`, `FileWriter`, `BufferedWriter`, `FileReader` and `BufferedReader`.
- Automatic resource management using try-with-resources.

### 9. Console Navigation and Indian Date Formatting
- Public marketplace browsing.
- Student registration and authentication.
- Student dashboard with 11 main features and Logout (12 menu options).
- Feature-specific nested menus, including dedicated **My Wishlist** and **Reports & Data Export** submenus.
- Separate back, logout and exit operations.
- Formatted console interface with ANSI colors.
- Consistent Indian date formatting (`DD/MM/YYYY`, and `DD/MM/YYYY hh:mm a` for timestamps) across product tables, profile details, rental dates, notifications, transaction history and CSV exports using `DateTimeFormatter`.

---

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java (JDK 21 or later) |
| Database | MySQL 8.0 |
| Database Connectivity | JDBC |
| JDBC Driver | MySQL Connector/J 8.3.0 |
| Programming Concepts | OOP, Collections (`ArrayList`, `Iterator`), Generics, Exception Handling, Multithreading, Comparable, Comparator, Stream API, Date-Time API (`DateTimeFormatter`) |
| User Interface | Formatted Java Console |
| File Handling | Java I/O, `File`, `FileReader`, `FileWriter`, `BufferedReader`, `BufferedWriter` and CSV |
| Compilation | `javac` and Java |
| Build System | Windows Batch Files |

---

## Project Architecture

UniMart follows a layered architecture to separate application responsibilities and improve code organization.

```text
                  USER
                    |
                    v
              CONSOLE LAYER
         MainMenu / DashboardMenu
                    |
                    v
               SERVICE LAYER
        Business Logic and Validation
                    |
                    v
                 DAO LAYER
          Database Operations (JDBC)
                    |
                    v
              MYSQL DATABASE
```

### Main Java Packages

| Package | Responsibility |
|---|---|
| `model` | Student, Product, Request and Notification entities |
| `console` | Menus, navigation, date formatting and console interface |
| `service` | Authentication, marketplace and transaction logic |
| `dao` | Database operations and CRUD functionality using JDBC |
| `util` | Database connection, validation, file handling and notifications |
| `exception` | Custom exception handling |
| `generic` | Reusable generic components such as `Paginator<T>` |

---

## Java Concepts Used in the Project

The following Java concepts are used to implement different features of UniMart.

| Java Concept | Where It Is Used | Purpose |
|---|---|---|
| Classes and Objects | `model`, `service`, `dao` packages | Represent students, products, requests and application operations using objects. |
| Object-Oriented Programming | Throughout the project | Organizes application functionality into classes and objects. |
| Encapsulation | Model classes | Protects object data and provides controlled access to class members. |
| Constructors | Model and other classes | Initialize objects when they are created. |
| Inheritance | Request model classes | Reuses common properties and behaviour through the base `Request` class. |
| Polymorphism | Request subclasses | Supports specialized purchase, rental and donation request implementations. |
| Abstraction | Abstract `Request` class | Provides a common structure for different request types. |
| Interfaces | `Searchable` | Defines common searching behaviour. |
| Exception Handling | `exception` package and database operations | Handles errors using built-in and custom exceptions. |
| Custom Exceptions | `InvalidEmailException`, `DuplicateRegistrationException`, `ProductNotFoundException`, `InvalidRequestException` | Handles application-specific error conditions. |
| Collections Framework | Marketplace, wishlist and request management | Stores and manages groups of products, students and requests. |
| ArrayList | Product, wishlist and request operations | Stores collections of application objects, including the session wishlist. |
| Iterator | `DashboardMenu.java` (Wishlist & Notifications) | Safely traverses and removes items from collections without `ConcurrentModificationException`. |
| Collections Utility | `DashboardMenu.java` | Sorts wishlist items using `Collections.sort()`. |
| HashSet and TreeSet | Student and product operations | Supports unique-value storage and sorted data. |
| Generics | `generic` package – `Paginator<T>` and `Result<T>` | Creates reusable components that can work with different data types. |
| JDBC | `dao` package and `DatabaseConnection.java` | Connects Java with MySQL and performs database operations. |
| SQL JOINs | DAO classes | Retrieves related information such as product owners, categories and requesters. |
| Comparable | `Product` and `Notification` | Defines natural ordering of objects. |
| Comparator | Product sorting operations | Supports customized sorting of data. |
| Date-Time API (`DateTimeFormatter`) | `ConsoleUI.java`, `FileManager.java`, `RentalService.java`, `DashboardMenu.java` | Formats and parses dates in Indian `DD/MM/YYYY` format and timestamps in `DD/MM/YYYY hh:mm a`. |
| Multithreading | Notification processing | Allows notification processing to run in a separate thread. |
| Synchronization | Notification queue | Coordinates access to shared resources between threads. |
| Producer-Consumer Pattern | Notification system | Coordinates notification production and background processing. |
| Daemon Threads | Notification processor | Runs background notification processing without preventing application shutdown. |
| Lambda Expressions | Thread and collection operations where implemented | Provides concise functional expressions. |
| Stream API | Search, filtering and data processing | Processes collections using Stream API operations where implemented. |
| File Handling | `FileManager.java` | Reads and writes CSV reports using Java I/O classes (`File`, `exists()`, `mkdirs()`, `listFiles()`). |
| BufferedReader and BufferedWriter | Report reading and exporting | Reads and writes text efficiently using buffered operations (`readLine()`, `write()`, `newLine()`). |
| FileWriter and FileReader | CSV report operations | Writes and reads saved report files. |
| Try-with-resources | File handling | Automatically closes file resources after operations. |
| Packages | `com.unimart` and its subpackages | Organizes related Java classes into logical groups. |
| String Handling | Registration, login, search and validation | Processes and validates textual input. |
| Access Modifiers | Classes and their members | Controls access to classes, methods and variables. |

---

## Project Directory Structure

```text
UniMart/
│
├── src/
│   └── com/unimart/
│       ├── Main.java
│       ├── VerificationTest.java
│       │
│       ├── model/
│       │   ├── Student.java
│       │   ├── Product.java
│       │   ├── Request.java
│       │   ├── PurchaseRequest.java
│       │   ├── RentalRequest.java
│       │   ├── DonationRequest.java
│       │   ├── Notification.java
│       │   └── Searchable.java
│       │
│       ├── console/
│       │   ├── ConsoleUI.java
│       │   ├── MainMenu.java
│       │   └── DashboardMenu.java
│       │
│       ├── dao/
│       │   ├── StudentDAO.java
│       │   ├── ProductDAO.java
│       │   ├── PurchaseRequestDAO.java
│       │   ├── RentalRequestDAO.java
│       │   ├── DonationRequestDAO.java
│       │   └── NotificationDAO.java
│       │
│       ├── service/
│       │   ├── AuthService.java
│       │   ├── ProductService.java
│       │   ├── PurchaseService.java
│       │   ├── RentalService.java
│       │   └── DonationService.java
│       │
│       ├── util/
│       │   ├── DatabaseConnection.java
│       │   ├── DatabaseSeeder.java
│       │   ├── InputValidator.java
│       │   ├── NotificationProcessor.java
│       │   ├── FileManager.java
│       │   └── Result.java
│       │
│       ├── exception/
│       │   ├── InvalidEmailException.java
│       │   ├── DuplicateRegistrationException.java
│       │   ├── ProductNotFoundException.java
│       │   └── InvalidRequestException.java
│       │
│       └── generic/
│           └── Paginator.java
│
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   └── migration_update.sql
│
├── lib/
│   └── mysql-connector-j-8.3.0.jar
│
├── data/
│   └── reports/
│       └── Generated CSV Reports
│
├── .gitignore
├── build.bat
├── run.bat
└── README.md
```

---

## Prerequisites

Install the following before running UniMart:

1. **Java Development Kit (JDK 21 or later)** with `java` and `javac` available in the system PATH.
2. **MySQL Server 8.0** running on your computer.
3. MySQL configured with the credentials used by the application.

The MySQL Connector/J driver is included in the `lib` directory.

## Installation and Setup

### Step 1: Clone the Repository

```bash
git clone https://github.com/Angad-1207/UniMart-Java-Project.git
cd UniMart-Java-Project
```

### Step 2: Configure Database Connection

Open:

```text
src/com/unimart/util/DatabaseConnection.java
```

Configure your local MySQL connection URL, username and password.

**Important:** Do not publish personal database credentials on GitHub.

### Step 3: Initialize the Database

For a fresh installation, execute:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

For updating an existing database, use the provided migration script where appropriate:

```powershell
Get-Content -Path database/migration_update.sql -Raw | mysql -u root -p unimart_db
```

The application also includes automatic community data seeding through `DatabaseSeeder.java`.

**Note:** The schema script is intended for fresh database initialization. Do not execute it on an existing database without checking its effects on existing data.

### Step 4: Compile the Application

On Windows, execute:

```bash
build.bat
```

### Step 5: Run UniMart

Execute:

```bash
run.bat
```

The UniMart application will start in the console.

### Step 6: After login

After logging in:

1. Open the student dashboard.
2. Use **3. Browse Products** (`[W]`) and **10. My Wishlist** to add, view and remove wishlist items.
3. Select **11. Reports & Data Export**.
4. Select **Export My Listings to CSV** to generate a CSV report.
5. Select **View Saved Reports** to view previously generated reports.
6. Can buy,sell or rent products using browse products.

Exported reports are stored inside:

```text
data/reports/
```

---
## Troubleshooting

If you face problems while setting up or running UniMart, check the following:

| Problem | What to Check |
|---|---|
| Database connection failed | Make sure MySQL Server is running and the database credentials are correct. |
| MySQL connection refused | Verify the database host (`localhost`) and port (`3306`). |
| MySQL JDBC Driver not found | Check that the MySQL Connector/J JAR file is present inside the `lib` directory. |
| Java compilation failed | Verify that JDK 21 or later is installed and configured in the system PATH. |
| Application does not start | Run `build.bat` successfully before executing `run.bat`. |
| Database or table not found | Make sure the database initialization scripts have been executed. |

**Tip:** Check the error message displayed in the console before troubleshooting. It can help identify whether the problem is related to Java compilation, JDBC connectivity or MySQL configuration.

## Academic Information

| Detail | Information |
|---|---|
| Project | UniMart – Chitkara University Student Marketplace |
| Course | Programming in Java |
| Assessment | Continuous Assessment 4 (CA-4) |
| Program | B.Tech – Computer Science and Engineering |
| Semester | 3rd Semester |
| Submitted To | Dr. Heena Wadhwa (Professor) |
| University | Chitkara University, Punjab |

---

## Contributors

Developed collaboratively as a group academic project.

**Submitted by:**
- **Bhoomi Bansal** – `2510990968`
- **Prapti Chadha** – `2510990865`
- **Angad Singh Walia** – `2510990376`

**Submitted to:**
- **Dr. Heena Wadhwa** (Professor), Chitkara University, Punjab

---

**UniMart – Connecting Students Through a Shared Campus Marketplace.**
**Documentation:** This README provides an overview of the existing implementation, project structure, technologies, Java concepts, and installation instructions.
