-- Smart Lost and Found System for Campus
-- Sample Seed Data (MySQL 8)
-- Default passwords:
--   Admin  (admin@campus.edu)        -> Admin@123
--   Students (*@campus.edu)          -> Student@123

USE campus_lost_found;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE audit_log;
TRUNCATE TABLE match_cache;
TRUNCATE TABLE claim_answers;
TRUNCATE TABLE claims;
TRUNCATE TABLE verification_questions;
TRUNCATE TABLE items;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 1. USERS (1 Admin + 5 Students)
-- ============================================================================
INSERT INTO users (id, name, email, roll_no, phone, password_hash, role) VALUES
(1, 'Dr. Rajesh Sharma', 'admin@campus.edu', 'ADMIN001', '9800000001', '$2a$10$Fmi4elIcjebrYJuSlw9nweTxWAobsQLyo1OoVchO.hpoCj.08.q.K', 'ADMIN'),
(2, 'Aarav Mehta', 'aarav.mehta@campus.edu', 'CS2023001', '9876543210', '$2a$10$PsWAeAwDss79lLwp4pkQGuEORjmw.4psY7TzR5ibW6SXkHOUoxYhG', 'STUDENT'),
(3, 'Priya Nair', 'priya.nair@campus.edu', 'EC2023014', '9876543211', '$2a$10$PsWAeAwDss79lLwp4pkQGuEORjmw.4psY7TzR5ibW6SXkHOUoxYhG', 'STUDENT'),
(4, 'Rohan Verma', 'rohan.verma@campus.edu', 'ME2023027', '9876543212', '$2a$10$PsWAeAwDss79lLwp4pkQGuEORjmw.4psY7TzR5ibW6SXkHOUoxYhG', 'STUDENT'),
(5, 'Sneha Kulkarni', 'sneha.k@campus.edu', 'CS2023042', '9876543213', '$2a$10$PsWAeAwDss79lLwp4pkQGuEORjmw.4psY7TzR5ibW6SXkHOUoxYhG', 'STUDENT'),
(6, 'Kabir Singh', 'kabir.singh@campus.edu', 'IT2023055', '9876543214', '$2a$10$PsWAeAwDss79lLwp4pkQGuEORjmw.4psY7TzR5ibW6SXkHOUoxYhG', 'STUDENT');

-- updation of name of an 'admin'
SELECT id, name, email, role FROM users WHERE role = 'ADMIN';
UPDATE users
SET name = 'Aman Kumar'
WHERE role = 'ADMIN' AND id = 1;
UPDATE users
SET email = 'amanraj06072004@gmail.com'
WHERE role = 'ADMIN' AND id = 1;
-- ============================================================================
-- 2. ITEMS (7 LOST + 11 FOUND = 18 items)
--    - Items 1..5 (LOST) & 8..12 (FOUND) form 5 high-score match pairs
--    - Item 11 (FOUND) is UNDER_REVIEW with 2 competing claimants
--    - Items 6..7 (LOST) & 13..14 (FOUND) form 2 near-miss low-score pairs
--    - Items 15..16 (FOUND) are RETURNED (history)
--    - Items 17..18 (FOUND) are UNCLAIMED > 30 days (history)
-- ============================================================================

-- 7 LOST items
INSERT INTO items (id, user_id, type, title, category, description, location, item_date, kept_at, image_path, status, created_at) VALUES
(1, 2, 'LOST', 'Black boAt Airdopes 141 Earphones', 'Electronics',
 'Black boAt Airdopes 141 wireless earbuds in matte black charging case with a small silver scratch near the USB-C port.',
 'Library', '2026-12-01', NULL, NULL, 'OPEN', '2026-12-01 14:30:00'),

(2, 3, 'LOST', 'Blue Casio fx-991EX Scientific Calculator', 'Electronics',
 'Blue Casio fx-991EX ClassWiz scientific calculator with protective slide cover and initials PN written inside the lid.',
 'Block A', '2026-12-02', NULL, NULL, 'OPEN', '2026-12-02 11:15:00'),

(3, 5, 'LOST', 'HP 65W Black Laptop Charger', 'Electronics',
 'Original black HP 65W laptop power adapter charger with blue-tip pin and velcro cable strap.',
 'Canteen', '2026-12-02', NULL, NULL, 'OPEN', '2026-12-02 16:00:00'),

(4, 2, 'LOST', 'Campus Student ID Card - Aarav Mehta', 'ID Card',
 'BTech Computer Science student ID card for Aarav Mehta roll number CS2023001 attached to a navy blue campus lanyard.',
 'Main Gate', '2026-12-01', NULL, NULL, 'MATCHED', '2026-12-01 09:45:00'),

(5, 6, 'LOST', 'Hero Cycle Key with Red Keychain', 'Keys',
 'Single silver Hero bicycle lock key attached to a bright red rubber keychain with a small bell charm.',
 'Parking', '2026-12-03', NULL, NULL, 'OPEN', '2026-12-03 10:20:00'),

-- Near-miss LOST reports
(6, 4, 'LOST', 'Brown Leather Fossil Wallet', 'Wallet',
 'Dark brown Fossil genuine leather bifold wallet containing metro smart card and student library pass.',
 'Hostel', '2026-12-04', NULL, NULL, 'OPEN', '2026-12-04 08:30:00'),

(7, 5, 'LOST', 'Introduction to Algorithms Textbook Cormen', 'Books',
 'Hardcover Introduction to Algorithms 3rd edition textbook by Cormen with yellow sticky notes on chapter 15.',
 'Block A', '2026-12-04', NULL, NULL, 'OPEN', '2026-12-04 12:00:00');

-- 11 FOUND items (5 matching pairs + 2 near-miss + 2 RETURNED + 2 UNCLAIMED)
INSERT INTO items (id, user_id, type, title, category, description, location, item_date, kept_at, image_path, status, handed_over_to, returned_at, created_at) VALUES
(8, 3, 'FOUND', 'Black boAt Wireless Earbuds Case', 'Electronics',
 'Found black boAt Airdopes wireless earphones inside charging case near the 2nd floor reading table. Has a minor scratch near charging port.',
 'Library', '2026-12-01', 'Library Counter', NULL, 'AVAILABLE', NULL, NULL, '2026-12-01 16:10:00'),

(9, 4, 'FOUND', 'Blue Casio Scientific Calculator', 'Electronics',
 'Blue Casio fx-991EX ClassWiz calculator found in room B-204 after afternoon lecture with slide cover.',
 'Block B', '2026-12-03', 'Block B Staff Room', NULL, 'AVAILABLE', NULL, NULL, '2026-12-03 15:00:00'),

(10, 6, 'FOUND', 'HP Black Laptop Power Adapter', 'Electronics',
 'Black HP 65W laptop charger with blue connector tip and velcro strap left near the coffee counter.',
 'Canteen', '2026-12-02', 'Security Desk', NULL, 'AVAILABLE', NULL, NULL, '2026-12-02 18:20:00'),

-- Disputed item with 2 competing claimants
(11, 5, 'FOUND', 'Student ID Card with Blue Lanyard', 'ID Card',
 'Found a BTech student ID card on a navy blue lanyard near the main entrance turnstile.',
 'Main Gate', '2026-12-01', 'Main Gate Security', NULL, 'UNDER_REVIEW', NULL, NULL, '2026-12-01 11:00:00'),

(12, 3, 'FOUND', 'Silver Hero Bicycle Key with Red Tag', 'Keys',
 'Silver Hero cycle key on a red rubber keychain picked up near the west bicycle stand.',
 'Parking', '2026-12-03', 'Parking Guard Cabin', NULL, 'AVAILABLE', NULL, NULL, '2026-12-03 13:45:00'),

-- Near-miss FOUND items (same category as items 6 and 7, but different color/location/date)
(13, 2, 'FOUND', 'Black Canvas Zip Coin Wallet', 'Wallet',
 'Small black canvas zipper pouch wallet with silver keyring found outside main entrance.',
 'Main Gate', '2026-11-10', 'Main Gate Security', NULL, 'AVAILABLE', NULL, NULL, '2026-11-10 10:00:00'),

(14, 6, 'FOUND', 'Green Spiral Engineering Drawing Notebook', 'Books',
 'Green spiral bound A4 grid notebook with isometric sketches found in hostel common room.',
 'Hostel', '2026-11-12', 'Hostel Warden Office', NULL, 'AVAILABLE', NULL, NULL, '2026-11-12 19:00:00'),

-- 2 RETURNED items (for History)
(15, 2, 'FOUND', 'Silver Titan Analog Wristwatch', 'Accessories',
 'Silver stainless steel Titan analog watch with white dial found near auditorium backstage.',
 'Auditorium', '2026-11-18', 'Security Desk', NULL, 'RETURNED', 'Sneha Kulkarni (CS2023042)', '2026-11-20 14:30:00', '2026-11-18 17:15:00'),

(16, 4, 'FOUND', 'Black Wildcraft Laptop Backpack', 'Bags',
 'Black Wildcraft 30L laptop backpack with orange zipper pulls found on library ground floor.',
 'Library', '2026-11-20', 'Library Counter', NULL, 'RETURNED', 'Kabir Singh (IT2023055)', '2026-11-22 11:10:00', '2026-11-20 18:00:00'),

-- 2 UNCLAIMED items (> 30 days old, for History)
(17, 3, 'FOUND', 'Silver Milton Thermosteel Water Bottle', 'Other',
 '1-liter silver stainless steel Milton Thermosteel flask left near the cricket pavilion.',
 'Sports Ground', '2026-10-15', 'Security Desk', NULL, 'UNCLAIMED', NULL, NULL, '2026-10-15 18:30:00'),

(18, 5, 'FOUND', 'Navy Blue Folding Umbrella', 'Accessories',
 'Compact navy blue automatic folding umbrella with wooden handle left outside lecture hall C-102.',
 'Block C', '2026-10-20', 'Admin Block Lost Property Room', NULL, 'UNCLAIMED', NULL, NULL, '2026-10-20 16:40:00');

-- ============================================================================
-- 3. VERIFICATION QUESTIONS (2-3 hidden questions per FOUND item)
--    All answers stored normalized: lowercase, trimmed, no punctuation
-- ============================================================================
INSERT INTO verification_questions (id, item_id, question_order, question_text, normalized_answer) VALUES
-- Item 8: Black boAt Earbuds
(1, 8, 1, 'What color is the tiny sticker inside the charging lid?', 'neon green'),
(2, 8, 2, 'Which earbud has a faint scratch on the outer logo?', 'right'),

-- Item 9: Blue Casio Calculator
(3, 9, 1, 'What initials are written inside the sliding protective cover?', 'pn'),
(4, 9, 2, 'What color ink was used to write the initials?', 'black'),

-- Item 10: HP Laptop Charger
(5, 10, 1, 'What color is the velcro strap wrapped around the cable?', 'grey'),
(6, 10, 2, 'Is there a small name tag attached near the three-pin plug?', 'yes sneha'),

-- Item 11: Student ID Card (Disputed Item)
(7, 11, 1, 'What is the full name printed on the ID card?', 'aarav mehta'),
(8, 11, 2, 'What is the roll number printed on the ID card?', 'cs2023001'),
(9, 11, 3, 'What department is listed on the card?', 'computer science'),

-- Item 12: Hero Cycle Key
(10, 12, 1, 'What miniature charm is attached to the red keychain?', 'bell'),
(11, 12, 2, 'What number is stamped on the silver key blade?', '42'),

-- Item 13: Black Canvas Wallet (near-miss)
(12, 13, 1, 'How many coins or tokens are inside the zip pocket?', 'three'),
(13, 13, 2, 'What brand logo is stitched on the front corner?', 'puma'),

-- Item 14: Green Spiral Notebook (near-miss)
(14, 14, 1, 'What subject title is written on the first page?', 'engineering graphics'),
(15, 14, 2, 'What color highlighter was tucked into the spiral binding?', 'orange'),

-- Item 15: Titan Watch (RETURNED)
(16, 15, 1, 'What is engraved on the back of the watch dial?', 'happy 20th'),
(17, 15, 2, 'What material is the watch strap made of?', 'stainless steel'),

-- Item 16: Wildcraft Backpack (RETURNED)
(18, 16, 1, 'What book was inside the main compartment?', 'operating systems'),
(19, 16, 2, 'What color keychain is clipped to the front zipper?', 'yellow'),

-- Item 17: Milton Bottle (UNCLAIMED)
(20, 17, 1, 'What sticker is on the bottom of the bottle?', 'decathlon'),
(21, 17, 2, 'What color is the silicone grip band?', 'blue'),

-- Item 18: Navy Blue Umbrella (UNCLAIMED)
(22, 18, 1, 'What pattern is printed on the inner lining?', 'stripes'),
(23, 18, 2, 'What material is the handle made of?', 'wood');

-- ============================================================================
-- 4. CLAIMS (Competing claims on Item 11: 1 correct + 1 wrong -> DISPUTED)
-- ============================================================================
INSERT INTO claims (id, found_item_id, lost_item_id, claimant_id, attempt_number, status, verification_score, correct_count, total_questions, admin_remark, created_at) VALUES
(1, 11, 4, 2, 1, 'APPROVED_PENDING_HANDOVER', 100.00, 3, 3, NULL, '2026-12-01 12:15:00'),
(2, 11, NULL, 4, 1, 'DISPUTED', 0.00, 0, 3, NULL, '2026-12-01 13:05:00');

INSERT INTO claim_answers (claim_id, question_id, submitted_answer, normalized_submitted_answer, match_type, is_correct, edit_distance) VALUES
-- Claim 1 (Aarav Mehta - all correct)
(1, 7, 'Aarav Mehta', 'aarav mehta', 'EXACT', TRUE, 0),
(1, 8, 'CS2023001', 'cs2023001', 'EXACT', TRUE, 0),
(1, 9, 'Computer Science', 'computer science', 'EXACT', TRUE, 0),
-- Claim 2 (Rohan Verma - all wrong)
(2, 7, 'Rohan Verma', 'rohan verma', 'MISMATCH', FALSE, 9),
(2, 8, 'ME2023027', 'me2023027', 'MISMATCH', FALSE, 6),
(2, 9, 'Mechanical', 'mechanical', 'MISMATCH', FALSE, 12);

-- ============================================================================
-- 5. AUDIT LOG (Sample history events)
-- ============================================================================
INSERT INTO audit_log (item_id, claim_id, actor_id, action, details, created_at) VALUES
(11, 1, 2, 'CLAIM_AUTO_APPROVED', 'Claim #1 by Aarav Mehta matched 3/3 verification answers.', '2026-12-01 12:15:00'),
(11, 2, 4, 'CLAIM_DISPUTED', 'Claim #2 by Rohan Verma failed verification (0/3); item moved to UNDER_REVIEW.', '2026-12-01 13:05:00'),
(15, NULL, 1, 'ITEM_MARKED_RETURNED', 'Silver Titan Analog Wristwatch handed over to Sneha Kulkarni (CS2023042).', '2026-11-20 14:30:00'),
(16, NULL, 1, 'ITEM_MARKED_RETURNED', 'Black Wildcraft Laptop Backpack handed over to Kabir Singh (IT2023055).', '2026-11-22 11:10:00'),
(17, NULL, 1, 'ITEM_MARKED_UNCLAIMED', 'Silver Milton Thermosteel Water Bottle archived as UNCLAIMED after 30 days.', '2026-11-16 09:00:00'),
(18, NULL, 1, 'ITEM_MARKED_UNCLAIMED', 'Navy Blue Folding Umbrella archived as UNCLAIMED after 30 days.', '2026-11-21 09:00:00');
