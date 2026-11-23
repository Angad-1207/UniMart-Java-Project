# UniMart – Chitkara University Student Marketplace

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
- Secure password hashing using PBKDF2WithHmacSHA256 with cryptographic salts.
- Student login and logout functionality.

### 2. Student Marketplace
- Browse products listed by students and the UniMart Community.
- View product details, prices and ownership information.
- Search, filter and sort available products.
- Display listings in ascending Product ID order.
- Prevent students from purchasing, renting or claiming their own listings.

### 3. Buying and Selling
- Create product listings for sale.
- Browse available products.
- Submit purchase requests.
- Manage incoming and outgoing purchase requests.
- Track request status.

### 4. Rental Management
- Browse products available for rent.
- Submit rental requests with start and end dates.
- Calculate rental costs based on rental duration.
- Validate rental schedules and prevent conflicting bookings.
- Manage rental requests.

### 5. Community Donations
- Dedicated UniMart Community identity.
- Predefined academic resources available for donation.
- Browse and claim donated products.
- Process donation requests through the application.

### 6. Notification System
- Background notification processing using Java multithreading.
- Producer-Consumer design pattern.
- Synchronized notification queue.
- Thread coordination using `wait()` and `notifyAll()`.
- Notification persistence using MySQL.

### 7. Reports and File Management
- CSV import and export functionality.
- File handling using Java I/O streams.
- Marketplace and transaction report generation.
- Data processing and aggregation.

### 8. Console Navigation
- Public marketplace browsing.
- Student authentication and dashboard.
- Feature-specific nested menus.
- Separate back, logout and exit operations.
- Formatted console interface.

---

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java (JDK 21 or later) |
| Database | MySQL 8.0 |
| Database Connectivity | JDBC |
| JDBC Driver | MySQL Connector/J 8.3.0 |
| Programming Concepts | OOP, Collections, Generics, Exception Handling, Multithreading, Stream API |
| User Interface | Java Console |
| File Handling | Java I/O and CSV |
| Compilation | javac and Java |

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
| `console` | Menus, navigation and console interface |
| `service` | Authentication, marketplace and transaction logic |
| `dao` | Database operations and CRUD functionality using JDBC |
| `util` | Database connection, validation, file handling and notifications |
| `exception` | Custom exception handling |
| `generic` | Reusable generic components such as `Paginator<T>` |

---

## Project Directory Structure

```text
UniMart/
│
├── src/
│   └── com/unimart/
│       ├── Main.java
│       ├── model/
│       ├── console/
│       ├── dao/
│       ├── service/
│       ├── util/
│       ├── exception/
│       └── generic/
│
├── database/
│   ├── schema.sql
│   └── seed.sql
│
├── lib/
│   └── mysql-connector-j-8.3.0.jar
│
├── data/
│   └── sample_products.csv
│
├── docs/
│   ├── PROJECT_DOCUMENTATION.md
│   ├── SYLLABUS_MAPPING.md
│   └── TEST_CASES.md
│
├── reports/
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

Do not publish personal database credentials on GitHub.

### Step 3: Initialize the Database

For a fresh installation, execute:

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

The application also includes automatic community data seeding through `DatabaseSeeder.java`.

**Note:** The schema script is intended for fresh database initialization. Do not execute it on an existing database without checking its effects on existing data.

### Step 4: Compile the Application

On Windows, execute:

```bat
build.bat
```

### Step 5: Run UniMart

Execute:

```bat
run.bat
```

The UniMart application will start in the console.

---

## Project Documentation

Additional documentation is available in the `docs` directory:

- **PROJECT_DOCUMENTATION.md** – Project architecture, design and implementation details.
- **SYLLABUS_MAPPING.md** – Mapping of Java course concepts to project implementation.
- **TEST_CASES.md** – Documented application test scenarios and results.

---

## Academic Information

| Detail | Information |
|---|---|
| Project | UniMart – Chitkara University Student Marketplace |
| Course | Programming in Java |
| Assessment | Continuous Assessment 3 (CA-3) |
| Program | B.Tech – Computer Science and Engineering |
| Semester | 3rd Semester |
| University | Chitkara University |

---

## Contributors

Developed collaboratively as a group academic project.

- **Angad Singh Walia**
- **Bhoomi Bansal**
- **Prapti Chadha**

---

**UniMart – Connecting Students Through a Shared Campus Marketplace.**
