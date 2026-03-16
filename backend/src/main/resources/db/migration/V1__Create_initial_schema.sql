-- Academic Credential Verification System Database Schema
-- Version 1.0 - Initial Schema Creation (MySQL)

-- =====================================================
-- Identity Tables (Centralized)
-- =====================================================

-- Universities Table
CREATE TABLE universities (
    university_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    short_code VARCHAR(50) NOT NULL UNIQUE, -- Used for dynamic credential table naming (e.g., credentials_GTU)
    name VARCHAR(255) NOT NULL UNIQUE,
    country VARCHAR(100),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Students Table (Central Identity)
CREATE TABLE students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_address CHAR(42) NOT NULL UNIQUE, -- Student's immutable blockchain identifier
    display_name VARCHAR(255) NOT NULL,    -- Student's preferred name for portal
    primary_email VARCHAR(255) NOT NULL UNIQUE,
    phone_no VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- Authentication Tables (Separate Access Control)
-- =====================================================

-- Student Credentials Table
CREATE TABLE student_credentials (
    student_id BIGINT PRIMARY KEY, -- Foreign Key is also the Primary Key (1:1 relationship)
    login_email VARCHAR(255) NOT NULL UNIQUE, -- Login ID
    password_hash CHAR(60) NOT NULL, -- BCrypt hash
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Operational Users Table (Staff/Verifier)
CREATE TABLE users_operational (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE, -- Staff/Verifier Login ID
    password_hash CHAR(60) NOT NULL, -- BCrypt hash
    role VARCHAR(50) NOT NULL,       -- ADMIN, ISSUER, or VERIFIER
    university_id BIGINT,            -- Links Issuer/Admin to institution
    is_mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (university_id) REFERENCES universities(university_id) ON DELETE SET NULL
);

-- =====================================================
-- Workflow & Audit Tables
-- =====================================================

-- Share Links Table
CREATE TABLE share_links (
    link_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    blockchain_hash CHAR(64) NOT NULL UNIQUE, -- Links the token to the specific hash
    unique_token CHAR(32) NOT NULL UNIQUE,   -- The short, shareable token in the URL
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    expires_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Verifications Table
CREATE TABLE verifications (
    verification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    blockchain_hash CHAR(64) NOT NULL,
    verifier_user_id BIGINT,
    verification_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_valid_on_chain BOOLEAN NOT NULL,
    ip_address VARCHAR(45) NOT NULL, -- IPv4 and IPv6 compatible
    FOREIGN KEY (verifier_user_id) REFERENCES users_operational(user_id) ON DELETE SET NULL
);

-- Audit Logs Table
CREATE TABLE audit_logs (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id BIGINT,                      -- User who performed the action (NULL for system events)
    action_type VARCHAR(100) NOT NULL,   -- e.g., 'LOGIN_SUCCESS', 'CREDENTIAL_REVOKED'
    details JSON NOT NULL,               -- Contextual data for the action
    ip_address VARCHAR(45),              -- IPv4 and IPv6 compatible
    FOREIGN KEY (user_id) REFERENCES users_operational(user_id) ON DELETE SET NULL
);

-- =====================================================
-- Performance Indexes
-- =====================================================

-- Index for fast verification lookups
CREATE INDEX idx_share_links_hash ON share_links (blockchain_hash);
CREATE INDEX idx_share_links_token ON share_links (unique_token);

-- Index for fast audit/reporting on verification attempts
CREATE INDEX idx_verifications_hash ON verifications (blockchain_hash);
CREATE INDEX idx_verifications_date ON verifications (verification_date);

-- Index for efficient chronological lookup
CREATE INDEX idx_audit_logs_time ON audit_logs (timestamp);
CREATE INDEX idx_audit_logs_user ON audit_logs (user_id);
CREATE INDEX idx_audit_logs_action ON audit_logs (action_type);

-- Index for user lookups
CREATE INDEX idx_students_wallet ON students (wallet_address);
CREATE INDEX idx_students_email ON students (primary_email);
CREATE INDEX idx_operational_users_email ON users_operational (email);
CREATE INDEX idx_operational_users_university ON users_operational (university_id);

-- Index for university lookups
CREATE INDEX idx_universities_short_code ON universities (short_code);