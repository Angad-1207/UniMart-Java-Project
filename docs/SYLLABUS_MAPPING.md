# OFFICIAL JAVA SYLLABUS MAPPING (LECTURES 1–54)
## UniMart – Chitkara University Student Marketplace

Every single topic from the official **Chitkara University Programming in Java** syllabus (Lectures 1–54) is directly implemented within the core marketplace features of UniMart. **No separate demonstration classes or artificial practice menus are used.**

---

### PART 1: OBJECT-ORIENTED PROGRAMMING & EXCEPTION HANDLING (LECTURES 1–15)

#### Lecture 1–2: Classes, Objects, and Methods
- **Concept:** Object-Oriented modeling, state, and behaviors.
- **Implemented in:** `com.unimart.model.Student`, `com.unimart.model.Product`.
- **How it works:** Encapsulates marketplace entities with private instance variables and public accessor/mutator methods.
- **Verification:** Inspect `Product.java` for domain state properties (`price`, `condition`, `status`).

#### Lecture 3–4: Constructors, `this`, and `static` Members
- **Concept:** Constructor overloading, `this` reference for field disambiguation, and `static` utility methods.
- **Implemented in:** `com.unimart.model.Student` (overloaded constructors), `com.unimart.util.InputValidator`, `com.unimart.util.DatabaseConnection`.
- **How it works:** `this.name = name;` binds constructor parameters; `InputValidator.isValidEmail()` and `DatabaseConnection.getConnection()` provide static singleton utilities.
- **Verification:** View constructors in `Student.java` and static methods in `InputValidator.java`.

#### Lecture 5–6: Encapsulation & Access Modifiers
- **Concept:** Data hiding using `private` fields and controlled access via `public` getters/setters.
- **Implemented in:** All classes in package `com.unimart.model`.
- **How it works:** Protects internal entity states such as password hashes and product prices from direct external mutation.
- **Verification:** Inspect private fields in `Student.java` and `Product.java`.

#### Lecture 7–8: Inheritance & Polymorphism
- **Concept:** Class extension (`extends`), method overriding, and dynamic method dispatch.
- **Implemented in:** `com.unimart.model.Request` $\rightarrow$ `PurchaseRequest`, `RentalRequest`, `DonationRequest`. Overloaded methods in `ProductService.java`.
- **How it works:** Subclasses inherit common transaction fields (`requestId`, `productId`, `status`) and override polymorphic methods `getRequestType()` and `getRequestSummary()`. Method overloading is demonstrated in `ProductService.search(String)` vs `ProductService.search(String, int)`.
- **Verification:** View overridden methods in `PurchaseRequest.java`, `RentalRequest.java`, and `DonationRequest.java`.

#### Lecture 9–10: Abstraction & Interfaces
- **Concept:** Abstract classes with abstract methods and interface contracts (`implements`).
- **Implemented in:** `abstract class com.unimart.model.Request`, `interface com.unimart.model.Searchable`, `interface com.unimart.model.Exportable`.
- **How it works:** `Request` defines abstract method `getRequestType()`; `Searchable` defines search/filter contracts implemented by `ProductService`; `Exportable` defines CSV export contracts implemented by `ReportService`.
- **Verification:** View `Searchable.java` and `Exportable.java`.

#### Lecture 11–12: Arrays & Multidimensional Arrays
- **Concept:** Fixed-size arrays, array iteration, and 2D arrays for tabular representation.
- **Implemented in:** `com.unimart.console.ConsoleUI.displayProductTable()`, `PasswordHasher.hashNewPassword()`.
- **How it works:** `hashNewPassword()` returns a fixed 2-element array `String[]{hash, salt}`. `displayProductTable()` uses formatted row arrays to print aligned CLI tables.
- **Verification:** View `ConsoleUI.displayProductTable()` and `PasswordHasher.java`.

#### Lecture 13: Strings, Immutability & StringBuilder
- **Concept:** String immutability vs mutable `StringBuilder` buffers.
- **Implemented in:** `com.unimart.service.ReportService.generateMarketplaceSummary()`, `com.unimart.console.ConsoleUI.printBanner()`.
- **How it works:** Implements high-performance text report assembly via `StringBuilder.append()` to avoid the overhead of immutable String concatenation in loops.
- **Verification:** Inspect `ReportService.java` where metrics summaries are assembled using `StringBuilder`.

#### Lecture 14: Wrapper Classes & Autoboxing
- **Concept:** Primitive-to-object conversions, autoboxing/unboxing, and parsing utility methods.
- **Implemented in:** `com.unimart.console.ConsoleUI`, `com.unimart.model.Product`.
- **How it works:** `Integer.parseInt()` and `Double.parseDouble()` convert CLI inputs into typed values; `Double rentalPricePerDay` utilizes nullable wrapper types.
- **Verification:** View input parsing in `ConsoleUI.readInt()` and `ConsoleUI.readDouble()`.

#### Lecture 15: Exception Handling (try/catch/finally, throw/throws, Custom Exceptions)
- **Concept:** Robust error recovery, custom checked/unchecked exceptions, and clean resource cleanup.
- **Implemented in:**
  - `com.unimart.exception.InvalidEmailException` (Checked: `extends Exception`)
  - `com.unimart.exception.DuplicateRegistrationException` (Checked: `extends Exception`)
  - `com.unimart.exception.ProductNotFoundException` (Unchecked: `extends RuntimeException`)
  - `com.unimart.exception.InvalidRequestException` (Unchecked: `extends RuntimeException`)
- **How it works:** Domain validation throws checked exceptions that must be handled by `MainMenu`, preventing application termination.
- **Verification:** Check exception package and try-catch blocks in `MainMenu.java` and `AuthService.java`.

---

### PART 2: COLLECTIONS FRAMEWORK (LECTURES 16–25)

#### Lecture 16–17: ArrayList & LinkedList
- **Concept:** Dynamic arrays for random access and doubly linked lists for fast FIFO queue operations.
- **Implemented in:**
  - `ArrayList`: In `ProductDAO.findAllAvailable()`, `StudentDAO.findAll()`.
  - `LinkedList`: In `NotificationProcessor.notificationQueue` (used as a thread-safe Queue).
- **Justification:** `ArrayList` provides $O(1)$ indexed reads for catalog browsing. `LinkedList` provides $O(1)$ enqueue and dequeue operations without array reallocations.
- **Verification:** Inspect `NotificationProcessor.java` line 26 and `ProductDAO.java`.

#### Lecture 18–19: HashSet, LinkedHashSet & TreeSet
- **Concept:** Unique sets, insertion-ordered sets, and naturally sorted tree sets.
- **Implemented in:**
  - `HashSet`: In `StudentDAO.getAllEmailsSet()` for $O(1)$ duplicate email validation.
  - `LinkedHashSet`: In `ProductDAO.getCategoriesLinkedHashSet()` to preserve the insertion order of category names.
  - `TreeSet`: In `ProductDAO.getAvailablePricesTreeSet()` to automatically sort unique available price points for filter bounds.
- **Justification:** `HashSet` guarantees uniqueness without ordering overhead; `LinkedHashSet` preserves display layout; `TreeSet` enables finding min/max price points in logarithmic time.
- **Verification:** Inspect `StudentDAO.java` and `ProductDAO.java`.

#### Lecture 20–21: HashMap, LinkedHashMap & TreeMap
- **Concept:** Key-value mappings, LRU caches with access-order, and red-black tree sorted maps.
- **Implemented in:**
  - `HashMap`: In `ProductDAO.getCategoryMap()` for $O(1)$ category ID-to-name lookups.
  - `LinkedHashMap`: In `ProductService.searchHistoryCache` with `accessOrder = true` and `removeEldestEntry()` to maintain an LRU search history.
  - `TreeMap`: In `ReportService.generateMarketplaceSummary()` to automatically bucket and sort listings by price tier.
- **Verification:** Inspect `ProductService.java` for the LRU search cache and `ReportService.java` for price-tier distribution.

#### Lecture 22: Queue, Deque & PriorityQueue
- **Concept:** FIFO queue processing and priority-heap sorting.
- **Implemented in:** `NotificationProcessor.java` (shared `Queue<Notification>` using `LinkedList` alongside `PriorityQueue<Notification>`).
- **How it works:** Higher priority notifications (`PURCHASE` > `RENTAL` > `DONATION` > `SYSTEM`) are processed first based on `Notification.compareTo()`.
- **Verification:** Inspect `NotificationProcessor.run()` and `Notification.java`.

#### Lecture 23: Iterator & ListIterator
- **Concept:** Safe cursor traversal and bidirectional collection navigation.
- **Implemented in:** `Paginator<T>` and `NotificationProcessor.flushRemaining()`.
- **How it works:** Enables forward and backward traversal through paginated search results in the console dashboard.
- **Verification:** Inspect `Paginator.java` and `DashboardMenu.browseCatalog()`.

#### Lecture 24: Comparable & Comparator
- **Concept:** Natural ordering via `Comparable` and custom sorting strategies via `Comparator`.
- **Implemented in:**
  - `Product implements Comparable<Product>` (natural ordering by newest date).
  - `Notification implements Comparable<Notification>` (ordered by priority weight).
  - Custom `Comparator` lambdas in `ProductService.sortByPrice()`.
- **Verification:** View `compareTo()` methods in `Product.java` and `Notification.java`.

#### Lecture 25: Collections Utility Methods
- **Concept:** Reusable collection algorithms (`sort`, `unmodifiableMap`, `frequency`).
- **Implemented in:** `ProductService.sortList()`, `ProductService.getRecentSearches()`.
- **How it works:** `Collections.sort()` sorts lists using bounded type parameters; `Collections.unmodifiableMap()` prevents tampering with the internal search cache.
- **Verification:** View `ProductService.sortList()` and `ProductService.getRecentSearches()`.

---

### PART 3: MULTITHREADING & CONCURRENCY (LECTURES 26–33)

#### Lecture 26–27: Thread, Runnable, start(), and run()
- **Concept:** Concurrent execution, thread creation by implementing `Runnable`.
- **Implemented in:** `com.unimart.util.NotificationProcessor implements Runnable`.
- **How it works:** The background notification engine runs concurrently on a separate worker thread (`new Thread(this, "UniMart-Notification-Worker")`).
- **Verification:** Inspect `NotificationProcessor.java` line 44 (`workerThread.start()`).

#### Lecture 28: sleep(), join(), and interrupt()
- **Concept:** Thread pausing, synchronization upon termination, and safe thread interruption.
- **Implemented in:** `NotificationProcessor.java` and `Main.java` JVM shutdown hook.
- **How it works:** The worker thread sleeps for 500ms between cycles; when the application closes, `Main` calls `processor.stop()` which triggers `workerThread.interrupt()` and `workerThread.join(3000)`.
- **Verification:** Inspect `NotificationProcessor.stop()` and `NotificationProcessor.run()`.

#### Lecture 29: Thread Lifecycle States (NEW, RUNNABLE, WAITING, TIMED_WAITING, TERMINATED)
- **Concept:** Inspecting thread state transitions.
- **Implemented in:** `NotificationProcessor.getWorkerState()`, logged on startup in `Main.java` and tested in `VerificationTest.java`.
- **Verification:** Run `VerificationTest.java` (Test 15) to see thread state output (`TIMED_WAITING`).

#### Lecture 30: Daemon Threads & Thread Priorities
- **Concept:** Background execution that does not block JVM exit, and priority weighting.
- **Implemented in:** `NotificationProcessor.start()`.
- **How it works:** Configures `workerThread.setDaemon(true)` and assigns `workerThread.setPriority(Thread.NORM_PRIORITY - 1)` so the background worker never lags user keystrokes in the console.
- **Verification:** Inspect `NotificationProcessor.java` lines 46–47.

#### Lecture 31–32: Race Conditions, Critical Sections, and synchronized Blocks
- **Concept:** Preventing race conditions on shared memory using intrinsic locks.
- **Implemented in:** `NotificationProcessor.enqueue()` and `NotificationProcessor.run()`.
- **How it works:** Producers (service threads) and consumers (worker thread) coordinate access to `notificationQueue` inside `synchronized(notificationQueue)` blocks.
- **Verification:** Inspect synchronized blocks in `NotificationProcessor.java`.

#### Lecture 33: Inter-thread Communication (wait(), notifyAll(), Guarded Blocks)
- **Concept:** Producer-Consumer coordination using guarded blocks to eliminate CPU-intensive spinlocks.
- **Implemented in:** `NotificationProcessor.java`.
- **How it works:** Worker enters a guarded block `while (queue.isEmpty() && running) { queue.wait(); }`. Service threads call `queue.notifyAll()` when a new notification is enqueued.
- **Verification:** Inspect `NotificationProcessor.java` lines 56–78.

---

### PART 4: JDBC & DATABASE PROGRAMMING (LECTURES 34–42)

#### Lecture 34–35: Relational Concepts, Schema Design & SQL
- **Concept:** Entity relationships, Primary/Foreign Keys, Unique constraints, and Indexes.
- **Implemented in:** `database/schema.sql`.
- **How it works:** 7 normalized relational tables with cascading foreign keys and indexes on lookup columns (`status`, `listing_type`, `category_id`).
- **Verification:** View table creation scripts in `database/schema.sql`.

#### Lecture 36–37: JDBC Architecture, Drivers, and Connection Management
- **Concept:** Type-4 JDBC drivers, Database URLs, and `DriverManager`.
- **Implemented in:** `com.unimart.util.DatabaseConnection`.
- **How it works:** Loads `com.mysql.cj.jdbc.Driver` and creates connections via `DriverManager.getConnection()`.
- **Verification:** Inspect `DatabaseConnection.java`.

#### Lecture 38–39: PreparedStatement & Secure Parameter Binding
- **Concept:** Preventing SQL injection attacks via precompiled statements and parameterized inputs.
- **Implemented in:** All DAO classes (`StudentDAO`, `ProductDAO`, `PurchaseRequestDAO`, etc.).
- **How it works:** Every user input is bound using `stmt.setString()`, `stmt.setInt()`, and `stmt.setDouble()`. Zero SQL string concatenations exist in the project.
- **Verification:** Inspect any method in `ProductDAO.java`.

#### Lecture 40: executeQuery(), executeUpdate(), and Full CRUD Operations
- **Concept:** Executing SELECT queries vs INSERT/UPDATE/DELETE statements.
- **Implemented in:** Across all DAO classes.
- **How it works:** `executeQuery()` processes searches and logins; `executeUpdate()` handles student registrations, product updates, and status changes.
- **Verification:** Check `StudentDAO.save()` and `StudentDAO.findByEmail()`.

#### Lecture 41: ResultSet, Cursor Navigation, Typed Getters, and Object Mapping
- **Concept:** Extracting relational table rows and mapping them to domain objects.
- **Implemented in:** DAO mapping methods: `mapResultSetToStudent()`, `mapResultSetToProduct()`, etc.
- **How it works:** Advances cursor using `rs.next()`, reads columns with `rs.getString()`, `rs.getDouble()`, and constructs concrete model instances.
- **Verification:** Inspect `ProductDAO.mapResultSetToProduct()`.

#### Lecture 42: Transaction Management & Resource Cleanup (try-with-resources)
- **Concept:** ACID transactions (`commit()`, `rollback()`, `setAutoCommit(false)`) and automatic resource management.
- **Implemented in:** `PurchaseRequestDAO.acceptPurchaseWithTransaction()`, `RentalRequestDAO.acceptRentalWithTransaction()`, `DonationRequestDAO.acceptDonationWithTransaction()`.
- **How it works:** Atomically updates the request to `ACCEPTED`, updates the product to `SOLD`, and rejects all competing pending requests. If any step fails, `conn.rollback()` restores the original state. All database resources use try-with-resources.
- **Verification:** Inspect `PurchaseRequestDAO.acceptPurchaseWithTransaction()`.

---

### PART 5: LAMBDA EXPRESSIONS & STREAM API (LECTURES 43–46)

#### Lecture 43: Lambda Syntax & Functional Interfaces
- **Concept:** Compact functional programming with `Predicate<T>`, `Function<T,R>`, and `Consumer<T>`.
- **Implemented in:** `ProductService.search()`, `ReportService.generateMarketplaceSummary()`.
- **How it works:** Passes lambda expressions to filter products: `p -> p.getListingType() == Product.ListingType.SELL`.
- **Verification:** Inspect `ProductService.java` line 147.

#### Lecture 44: Method References
- **Concept:** Terse lambda shorthand (`Class::method`).
- **Implemented in:** `ProductService.sortByPrice()`, `ProductService.sortByName()`, `ReportService.java`.
- **How it works:** `Comparator.comparingDouble(Product::getPrice)` and `.mapToDouble(Product::getPrice)`.
- **Verification:** Inspect `ProductService.sortByPrice()`.

#### Lecture 45–46: Stream Pipelines (filter, map, sorted, distinct, limit, skip, Collectors)
- **Concept:** Declarative data processing, lazy evaluation, intermediate and terminal operations.
- **Implemented in:** `ProductService.java` and `ReportService.java`.
- **How it works:**
  - Filtering: `.filter(matchesKeyword)`
  - Sorting: `.sorted(priceComparator)`
  - Aggregation: `.mapToDouble(Product::getPrice).average().orElse(0.0)`
  - Grouping: `.collect(Collectors.groupingBy(Product::getCategoryName, Collectors.counting()))`
- **Verification:** Inspect `ReportService.generateMarketplaceSummary()`.

---

### PART 6: GENERICS (LECTURES 47–48)

#### Lecture 47: Generic Classes, Methods & Type Safety
- **Concept:** Parametric polymorphism, type parameters `<T>`, and compile-time type safety.
- **Implemented in:** `com.unimart.util.Result<T>` and `com.unimart.generic.Paginator<T>`.
- **How it works:** `Result<T>` cleanly wraps operation payloads and error messages without raw types or unsafe casts. `Paginator<T>` provides reusable pagination for any list.
- **Verification:** Inspect `Result.java` and `Paginator.java`.

#### Lecture 48: Bounded Type Parameters & Wildcards
- **Concept:** Restricting type parameters (`<T extends Comparable<T>>`) and wildcard polymorphism (`List<? extends Request>`).
- **Implemented in:**
  - Bounded Generic Method: `ProductService.sortList(List<T> list)` where `<T extends Comparable<T>>`.
  - Wildcard Collections: `FileManager.exportRequestsToCSV(List<? extends Request> requests)` and `ConsoleUI.displayRequestsTable(List<? extends Request> requests)`.
- **How it works:** Allows processing polymorphic lists containing `PurchaseRequest`, `RentalRequest`, or `DonationRequest` through a single method signature.
- **Verification:** Inspect `FileManager.exportRequestsToCSV()` and `ConsoleUI.displayRequestsTable()`.

---

### PART 7: FILE HANDLING (LECTURES 49–54)

#### Lecture 49–50: Byte Streams (FileInputStream & FileOutputStream)
- **Concept:** Low-level raw binary stream I/O.
- **Implemented in:** `FileManager.exportMarketplaceReportBytes()` and `FileManager.readReportBytes()`.
- **How it works:** Converts string reports to raw UTF-8 byte arrays and writes them directly using `FileOutputStream.write()`.
- **Verification:** Inspect `FileManager.java` lines 86–118.

#### Lecture 51–52: Character Streams (FileReader, FileWriter, BufferedReader, BufferedWriter)
- **Concept:** Unicode character-based file reading and writing with buffer optimization.
- **Implemented in:** `FileManager.exportProductsToCSV()` and `FileManager.importProductsCSV()`.
- **How it works:** Uses `BufferedWriter` wrapping `FileWriter` to format and flush CSV data rows.
- **Verification:** Inspect `FileManager.exportProductsToCSV()`.

#### Lecture 53: Lexical Tokenization with StreamTokenizer
- **Concept:** Parsing character stream tokens (words, numbers, delimiters).
- **Implemented in:** `FileManager.parseWithStreamTokenizer()`.
- **How it works:** Tokenizes imported CSV text files into word and number tokens by reconfiguring commas as whitespace delimiters.
- **Verification:** Inspect `FileManager.parseWithStreamTokenizer()` and run Dashboard Menu Option 11.

#### Lecture 54: Collection Import/Export, Data Validation & try-with-resources
- **Concept:** Batch importing records into Java collections with input validation and exception-safe resource closing.
- **Implemented in:** `FileManager.importProductsCSV()`.
- **How it works:** Reads CSV rows, skips corrupt lines with logged errors, maps valid rows into `Product` models, and saves them to the database.
- **Verification:** Inspect `FileManager.importProductsCSV()` and sample data in `data/sample_products.csv`.
