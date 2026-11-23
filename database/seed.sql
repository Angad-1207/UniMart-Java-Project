-- ==============================================================
-- UniMart – Chitkara University Student Marketplace
-- Complete Seed Data Script (Idempotent & Non-Destructive)
-- ==============================================================

USE unimart_db;

-- 1. Pre-seed predefined categories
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


-- 2. Pre-seed sample students and dedicated UniMart Community identity
-- Password for all sample students: Chitkara@123
INSERT INTO students (student_id, name, email, password) VALUES
(1, 'Aarav Sharma', 'aarav.sharma@chitkara.edu.in', 'Chitkara@123'),
(2, 'Diya Verma', 'diya.verma@chitkara.edu.in', 'Chitkara@123'),
(3, 'Rohan Gupta', 'rohan.gupta@chitkara.edu.in', 'Chitkara@123')
ON DUPLICATE KEY UPDATE
name = VALUES(name),
password = VALUES(password);

-- Ensure community student exists
INSERT INTO students (name, email, password)
SELECT 'UniMart Community', 'community@chitkara.edu.in', 'Chitkara@123'
WHERE NOT EXISTS (SELECT 1 FROM students WHERE email = 'community@chitkara.edu.in');

-- Resolve Community Student ID dynamically
SET @community_id = (SELECT student_id FROM students WHERE email = 'community@chitkara.edu.in' LIMIT 1);


-- 3. Pre-seed sample student products
INSERT INTO products
(product_id, seller_id, category_id, name, description,
price, rental_price_per_day, condition_type, listing_type, status)
VALUES
(1, 1, @cat_electronics, 'Casio FX-991EX Scientific Calculator',
'ClassWiz non-programmable calculator, excellent for Engineering Mathematics.',
750.00, NULL, 'LIKE_NEW', 'SELL', 'AVAILABLE'),

(2, 2, @cat_books, 'Core Java: Volume I by Cay Horstmann (12th Ed)',
'Hardcover textbook, no markings or highlights, mandatory for Java course.',
450.00, NULL, 'GOOD', 'SELL', 'AVAILABLE'),

(3, 3, @cat_electronics, 'Arduino Uno R3 Starter Kit with Sensors',
'Complete maker kit for IoT and Embedded Systems lab. Available for weekly rentals.',
0.00, 40.00, 'GOOD', 'RENT', 'AVAILABLE'),

(4, 3, @cat_stationery, 'Engineering Drafter and Drawing Sheet Holder',
'Rotring mini-drafter with compass and clip set. Donating to 1st year students.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE')
ON DUPLICATE KEY UPDATE
name = VALUES(name),
price = VALUES(price);


-- 4. Pre-seed exactly 15 Default Community Donation Products (IDs 101 to 115)
-- All items: listing_type = DONATE, price = 0.00, status = AVAILABLE, owner = UniMart Community
INSERT INTO products
(product_id, seller_id, category_id, name, description,
price, rental_price_per_day, condition_type, listing_type, status)
VALUES
(101, @community_id, @cat_books, 'Advanced Engineering Mathematics (Erwin Kreyszig - 10th Ed)',
'Comprehensive textbook for 1st & 2nd year Engineering Mathematics. Donated for Chitkara juniors.',
0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),

(102, @community_id, @cat_books, 'Data Structures and Algorithms in C++ (Horowitz & Sahni)',
'Essential reference book for CSE 3rd semester DSA course. All pages intact with solved examples.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(103, @community_id, @cat_books, 'Object-Oriented Programming with Java (E. Balagurusamy)',
'Standard programming textbook for university OOP curriculum. Free giveaway to help junior students.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(104, @community_id, @cat_stationery, 'Engineering Drawing & Graphics Kit with Mini-Drafter',
'Complete drafting kit including mini-drafter, sheet clips, and compass set for Engineering Graphics lab.',
0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),

(105, @community_id, @cat_electronics, 'Casio FX-82MS Scientific Calculator',
'Standard 2-line display scientific calculator in full working condition. Donated by senior student.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(106, @community_id, @cat_books, 'Digital Logic & Computer Design Lab Manual',
'Chitkara university lab manual with circuit diagrams, truth tables, and experiment notes.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(107, @community_id, @cat_books, 'Engineering Physics Practical Notebook (Solved)',
'Complete lab observation notebook with verified readings and graphs for Applied Physics lab.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(108, @community_id, @cat_stationery, 'Camel Artist Geometry & Drafting Compass Box',
'High-precision geometric instrument box containing divider, lead case, and extension arms.',
0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),

(109, @community_id, @cat_books, 'Complete BTech 1st Year Handwritten College Notes',
'Clean, legible, and organized notes covering Mathematics, Chemistry, and Basics of Electronics.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(110, @community_id, @cat_books, 'Database Management Systems Reference Guide (Korth)',
'Hardcover university edition covering relational algebra, SQL, and database transaction processing.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(111, @community_id, @cat_stationery, 'Camlin Engineering Drawing Sheet Holder (Expandable Tube)',
'Waterproof protective carrying tube for imperial and half-imperial engineering drawing sheets.',
0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),

(112, @community_id, @cat_books, 'Basic Electrical Engineering Study Material & Question Bank',
'Collection of solved mid-term and end-term questions with step-by-step circuit analysis.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(113, @community_id, @cat_electronics, 'Breadboard with 65-Piece Jumper Wire Bundle',
'Solderless 830-tie-point prototyping breadboard with male-to-male jumper wires for electronics labs.',
0.00, NULL, 'LIKE_NEW', 'DONATE', 'AVAILABLE'),

(114, @community_id, @cat_books, 'Oxford Advanced Learner\'s Dictionary (Campus Edition)',
'Standard English reference dictionary for professional communication and aptitude preparation.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE'),

(115, @community_id, @cat_books, 'Engineering Mechanics Practice Workbook (A.K. Tayal)',
'Problem-solving workbook with statics and dynamics questions for Chitkara mechanical modules.',
0.00, NULL, 'GOOD', 'DONATE', 'AVAILABLE')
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


-- 5. Pre-seed exactly 15 Default Community Rental Products (IDs 116 to 130)
-- All items: listing_type = RENT, price = 0.00, valid rental_price_per_day, status = AVAILABLE, owner = UniMart Community
INSERT INTO products
(product_id, seller_id, category_id, name, description,
price, rental_price_per_day, condition_type, listing_type, status)
VALUES
(116, @community_id, @cat_electronics, 'Casio FX-991CW Advanced ClassWiz Scientific Calculator',
'High-resolution 4-gradation display calculator with spreadsheet and matrix functions for exams.',
0.00, 20.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(117, @community_id, @cat_electronics, 'Texas Instruments TI-84 Plus Graphing Calculator',
'Preloaded graphing calculator with USB connectivity. Ideal for advanced calculus and statistics.',
0.00, 50.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(118, @community_id, @cat_electronics, 'Arduino Uno R3 Ultimate Project Starter Kit with 30 Sensors',
'Complete microcontroller maker kit for IoT, robotics, and embedded systems semester capstone projects.',
0.00, 40.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(119, @community_id, @cat_electronics, 'Raspberry Pi 4 Model B (4GB RAM) Development Kit',
'Includes 32GB MicroSD, power supply, micro-HDMI cable, and acrylic cooling case for Linux labs.',
0.00, 60.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(120, @community_id, @cat_stationery, 'Professional Engineering Mini-Drafter with Steel Clamp',
'Rotring-style precision drafting arm with 360-degree protractor head for technical drawing sessions.',
0.00, 15.00, 'GOOD', 'RENT', 'AVAILABLE'),

(121, @community_id, @cat_electronics, 'Digital Multimeter with Transistor and Capacitance Tester',
'True-RMS autoranging digital multimeter with test leads, thermocouple, and backlit LCD.',
0.00, 25.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(122, @community_id, @cat_electronics, 'Logitech R400 Wireless Presentation Remote & Laser Pointer',
'Ergonomic 2.4GHz slide clicker with red laser beam. Perfect for seminar and project presentations.',
0.00, 20.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(123, @community_id, @cat_sports, 'Yonex Muscle Power 29 Light Badminton Racket',
'Graphite badminton racket strung at 26 lbs. Available for university sports competitions and practice.',
0.00, 30.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(124, @community_id, @cat_sports, 'Cosco Tournament Basketball (Size 7)',
'Official size and weight composite leather indoor/outdoor basketball for campus court games.',
0.00, 15.00, 'GOOD', 'RENT', 'AVAILABLE'),

(125, @community_id, @cat_electronics, 'USB Logic Analyzer 8-Channel 24MHz',
'Portable logic analyzer for debugging I2C, SPI, UART, and digital waveforms in electronics labs.',
0.00, 35.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(126, @community_id, @cat_electronics, 'Boya BY-M1 Omnidirectional Lavalier Lapel Microphone',
'20-foot audio clip microphone for event recording, interview prep, and video presentations.',
0.00, 25.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(127, @community_id, @cat_other, 'Nikon Prostaff 10x42 Waterproof Binoculars',
'High-magnification multicoated binoculars for university field trips and sports day events.',
0.00, 45.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(128, @community_id, @cat_electronics, 'STM32 Nucleo-64 Development Board (ARM Cortex-M4)',
'Target board with on-board ST-LINK debugger for advanced microprocessors and assembly programming.',
0.00, 40.00, 'LIKE_NEW', 'RENT', 'AVAILABLE'),

(129, @community_id, @cat_accessories, 'Adjustable Laptop Cooling Pad with Dual LED Fans',
'Heavy-duty ergonomic laptop riser stand with USB-powered quiet fans for hackathons and gaming.',
0.00, 20.00, 'GOOD', 'RENT', 'AVAILABLE'),

(130, @community_id, @cat_sports, 'Nivia Storm Football (Size 5) with Air Pump',
'Rubber molded 32-panel football with inflation needle and hand pump for hostel matches.',
0.00, 15.00, 'GOOD', 'RENT', 'AVAILABLE')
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
