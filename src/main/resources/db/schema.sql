
-- =========================================
-- SMART LOST AND FOUND DATABASE
-- =========================================

CREATE DATABASE IF NOT EXISTS smart_lost_found;

USE smart_lost_found;

-- =========================================
-- 1. USERS
-- =========================================

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,

    full_name VARCHAR(150) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,

    password_hash VARCHAR(255) NOT NULL,

    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_user_role
        CHECK (role IN ('USER', 'ADMIN'))
);

-- =========================================
-- 2. CATEGORIES
-- =========================================

CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,

    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- =========================================
-- 3. ITEM REPORTS
-- =========================================

CREATE TABLE IF NOT EXISTS item_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,

    reporter_id INT NOT NULL,
    category_id INT NOT NULL,

    report_type VARCHAR(10) NOT NULL,

    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,

    color VARCHAR(50),
    brand VARCHAR(100),

    item_date DATE NOT NULL,
    location VARCHAR(255) NOT NULL,

    latitude DECIMAL(10, 7) NULL,
    longitude DECIMAL(10, 7) NULL,

    distinguishing_features TEXT,
    image_path VARCHAR(500),

    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_report_user
        FOREIGN KEY (reporter_id)
        REFERENCES users(id),

    CONSTRAINT fk_report_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id),

    CONSTRAINT chk_report_type
        CHECK (report_type IN ('LOST', 'FOUND')),

    CONSTRAINT chk_report_status
        CHECK (status IN (
            'OPEN',
            'MATCHED',
            'CLAIM_PENDING',
            'RETURNED',
            'CLOSED'
        ))
);

CREATE INDEX idx_report_type
    ON item_reports(report_type);

CREATE INDEX idx_report_status
    ON item_reports(status);

CREATE INDEX idx_report_category
    ON item_reports(category_id);

CREATE INDEX idx_report_date
    ON item_reports(item_date);

-- =========================================
-- 4. CLAIMS
-- =========================================

CREATE TABLE IF NOT EXISTS claims (
    id INT AUTO_INCREMENT PRIMARY KEY,

    found_report_id INT NOT NULL,
    claimant_id INT NOT NULL,

    evidence_description TEXT,
    evidence_file_path VARCHAR(500),

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    reviewer_id INT,
    review_reason TEXT,

    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at DATETIME,
    returned_at DATETIME,

    CONSTRAINT fk_claim_report
        FOREIGN KEY (found_report_id)
        REFERENCES item_reports(id),

    CONSTRAINT fk_claim_user
        FOREIGN KEY (claimant_id)
        REFERENCES users(id),

    CONSTRAINT fk_claim_reviewer
        FOREIGN KEY (reviewer_id)
        REFERENCES users(id),

    CONSTRAINT chk_claim_status
        CHECK (status IN (
            'PENDING',
            'UNDER_REVIEW',
            'APPROVED',
            'REJECTED',
            'RETURNED'
        ))
);

CREATE INDEX idx_claim_status
    ON claims(status);

CREATE INDEX idx_claim_report
    ON claims(found_report_id);

-- =========================================
-- 5. NOTIFICATIONS
-- =========================================

CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,

    recipient_id INT NOT NULL,

    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,

    type VARCHAR(20) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_notification_user
        FOREIGN KEY (recipient_id)
        REFERENCES users(id),

    CONSTRAINT chk_notification_type
        CHECK (type IN ('MATCH', 'CLAIM', 'REPORT', 'SYSTEM'))
);

CREATE INDEX idx_notification_recipient
    ON notifications(recipient_id);

-- =========================================
-- 6. ITEM STATUS HISTORY
-- =========================================

CREATE TABLE IF NOT EXISTS item_status_history (
    id INT AUTO_INCREMENT PRIMARY KEY,

    report_id INT NOT NULL,

    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,

    changed_by INT,
    reason TEXT,

    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_item_history_report
        FOREIGN KEY (report_id)
        REFERENCES item_reports(id),

    CONSTRAINT fk_item_history_user
        FOREIGN KEY (changed_by)
        REFERENCES users(id)
);

-- =========================================
-- 7. CLAIM STATUS HISTORY
-- =========================================

CREATE TABLE IF NOT EXISTS claim_status_history (
    id INT AUTO_INCREMENT PRIMARY KEY,

    claim_id INT NOT NULL,

    old_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,

    changed_by INT,
    reason TEXT,

    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_claim_history_claim
        FOREIGN KEY (claim_id)
        REFERENCES claims(id),

    CONSTRAINT fk_claim_history_user
        FOREIGN KEY (changed_by)
        REFERENCES users(id)
);

-- =========================================
-- 8. MATCH RESULTS
-- =========================================

CREATE TABLE IF NOT EXISTS match_results (
    id INT AUTO_INCREMENT PRIMARY KEY,

    lost_report_id INT NOT NULL,
    found_report_id INT NOT NULL,

    total_score DECIMAL(5,2) NOT NULL,

    score_breakdown JSON,
    explanation TEXT,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_match_lost
        FOREIGN KEY (lost_report_id)
        REFERENCES item_reports(id),

    CONSTRAINT fk_match_found
        FOREIGN KEY (found_report_id)
        REFERENCES item_reports(id),

    CONSTRAINT uq_match_pair
        UNIQUE (lost_report_id, found_report_id),

    CONSTRAINT chk_match_score
        CHECK (total_score BETWEEN 0 AND 100)
);

CREATE TABLE IF NOT EXISTS user_preferences (
    user_id INT PRIMARY KEY,

    match_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    claim_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    report_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    email_notifications BOOLEAN NOT NULL DEFAULT FALSE,

    date_format VARCHAR(20) NOT NULL DEFAULT 'DD/MM/YYYY',
    dashboard_layout VARCHAR(20) NOT NULL DEFAULT 'Standard',

    public_profile BOOLEAN NOT NULL DEFAULT TRUE,
    show_email BOOLEAN NOT NULL DEFAULT FALSE,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_preferences_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);