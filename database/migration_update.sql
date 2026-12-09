-- ==============================================================
-- UniMart – Chitkara University Student Marketplace
-- Safe Database Migration & Seed Script for Existing Database
-- ==============================================================
-- This script safely updates an existing unimart_db installation:
-- 1. Does NOT drop or recreate any tables.
-- 2. Does NOT delete genuine student accounts or passwords.
-- 3. Does NOT alter genuine requests (purchases, rentals, donations) or notifications.
-- 4. Ensures all needed categories exist without ID conflicts.
-- 5. Registers the dedicated "UniMart Community" identity.
-- 6. Seeds/updates the 50 regular student listings (IDs 1 to 50).
-- 7. Seeds exactly 15 default community donation products (IDs 101 to 115).
-- 8. Seeds exactly 15 default community rental products (IDs 116 to 130).
-- 9. Safely removes only unreferenced duplicate test listings with zero requests.
-- 10. Completely idempotent: safe to execute multiple times.
-- ==============================================================

USE unimart_db;

-- 1. Ensure categories exist without duplicate key conflicts
INSERT IGNORE INTO categories (name) VALUES
('Electronics'),
('Books'),
('Stationery'),
('Clothing'),
('Accessories'),
('Sports'),
('Other');

-- Dynamically map category IDs
SET @cat_electronics = (SELECT category_id FROM categories WHERE name = 'Electronics' LIMIT 1);
SET @cat_books = (SELECT category_id FROM categories WHERE name = 'Books' LIMIT 1);
SET @cat_stationery = (SELECT category_id FROM categories WHERE name = 'Stationery' LIMIT 1);
SET @cat_clothing = (SELECT category_id FROM categories WHERE name = 'Clothing' LIMIT 1);
SET @cat_accessories = (SELECT category_id FROM categories WHERE name = 'Accessories' LIMIT 1);
SET @cat_sports = (SELECT category_id FROM categories WHERE name = 'Sports' LIMIT 1);
SET @cat_other = COALESCE((SELECT category_id FROM categories WHERE name = 'Other' LIMIT 1), @cat_accessories);

-- 2. Ensure dedicated UniMart Community student identity exists
INSERT INTO students (name, email, password)
SELECT 'UniMart Community', 'community@chitkara.edu.in', 'Chitkara@123'
WHERE NOT EXISTS (SELECT 1 FROM students WHERE email = 'community@chitkara.edu.in');

-- Dynamically resolve the community student_id
SET @community_id = (SELECT student_id FROM students WHERE email = 'community@chitkara.edu.in' LIMIT 1);

-- 3. Pre-seed 50 Regular Student Listings (IDs 1 to 50)
INSERT INTO products
(product_id, seller_id, category_id, name, description,
price, rental_price_per_day, condition_type, listing_type, status)
VALUES
(1, 1, @cat_electronics, 'Casio FX-991EX ClassWiz Scientific Calculator', 'High-resolution ClassWiz scientific calculator, ideal for engineering math and exams.', 750.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(2, 2, @cat_electronics, 'Arduino Uno R3 Maker Starter Kit with Sensors', 'Complete microcontroller prototyping kit with breadboard, LEDs, and sensor bundle.', 899.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(3, 3, @cat_electronics, 'Logitech B100 USB Optical Wired Mouse', 'Reliable 800 DPI corded optical mouse, comfortable ambidextrous shape for coding labs.', 250.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(4, 4, @cat_electronics, 'SanDisk Ultra Dual 64GB USB 3.0 OTG Flash Drive', 'High-speed dual micro-USB and USB 3.0 flash drive for fast laptop and phone transfers.', 480.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(5, 1, @cat_books, 'Core Java Volume I Fundamentals by Cay Horstmann (12th Ed)', 'Comprehensive textbook covering Java language syntax, OOP, generics, and collections.', 450.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(6, 2, @cat_books, 'Operating System Concepts 10th Ed (Silberschatz Dinosaur Book)', 'Standard university reference for OS processes, threads, synchronization, and memory.', 550.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(7, 3, @cat_books, 'Data Structures & Algorithms in Java by Robert Lafore', 'Classic DSA guide with clear diagrams, code walkthroughs, and problem-solving exercises.', 380.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(8, 4, @cat_books, 'Higher Engineering Mathematics by B.S. Grewal (44th Ed)', 'Essential math textbook for engineering calculus, differential equations, and linear algebra.', 420.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(9, 1, @cat_other, 'Ergonomic Mesh High-Back Study Desk Chair', 'Breathable mesh back chair with lumbar support, ideal for long study and coding sessions.', 2200.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(10, 2, @cat_other, 'Foldable Engineered Wood Study Table', 'Compact and sturdy folding study table, perfect for hostel rooms with limited space.', 1150.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(11, 3, @cat_other, 'Multi-tier Metal Book & File Rack for Hostel', 'Lightweight corrosion-resistant shelving unit for organizing academic books and files.', 650.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(12, 4, @cat_other, 'Portable Adjustable Laptop Bed Table with Cup Holder', 'Ergonomic bed desk with tablet groove and non-slip folding legs for comfortable studying.', 499.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(13, 1, @cat_clothing, 'Chitkara Official White Chemistry/Physics Lab Coat (Size M)', 'Clean cotton lab coat with embroidered logo and pockets, mandatory for science labs.', 280.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(14, 2, @cat_clothing, 'Chitkara University Navy Blue Winter Hoodie (Size L)', 'Warm fleece campus hoodie with university crest, gently used and in great condition.', 650.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(15, 3, @cat_clothing, 'Raymond Navy Blue Formal Blazer for Placement Drives (Size 40)', 'Single-breasted slim-fit blazer, worn twice for campus placement interviews.', 1800.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(16, 4, @cat_clothing, 'Heavy Cotton Mechanical Workshop Boiler Suit Apron', 'Durable protective boiler apron for mechanical engineering workshop and foundry practice.', 320.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(17, 1, @cat_sports, 'Yonex Nanoray 10F Graphite Badminton Racket', 'Head-light graphite racket with factory stringing, great for indoor campus court matches.', 850.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(18, 2, @cat_sports, 'Cosco Tournament Leather Basketball (Size 7)', 'Full-size composite leather basketball with deep pebble channel design for grip.', 550.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(19, 3, @cat_sports, 'Nivia Storm Rubber Moulded Football (Size 5)', 'All-weather 32-panel rubber moulded football for daily campus ground matches.', 390.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(20, 4, @cat_accessories, 'Quechua 20L Water Resistant Campus Daypack', 'Compact campus backpack with padded back, bottle side pockets, and durable zippers.', 499.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(21, 1, @cat_electronics, 'boAt Rockerz 450 Bluetooth On-Ear Headphones', 'Wireless headphones with 40mm dynamic drivers and up to 15 hours playback battery.', 799.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(22, 2, @cat_accessories, '15.6 Inch Water Repellent Padded Laptop Sleeve Case', 'Shockproof protective sleeve case with front accessory zipper for charger and mouse.', 350.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(23, 3, @cat_accessories, 'Milton Stainless Steel Thermosteel Water Bottle (1000ml)', 'Double-wall vacuum insulated flask keeping water cold or hot for 24 hours.', 420.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(24, 4, @cat_electronics, 'Mi 10000mAh Pocket Power Bank 22.5W Fast Charging', 'Compact dual USB-A and Type-C power bank for charging smartphones during campus hours.', 850.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(25, 1, @cat_stationery, 'Omega Engineering Mini Drafter with Sheet Container', 'High-precision engineering mini drafter with steel rod and waterproof sheet container.', 450.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(26, 2, @cat_stationery, 'Staedtler Noris Math Precision Compass & Geometry Set', 'Metal compass set with universal adapter, extension arm, and lead sharpener box.', 299.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(27, 3, @cat_stationery, 'Classmate Pulse 6-Subject Spiral Notebooks (Pack of 3)', 'Unused 300-page single ruled spiral notebooks with perforated divider sheets.', 240.00, NULL, 'NEW', 'SELL', 'AVAILABLE'),
(28, 4, @cat_stationery, 'Faber-Castell Technical Fineliner Drawing Pens (Set of 8)', 'Waterproof pigmented black ink technical sketching pens with varied tip sizes.', 280.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(29, 1, @cat_electronics, 'Sony WH-CH520 Wireless Bluetooth Headphones', 'Lightweight on-ear wireless headphones with multipoint connection and clear microphone.', 1499.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(30, 2, @cat_electronics, 'HP Wireless Keyboard and Optical Mouse Combo', 'Full-size 2.4GHz wireless keyboard with numeric keypad and ambidextrous mouse.', 899.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(31, 3, @cat_books, 'Computer Networking: A Top-Down Approach (Kurose & Ross)', 'Authoritative textbook on network protocol layers, TCP/IP, sockets, and network security.', 480.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(32, 4, @cat_books, 'Introduction to Algorithms (CLRS 3rd Ed)', 'Gold-standard reference for sorting, dynamic programming, graph theory, and NP-completeness.', 650.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(33, 1, @cat_books, 'Software Engineering: A Practitioner\'s Approach (Pressman)', 'Comprehensive guide to agile methodologies, software requirements, architecture, and testing.', 420.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(34, 2, @cat_sports, 'Hero Sprint 26T Single Speed Campus Bicycle', 'Single-speed commuter bicycle with rigid steel frame and front basket for campus mobility.', 2800.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(35, 3, @cat_sports, 'Stag 4-Star Table Tennis Racket with Case', 'ITTF-approved rubber table tennis bat with ergonomic flared handle and protective pouch.', 450.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(36, 4, @cat_sports, 'Nivia Pro Carbon Volleyball (Size 4)', 'Soft-touch PU leather volleyball designed for hostel tournament games and practice.', 380.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(37, 1, @cat_sports, 'Cosco Skipping Rope and Resistance Bands Set', 'High-speed ball bearing jump rope paired with 3-level loop resistance workout bands.', 250.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(38, 2, @cat_clothing, 'Chitkara University Official Tracksuit (Size M)', 'Poly-cotton campus sports jacket and track pants set with breathable inner mesh.', 750.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(39, 3, @cat_clothing, 'Wildcraft Campus Rain Jacket with Hood (Size L)', 'Seam-sealed waterproof nylon windbreaker jacket with adjustable drawcord hood.', 550.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(40, 4, @cat_clothing, 'Peter England Formal White Shirt for Placement Drives (Size 39)', 'Crisp formal cotton dress shirt, freshly dry-cleaned and ideal for corporate interviews.', 499.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(41, 1, @cat_accessories, 'Skybags 32L Triple Compartment College Backpack', 'Durable polyester backpack with dedicated laptop sleeve, rain cover, and mesh bottle holder.', 850.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(42, 2, @cat_accessories, 'Portronics 4-Port USB 3.0 High-Speed Hub', 'Slim bus-powered USB 3.0 splitter hub with individual LED indicators for peripheral devices.', 320.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(43, 3, @cat_electronics, 'Wipro Smart LED Desk Reading Lamp with USB Charging', 'Dimmable touch-control desk lamp with 3 color temperatures and flexible silicone neck.', 599.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(44, 4, @cat_stationery, 'Cello Signature Carbon Ball Pen and Roller Set', 'Premium metallic presentation pen gift set in velvet-lined metal box.', 220.00, NULL, 'NEW', 'SELL', 'AVAILABLE'),
(45, 1, @cat_sports, 'Domyos 10kg Adjustable Dumbbells Set for Hostel Workout', 'Cast iron weight plates with threaded spinlock collars and non-slip rubber grip handles.', 1200.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(46, 2, @cat_other, 'Orpat Electric Immersion Water Heater Rod 1500W', 'Shockproof nickel-plated heating element with temperature safety clip for winter use.', 350.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(47, 3, @cat_other, 'Pigeon 1.5L Stainless Steel Electric Kettle for Hostel', 'Automatic shut-off cordless electric kettle with 360-degree swivel base for tea and noodles.', 550.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(48, 4, @cat_accessories, 'Cello Maxfresh 3-Container Insulated Stainless Steel Lunch Box', 'Airtight leak-proof stainless steel food containers inside a thermally insulated fabric bag.', 380.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),
(49, 1, @cat_stationery, 'Kangaro Heavy Duty Paper Punch and Stapler Combo', 'All-metal desk stapler and two-hole paper punch with built-in paper guide.', 180.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),
(50, 2, @cat_other, 'Philips Sonic 1000W Travel Garment Dry Iron', 'Lightweight non-stick Linished soleplate dry iron with uniform thermostatic temperature dial.', 450.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE')
ON DUPLICATE KEY UPDATE
name = VALUES(name),
description = VALUES(description),
price = VALUES(price),
condition_type = VALUES(condition_type),
listing_type = VALUES(listing_type),
status = VALUES(status);

-- 4. Seed 15 Community Donation Products (IDs 101 to 115)
INSERT INTO products
(product_id, seller_id, category_id, name, description,
price, rental_price_per_day, condition_type, listing_type, status)
VALUES
(101, @community_id, @cat_books, 'Advanced Engineering Mathematics (Erwin Kreyszig - 10th Ed)', 'Comprehensive textbook for 1st & 2nd year Engineering Mathematics. Donated for Chitkara juniors.', 0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),
(102, @community_id, @cat_books, 'Data Structures and Algorithms in C++ (Horowitz & Sahni)', 'Essential reference book for CSE 3rd semester DSA course. All pages intact with solved examples.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(103, @community_id, @cat_books, 'Object-Oriented Programming with Java (E. Balagurusamy)', 'Standard programming textbook for university OOP curriculum. Free giveaway to help junior students.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(104, @community_id, @cat_stationery, 'Engineering Drawing & Graphics Kit with Mini-Drafter', 'Complete drafting kit including mini-drafter, sheet clips, and compass set for Engineering Graphics lab.', 0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),
(105, @community_id, @cat_electronics, 'Casio FX-82MS Scientific Calculator', 'Standard 2-line display scientific calculator in full working condition. Donated by senior student.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(106, @community_id, @cat_books, 'Digital Logic & Computer Design Lab Manual', 'Chitkara university lab manual with circuit diagrams, truth tables, and experiment notes.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(107, @community_id, @cat_books, 'Engineering Physics Practical Notebook (Solved)', 'Complete lab observation notebook with verified readings and graphs for Applied Physics lab.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(108, @community_id, @cat_stationery, 'Camel Artist Geometry & Drafting Compass Box', 'High-precision geometric instrument box containing divider, lead case, and extension arms.', 0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),
(109, @community_id, @cat_books, 'Complete BTech 1st Year Handwritten College Notes', 'Clean, legible, and organized notes covering Mathematics, Chemistry, and Basics of Electronics.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(110, @community_id, @cat_books, 'Database Management Systems Reference Guide (Korth)', 'Hardcover university edition covering relational algebra, SQL, and database transaction processing.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(111, @community_id, @cat_stationery, 'Camlin Engineering Drawing Sheet Holder (Expandable Tube)', 'Waterproof protective carrying tube for imperial and half-imperial engineering drawing sheets.', 0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),
(112, @community_id, @cat_books, 'Basic Electrical Engineering Study Material & Question Bank', 'Collection of solved mid-term and end-term questions with step-by-step circuit analysis.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(113, @community_id, @cat_electronics, 'Breadboard with 65-Piece Jumper Wire Bundle', 'Solderless 830-tie-point prototyping breadboard with male-to-male jumper wires for electronics labs.', 0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),
(114, @community_id, @cat_books, 'Oxford Advanced Learner\'s Dictionary (Campus Edition)', 'Standard English reference dictionary for professional communication and aptitude preparation.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),
(115, @community_id, @cat_books, 'Engineering Mechanics Practice Workbook (A.K. Tayal)', 'Problem-solving workbook with statics and dynamics questions for Chitkara mechanical modules.', 0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE')
ON DUPLICATE KEY UPDATE
seller_id = VALUES(seller_id),
category_id = VALUES(category_id),
name = VALUES(name),
description = VALUES(description),
price = 0.00,
rental_price_per_day = NULL,
condition_type = VALUES(condition_type),
listing_type = 'DONATE',
status = 'AVAILABLE';

-- 5. Seed 15 Community Rental Products (IDs 116 to 130)
INSERT INTO products
(product_id, seller_id, category_id, name, description,
price, rental_price_per_day, condition_type, listing_type, status)
VALUES
(116, @community_id, @cat_electronics, 'Casio FX-991CW Advanced ClassWiz Scientific Calculator', 'High-resolution 4-gradation display calculator with spreadsheet and matrix functions for exams.', 0.00, 20.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(117, @community_id, @cat_electronics, 'Texas Instruments TI-84 Plus Graphing Calculator', 'Preloaded graphing calculator with USB connectivity. Ideal for advanced calculus and statistics.', 0.00, 50.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(118, @community_id, @cat_electronics, 'Arduino Uno R3 Ultimate Project Starter Kit with 30 Sensors', 'Complete microcontroller maker kit for IoT, robotics, and embedded systems semester capstone projects.', 0.00, 40.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(119, @community_id, @cat_electronics, 'Raspberry Pi 4 Model B (4GB RAM) Development Kit', 'Includes 32GB MicroSD, power supply, micro-HDMI cable, and acrylic cooling case for Linux labs.', 0.00, 60.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(120, @community_id, @cat_stationery, 'Professional Engineering Mini-Drafter with Steel Clamp', 'Rotring-style precision drafting arm with 360-degree protractor head for technical drawing sessions.', 0.00, 15.00, 'GOOD', 'RENT', 'AVAILABLE'),
(121, @community_id, @cat_electronics, 'Digital Multimeter with Transistor and Capacitance Tester', 'True-RMS autoranging digital multimeter with test leads, thermocouple, and backlit LCD.', 0.00, 25.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(122, @community_id, @cat_electronics, 'Logitech R400 Wireless Presentation Remote & Laser Pointer', 'Ergonomic 2.4GHz slide clicker with red laser beam. Perfect for seminar and project presentations.', 0.00, 20.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(123, @community_id, @cat_sports, 'Yonex Muscle Power 29 Light Badminton Racket', 'Graphite badminton racket strung at 26 lbs. Available for university sports competitions and practice.', 0.00, 30.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(124, @community_id, @cat_sports, 'Cosco Tournament Basketball (Size 7)', 'Official size and weight composite leather indoor/outdoor basketball for campus court games.', 0.00, 15.00, 'GOOD', 'RENT', 'AVAILABLE'),
(125, @community_id, @cat_electronics, 'USB Logic Analyzer 8-Channel 24MHz', 'Portable logic analyzer for debugging I2C, SPI, UART, and digital waveforms in electronics labs.', 0.00, 35.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(126, @community_id, @cat_electronics, 'Boya BY-M1 Omnidirectional Lavalier Lapel Microphone', '20-foot audio clip microphone for event recording, interview prep, and video presentations.', 0.00, 25.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(127, @community_id, @cat_other, 'Nikon Prostaff 10x42 Waterproof Binoculars', 'High-magnification multicoated binoculars for university field trips and sports day events.', 0.00, 45.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(128, @community_id, @cat_electronics, 'STM32 Nucleo-64 Development Board (ARM Cortex-M4)', 'Target board with on-board ST-LINK debugger for advanced microprocessors and assembly programming.', 0.00, 40.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),
(129, @community_id, @cat_accessories, 'Adjustable Laptop Cooling Pad with Dual LED Fans', 'Heavy-duty ergonomic laptop riser stand with USB-powered quiet fans for hackathons and gaming.', 0.00, 20.00, 'GOOD', 'RENT', 'AVAILABLE'),
(130, @community_id, @cat_sports, 'Nivia Storm Football (Size 5) with Air Pump', 'Rubber molded 32-panel football with inflation needle and hand pump for hostel matches.', 0.00, 15.00, 'GOOD', 'RENT', 'AVAILABLE')
ON DUPLICATE KEY UPDATE
seller_id = VALUES(seller_id),
category_id = VALUES(category_id),
name = VALUES(name),
description = VALUES(description),
price = 0.00,
rental_price_per_day = VALUES(rental_price_per_day),
condition_type = VALUES(condition_type),
listing_type = 'RENT',
status = 'AVAILABLE';

-- 6. Clean up unreferenced duplicate test items with 0 requests to keep database clean and consistent
DELETE FROM products
WHERE product_id IN (43, 133, 137, 138, 139, 140, 141, 143, 144, 145, 146, 147, 151, 154, 155, 156, 157, 158, 159)
AND product_id NOT IN (SELECT product_id FROM purchase_requests)
AND product_id NOT IN (SELECT product_id FROM rental_requests)
AND product_id NOT IN (SELECT product_id FROM donation_requests);
