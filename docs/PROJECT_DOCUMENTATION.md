# PROJECT DOCUMENTATION: UNIMART – CHITKARA UNIVERSITY STUDENT MARKETPLACE

**Course:** 3rd Semester BTech Computer Science & Engineering (Programming in Java)  
**Evaluation:** Continuous Assessment 3 (CA-3) Project  
**Institution:** Chitkara University, Punjab  

---

## 1. Project Title & Team Details
- **Project Title:** UniMart – Chitkara University Student Marketplace
- **Target Platform:** Java Console Application with MySQL Relational Database
- **Academic Semester:** 3rd Semester, BTech CSE

---

## 2. Introduction
Every academic semester at Chitkara University, thousands of students purchase textbooks, specialized calculators, lab equipment (such as Arduino starter kits, breadboards, drafters, sensors), and stationery. When the semester concludes, these items either accumulate unused in hostel rooms or are discarded, while incoming juniors struggle to acquire affordable materials.

**UniMart** is a verified, campus-exclusive student marketplace designed specifically for the Chitkara University community. It provides a secure, peer-to-peer ecosystem where students can **Buy**, **Sell**, **Rent**, and **Donate** academic and lifestyle products among their peers.

---

## 3. Problem Statement
1. **Financial Burden on Freshers & Juniors:** Purchasing brand-new engineering textbooks, graphics drafters, and IoT equipment creates unnecessary financial strain when identical supplies are idling across campus.
2. **Absence of a Verified University Platform:** Public commercial platforms (such as OLX or Facebook Marketplace) expose students to external scammers, spammers, and safety hazards, with no accountability.
3. **Short-Term Lab Equipment Needs:** Many engineering subjects require specialized equipment (e.g., scientific calculators for calculus or microcontrollers for IoT projects) for only a few weeks, making outright purchases wasteful.
4. **Disposal of Useful Academic Resources:** Graduating seniors and advancing students often want to donate their materials to deserving juniors, but lack an organized campus channel to identify recipients.

**The UniMart Solution:** A verified university-exclusive platform where every account is linked to an authentic `@chitkara.edu.in` identity, facilitating direct campus exchanges with zero intermediary fees.

---

## 4. Objectives & Measurable Goals
- **Chitkara Verification:** Authenticate all student accounts strictly via `@chitkara.edu.in` emails.
- **Multimodal Transaction Support:** Support direct sales (SELL), temporary rentals (RENT), and non-profit giveaways (DONATE) in a unified system.
- **Real-Time Notification Processing:** Implement asynchronous background multithreading to dispatch real-time alerts to buyers and sellers upon request status transitions.
- **Data Integrity & Relational Architecture:** Model an enterprise-grade relational schema in MySQL 8 with foreign key cascading and ACID transactions.
- **Syllabus Demonstration:** Seamlessly incorporate all Core Java concepts from Lectures 1–54 (OOP, Collections, Multithreading, JDBC, Lambda/Streams, Generics, File Handling) into authentic marketplace features.

---

## 5. Project Scope

### In-Scope
- Student registration, password hashing (PBKDF2), domain validation, and authentication.
- Full product lifecycle management (creation, categorization, modification, soft-deletion).
- Interactive, paginated catalog browsing with multi-criteria search and filter pipelines.
- Purchase workflows with atomic seller approval and automatic competing request rejection.
- Daily rental scheduling with overlap conflict checks and total cost computation.
- Philanthropic donation requests with Rs.0.00 pricing and statement-of-need messages.
- Multithreaded background notification queue worker thread (Producer-Consumer).
- Export of marketplace reports to CSV and binary files, along with sample product CSV import.

### Out-of-Scope (Academic Boundary)
- Third-party payment gateways (UPI, Stripe, NetBanking) — transactions are finalized directly on campus between peers upon physical handover.
- External SMTP email verification or SMS OTP services — domain regex validation is used.
- Web or mobile GUI frontends — the project is strictly a high-performance console application to emphasize backend Core Java logic.

---

## 6. Target Users
- **Undergraduate & Postgraduate Students of Chitkara University:** Individuals seeking affordable academic materials, tools for extracurricular projects, or an outlet to declutter and support their peers.
- **Course Evaluators & Faculty:** Assessors examining student proficiency in Core Java programming, SQL/JDBC, thread safety, and software architecture.

---

## 7. Functional Requirements

| Req ID | Module | Description |
|---|---|---|
| **FR-01** | Student Auth | Validate `@chitkara.edu.in` domain and reject external email domains. |
| **FR-02** | Security | Hash passwords using PBKDF2WithHmacSHA256 with 16-byte random salts. |
| **FR-03** | Product Catalog | Support categorized listings under Electronics, Books, Stationery, Clothing, etc. |
| **FR-04** | Selling | Enable listing products with condition types and seller-defined prices. |
| **FR-05** | Renting | Enable daily rental pricing with automated duration and total cost calculation. |
| **FR-06** | Donating | Enforce zero-rupee pricing and mandatory intent messages for donation claims. |
| **FR-07** | Search & Filter | Stream-based search by title/description, category filtering, and price sorting. |
| **FR-08** | Purchase Flow | Atomic transaction marking products as SOLD and notifying the buyer. |
| **FR-09** | Concurrency | Asynchronous worker processing notifications via synchronized guarded blocks. |
| **FR-10** | File I/O | Export and import data using character/byte streams and StreamTokenizer. |
| **FR-11** | Nested Navigation | Independent `while`-loop submenus for all dashboard features with "Back to Dashboard" options. |
| **FR-12** | Catalog Ordering | Strict ascending order of Product ID (lowest ID first) across all product views. |
| **FR-13** | Community Hub | 30 Predefined Community items (15 Donations + 15 Rentals) under dedicated UniMart Community identity. |
| **FR-14** | Ownership Guard | Separate Owner column identifying `[MY LISTING]`, `[OTHER STUDENT]`, `[COMMUNITY LISTING]`; self-action blocked. |

---

## 8. Non-Functional Requirements
- **Performance:** Stream pipelines process in-memory catalog filters in sub-millisecond time.
- **Robustness & Fault Tolerance:** Interactive console input loops re-prompt on invalid choices without crashing the program.
- **Thread Safety:** Shared notification buffers use synchronized critical sections and intrinsic locks to avoid race conditions.
- **Data Persistence:** Relational database storage in MySQL 8 ensures state remains intact across restarts.
- **Explainability:** Clean code structure free of over-engineered boilerplate, tailored for viva presentation.

---

## 9. Technology Stack

```
+-------------------------------------------------------------+
|                     PRESENTATION LAYER                      |
|      ConsoleUI  |  MainMenu  |  DashboardMenu  |  ANSI      |
+-------------------------------------------------------------+
                              |
+-------------------------------------------------------------+
|                      SERVICE LAYER                          |
|  AuthService | ProductService | PurchaseService | ...       |
|  Stream API  | Lambdas        | Generics Result<T> / Page   |
+-------------------------------------------------------------+
               |                              |
+-------------------------------+  +--------------------------+
|       CONCURRENCY ENGINE      |  |     FILE I/O ENGINE      |
|  NotificationProcessor        |  |  FileManager             |
|  Producer-Consumer Thread     |  |  Byte/Char Streams       |
+-------------------------------+  +--------------------------+
               |                              |
+-------------------------------------------------------------+
|                  DATA ACCESS LAYER (DAO)                    |
|   StudentDAO | ProductDAO | RequestDAOs | NotificationDAO   |
|   JDBC PreparedStatements | ACID Transactions (Commit/Roll) |
+-------------------------------------------------------------+
                              |
+-------------------------------------------------------------+
|                    PERSISTENCE LAYER                        |
|       MySQL Server 8.0  (Database: unimart_db)              |
+-------------------------------------------------------------+
```

---

## 10. Database Design & Schema

### Entity-Relationship Details
1. **`students`**: Stores credentials, names, and salts.
2. **`categories`**: Lookup table holding predefined categories.
3. **`products`**: Central catalog linked to `students` (seller) and `categories`.
4. **`purchase_requests`**: Tracks purchase attempts and approval states.
5. **`rental_requests`**: Stores rental periods, cost calculations, and booking dates.
6. **`donation_requests`**: Stores student claim messages for non-profit listings.
7. **`notifications`**: Asynchronous notification records queued for student viewing.

```sql
-- Core Table Constraints
ALTER TABLE products ADD CONSTRAINT fk_seller FOREIGN KEY (seller_id) REFERENCES students(student_id) ON DELETE CASCADE;
ALTER TABLE products ADD CONSTRAINT fk_cat FOREIGN KEY (category_id) REFERENCES categories(category_id);
ALTER TABLE purchase_requests ADD CONSTRAINT fk_pr_buyer FOREIGN KEY (buyer_id) REFERENCES students(student_id);
ALTER TABLE notifications ADD CONSTRAINT fk_notif_student FOREIGN KEY (student_id) REFERENCES students(student_id);
```

---

## 11. Class Descriptions & Responsibilities

| Class | Package | Responsibility |
|---|---|---|
| `Main` | `com.unimart` | Entrypoint, verifies DB, spawns worker thread, and starts UI. |
| `Student` | `com.unimart.model` | Domain model representing authenticated students. |
| `Product` | `com.unimart.model` | Product model implementing `Comparable<Product>` for natural ordering. |
| `Request` | `com.unimart.model` | Abstract base class establishing polymorphic contracts. |
| `PurchaseRequest` | `com.unimart.model` | Purchase transaction entity overriding `getRequestSummary()`. |
| `RentalRequest` | `com.unimart.model` | Rental booking entity with duration calculations. |
| `DonationRequest` | `com.unimart.model` | Donation handover entity with intent messaging. |
| `Notification` | `com.unimart.model` | Priority-weighted notification entity for `PriorityQueue`. |
| `Searchable` | `com.unimart.model` | Interface defining catalog search and filter methods. |
| `Exportable` | `com.unimart.model` | Interface defining CSV file export capabilities. |
| `StudentDAO` | `com.unimart.dao` | Student CRUD and `HashSet` email index retrieval. |
| `ProductDAO` | `com.unimart.dao` | Product CRUD, `LinkedHashSet` categories, and `TreeSet` prices. |
| `PurchaseRequestDAO`| `com.unimart.dao` | Atomic multi-query ACID transactions (`commit()` / `rollback()`). |
| `RentalRequestDAO` | `com.unimart.dao` | Rental booking queries and date collision detection. |
| `DonationRequestDAO`| `com.unimart.dao`| Free item claims and allocation transactions. |
| `NotificationDAO` | `com.unimart.dao` | Asynchronous notification persistence and unread count badges. |
| `AuthService` | `com.unimart.service` | Domain validation, PBKDF2 hashing, and session state. |
| `ProductService` | `com.unimart.service` | Stream pipelines, sorting, and `LinkedHashMap` LRU cache. |
| `PurchaseService` | `com.unimart.service` | Buy workflow validation and notification production. |
| `RentalService` | `com.unimart.service` | Rental scheduling, price multiplication, and booking approvals. |
| `DonationService` | `com.unimart.service` | Giveaway listings and community claim management. |
| `ReportService` | `com.unimart.service` | Aggregations via Stream reductions, `TreeMap`, and file generation. |
| `NotificationProcessor`| `com.unimart.util` | Multithreaded daemon worker implementing Producer-Consumer. |
| `PasswordHasher` | `com.unimart.util` | PBKDF2-HMAC-SHA256 password hashing and salt generation. |
| `InputValidator` | `com.unimart.util` | Static regex validators and Chitkara domain enforcement. |
| `FileManager` | `com.unimart.util` | Byte/Char streams, `StreamTokenizer`, and CSV parsers. |
| `Result<T>` | `com.unimart.util` | Generic wrapper type for operation outcomes. |
| `Paginator<T>` | `com.unimart.generic`| Generic pagination helper for lists. |
| `ConsoleUI` | `com.unimart.console` | 2D table formatting, ASCII banners, and safe input readers. |
| `MainMenu` | `com.unimart.console` | Public navigation menu (registration, login, catalog preview). |
| `DashboardMenu` | `com.unimart.console` | Authenticated student portal for all marketplace actions. |

---

## 12. Limitations & Future Scope

### Current Limitations
- Physical handover and payment happen in person between students.
- Console-only interface without image preview capabilities.
- Relies on student domain validation rather than interactive OTP verification.

### Future Scope
- Integration with Chitkara University ERP / CollPoll API for automatic hostel and batch detection.
- Graphical user interface using JavaFX or mobile application frontend.
- Direct peer-to-peer messaging and integrated chat system.
- AI-based price recommendations for second-hand textbooks.
