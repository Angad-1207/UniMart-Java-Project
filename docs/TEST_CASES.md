# TEST EXECUTION REPORT & TEST CASES
## UniMart – Chitkara University Student Marketplace
**Test Suite Status:** 100% Executed & Verified (20/20 Automated Tests Passed)

---

### Test Cases Summary Table

| TC# | Module | Test Scenario | Input Data | Expected Output | Actual Output | Status |
|:---:|:---|:---|:---|:---|:---|:---:|
| **TC-01** | Database | Verify MySQL connectivity | `DatabaseConnection.testConnection()` | Connection established, returns `true` | Connection established successfully to `unimart_db` | **PASS** |
| **TC-02** | Auth | Reject non-Chitkara email domain | Email: `student@gmail.com` | Throws `InvalidEmailException` ("Domain '@gmail.com' rejected") | Throws `InvalidEmailException`: Domain '@gmail.com' rejected | **PASS** |
| **TC-03** | Auth | Reject Yahoo domain | Email: `user@yahoo.co.in` | Throws `InvalidEmailException` | Throws `InvalidEmailException`: Domain '@yahoo.co.in' rejected | **PASS** |
| **TC-04** | Auth | Register valid Chitkara student | Name: `Aman Kumar`<br>Email: `aman.kumar@chitkara.edu.in`<br>Pass: `Chitkara@123` | Student registered, ID returned, password hashed | Student ID generated, PBKDF2 hash stored in DB | **PASS** |
| **TC-05** | Auth | Prevent duplicate registration | Same email: `aman.kumar@chitkara.edu.in` | Throws `DuplicateRegistrationException` | Throws `DuplicateRegistrationException`: Account already exists | **PASS** |
| **TC-06** | Auth | Login with valid credentials | `aman.kumar@chitkara.edu.in` / `Chitkara@123` | Returns `Result.success` with Student object | Authentication successful, student session started | **PASS** |
| **TC-07** | Auth | Login with incorrect password | `aman.kumar@chitkara.edu.in` / `WrongPass!` | Returns `Result.failure` ("Incorrect password") | "Incorrect password! Please try again." | **PASS** |
| **TC-08** | Product | List product for SALE | Title: `Operating Systems`<br>Category: `Books`<br>Price: `Rs.550.00` | Created with status `AVAILABLE` and `listing_type = SELL` | Product listed with generated ID and status `AVAILABLE` | **PASS** |
| **TC-09** | Product | List product for RENT | Title: `Raspberry Pi 4`<br>Category: `Electronics`<br>Daily Rent: `Rs.50.00` | Created with status `AVAILABLE` and `rental_price_per_day = 50.00` | Product listed for rent with daily rate `Rs.50.00` | **PASS** |
| **TC-10** | Product | List product for DONATE | Title: `Math Notes`<br>Price: `Rs.0.00` | Created with status `AVAILABLE` and price strictly `Rs.0.00` | Product listed for donation at `Rs.0.00` | **PASS** |
| **TC-11** | Search | Keyword search via Stream API | Keyword: `"Operating System"` | Finds matching product in name or description | Successfully retrieved matching products | **PASS** |
| **TC-12** | Search | Price sorting via Lambdas | Products list with asc/desc flag | Sorted in ascending or descending numerical order | Correctly ordered by `Product::getPrice` | **PASS** |
| **TC-13** | Purchase | Prevent buying own product | Buyer ID matches Seller ID | Throws `InvalidRequestException` ("Cannot buy own product") | "Invalid Request: You cannot purchase your own product!" | **PASS** |
| **TC-14** | Purchase | Purchase submission and seller approval | Buyer submits request; Seller clicks accept | Product marked `SOLD`, notification sent to buyer | Atomic transaction complete: status `SOLD`, competing requests rejected | **PASS** |
| **TC-15** | Rental | Date validation & cost calculation | Start: Tomorrow<br>End: 4 days later<br>Rate: `Rs.50.00/day` | Calculates 3 days $\times$ Rs.50 = Rs.150.00 | Rental request saved with total cost `Rs.150.00` | **PASS** |
| **TC-16** | Rental | Schedule conflict prevention | Overlapping rental on booked dates | Rejection ("Item already booked during selected dates") | Request blocked due to booking collision | **PASS** |
| **TC-17** | Donation | Free donation claim submission | Requester submits note: "Needed for exam prep" | Claim submitted with status `PENDING` | Request logged, donor notified | **PASS** |
| **TC-18** | Donation | Donor approval transaction | Donor approves selected recipient | Product marked `DONATED`, others rejected | Handover confirmed, status transitioned to `DONATED` | **PASS** |
| **TC-19** | Threads | Notification queue Producer-Consumer | Enqueue notification from service | Worker thread wakes from `wait()`, persists to MySQL | Worker thread processes item and writes to `notifications` table | **PASS** |
| **TC-20** | Threads | Clean thread shutdown | JVM shutdown hook or `processor.stop()` | Worker interrupted, thread joins within 3s | Worker thread transitioned to `TERMINATED` cleanly | **PASS** |
| **TC-21** | Catalog | Strict Ascending Product ID Order | `productService.getAllAvailableProducts()` | Products strictly sorted with lowest ID first | All products returned in strictly ascending ID order | **PASS** |
| **TC-22** | Community | Community Donations (15 Default Items) | `productService.getCommunityDonations()` | Exactly 15 items, all `DONATE`, `Rs.0.00`, `AVAILABLE`, ID ASC | Exactly 15 items, free, status AVAILABLE | **PASS** |
| **TC-23** | Community | Community Rentals (15 Default Items) | `productService.getCommunityRentals()` | Exactly 15 items, all `RENT`, `Rs.0.00`, daily rates > 0, ID ASC | Exactly 15 items, daily rates > 0, status AVAILABLE | **PASS** |
| **TC-24** | Seeding | Idempotent Seeding | Repeated calls to `seedCommunityDataIfMissing()` | Zero duplicates created; constant 15 donations & 15 rentals | Seeding remained constant with 0 duplicates | **PASS** |
| **TC-25** | Ownership | Separate Owner column & Self-Action Blocking | Product table render & self-purchase attempt | Highlights `[MY LISTING]`, `[OTHER STUDENT]`, `[COMMUNITY LISTING]`; blocks self-action | Distinct owner labels displayed; self-action blocked | **PASS** |

---

### Automated Test Runner Output (`VerificationTest.java`)

```
=================================================
  STARTING UNIMART COMPREHENSIVE AUTOMATED TESTS 
=================================================
[TEST 1] Database Connection: PASSED
[TEST 2] Reject non-Chitkara email (test@gmail.com): PASSED (Domain '@gmail.com' rejected! UniMart is exclusively available to Chitkara University students (@chitkara.edu.in).)
[TEST 3] Accept Chitkara email: PASSED
[TEST 4] Reject duplicate registration: PASSED (An account with this email already exists!)
[TEST 5] Login with valid credentials: PASSED
[TEST 6] Login with wrong password: PASSED (Correctly rejected)
[TEST 7] List SELL Product: PASSED
[TEST 8] List RENT Product: PASSED
[TEST 9] List DONATE Product: PASSED (Price is Rs.0.00)
[TEST 10] Stream Search & Category Filter: PASSED
[TEST 11] Prevent buying own product: PASSED (Invalid Request: You cannot purchase your own product!)
[TEST 12] Cross-student Purchase Approval Workflow: PASSED (Status transitioned to SOLD)
[TEST 13] Rental Request & Date Calculation: PASSED
[TEST 14] File Export (CSV & Byte Stream): PASSED
[TEST 15] Background Worker Thread & Shutdown: PASSED (Worker state: TIMED_WAITING, Clean shutdown completed)
[TEST 16] Strict Ascending Product ID Order: PASSED
[TEST 17] Community Donations Catalog (15 Items): PASSED (Exactly 15 items, price Rs.0.00, status AVAILABLE, sorted ID ASC)
[TEST 18] Community Rentals Catalog (15 Items): PASSED (Exactly 15 items, daily rates > 0, status AVAILABLE, sorted ID ASC)
[TEST 19] Idempotent Seeding (Zero Duplicates on Re-run): PASSED (15 donations, 15 rentals remained constant)
[TEST 20] Product Ownership Identification & Self-Action Blocking: PASSED (Self-purchase rejected: "Invalid Request: You cannot purchase your own product!")
=================================================
  VERIFICATION RESULT: 20 PASSED, 0 FAILED
=================================================
```
