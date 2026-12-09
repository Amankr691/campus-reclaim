-- Smart Lost and Found System for Campus
-- Database Schema (MySQL 8)

CREATE DATABASE IF NOT EXISTS campus_lost_found
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE campus_lost_found;

-- 1. Users (Students & Admin)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    roll_no VARCHAR(30) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_roll_no UNIQUE (roll_no),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- 2. Items (LOST and FOUND reports)
CREATE TABLE IF NOT EXISTS items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    type ENUM('LOST', 'FOUND') NOT NULL,
    title VARCHAR(150) NOT NULL,
    category ENUM(
        'Electronics', 'Books', 'ID Card', 'Keys',
        'Wallet', 'Clothing', 'Bags', 'Accessories', 'Other'
    ) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(100) NOT NULL,
    item_date DATE NOT NULL,
    kept_at VARCHAR(150) NULL,
    image_path VARCHAR(255) NULL,
    status VARCHAR(30) NOT NULL,
    handed_over_to VARCHAR(150) NULL,
    returned_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_items_type_status (type, status),
    INDEX idx_items_category (category),
    INDEX idx_items_location (location),
    INDEX idx_items_date (item_date),
    INDEX idx_items_user (user_id),
    INDEX idx_items_created (created_at)
) ENGINE=InnoDB;

-- 3. Verification Questions (2-3 hidden questions per FOUND item)
-- Answers are stored normalized (trimmed, lowercased, extra spaces & punctuation removed)
CREATE TABLE IF NOT EXISTS verification_questions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    question_order TINYINT NOT NULL,
    question_text VARCHAR(255) NOT NULL,
    normalized_answer VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vq_item FOREIGN KEY (item_id)
        REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT uq_vq_item_order UNIQUE (item_id, question_order),
    INDEX idx_vq_item (item_id)
) ENGINE=InnoDB;

-- 4. Claims (max 2 attempts per user per found item)
CREATE TABLE IF NOT EXISTS claims (
    id INT AUTO_INCREMENT PRIMARY KEY,
    found_item_id INT NOT NULL,
    lost_item_id INT NULL,
    claimant_id INT NOT NULL,
    attempt_number TINYINT NOT NULL DEFAULT 1,
    status ENUM(
        'APPROVED_PENDING_HANDOVER',
        'DISPUTED',
        'APPROVED',
        'REJECTED',
        'COMPLETED'
    ) NOT NULL,
    verification_score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    correct_count TINYINT NOT NULL DEFAULT 0,
    total_questions TINYINT NOT NULL DEFAULT 0,
    admin_remark TEXT NULL,
    reviewed_by INT NULL,
    reviewed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_claims_found_item FOREIGN KEY (found_item_id)
        REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT fk_claims_lost_item FOREIGN KEY (lost_item_id)
        REFERENCES items(id) ON DELETE SET NULL,
    CONSTRAINT fk_claims_claimant FOREIGN KEY (claimant_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_claims_reviewer FOREIGN KEY (reviewed_by)
        REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT uq_claim_attempt UNIQUE (found_item_id, claimant_id, attempt_number),
    INDEX idx_claims_found_item (found_item_id),
    INDEX idx_claims_claimant (claimant_id),
    INDEX idx_claims_status (status)
) ENGINE=InnoDB;

-- 5. Claim Answers (Claimant submitted answers per verification question)
CREATE TABLE IF NOT EXISTS claim_answers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    claim_id INT NOT NULL,
    question_id INT NOT NULL,
    submitted_answer VARCHAR(255) NOT NULL,
    normalized_submitted_answer VARCHAR(255) NOT NULL,
    match_type ENUM('EXACT', 'FUZZY', 'MISMATCH') NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    edit_distance INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_ca_claim FOREIGN KEY (claim_id)
        REFERENCES claims(id) ON DELETE CASCADE,
    CONSTRAINT fk_ca_question FOREIGN KEY (question_id)
        REFERENCES verification_questions(id) ON DELETE CASCADE,
    CONSTRAINT uq_ca_claim_question UNIQUE (claim_id, question_id),
    INDEX idx_ca_claim (claim_id)
) ENGINE=InnoDB;

-- 6. Match Cache (Stores computed match scores >= 40 between LOST and FOUND items)
CREATE TABLE IF NOT EXISTS match_cache (
    id INT AUTO_INCREMENT PRIMARY KEY,
    lost_item_id INT NOT NULL,
    found_item_id INT NOT NULL,
    total_score INT NOT NULL,
    category_score INT NOT NULL,
    location_score INT NOT NULL,
    text_score INT NOT NULL,
    date_score INT NOT NULL,
    explanation VARCHAR(500) NOT NULL,
    computed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_mc_lost FOREIGN KEY (lost_item_id)
        REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT fk_mc_found FOREIGN KEY (found_item_id)
        REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT uq_mc_pair UNIQUE (lost_item_id, found_item_id),
    INDEX idx_mc_lost_score (lost_item_id, total_score DESC),
    INDEX idx_mc_found_score (found_item_id, total_score DESC)
) ENGINE=InnoDB;

-- 7. Audit Log (History of claim and item lifecycle actions)
CREATE TABLE IF NOT EXISTS audit_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NULL,
    claim_id INT NULL,
    actor_id INT NULL,
    action VARCHAR(60) NOT NULL,
    details TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_al_item FOREIGN KEY (item_id)
        REFERENCES items(id) ON DELETE SET NULL,
    CONSTRAINT fk_al_claim FOREIGN KEY (claim_id)
        REFERENCES claims(id) ON DELETE SET NULL,
    CONSTRAINT fk_al_actor FOREIGN KEY (actor_id)
        REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_al_item (item_id),
    INDEX idx_al_claim (claim_id),
    INDEX idx_al_actor (actor_id),
    INDEX idx_al_created (created_at)
) ENGINE=InnoDB;
