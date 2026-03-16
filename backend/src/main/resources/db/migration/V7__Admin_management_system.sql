-- V7: Admin Management System
-- Create tables for hierarchical admin management

-- Master Admin table (only one master admin)
CREATE TABLE master_admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    wallet_address VARCHAR(42) NOT NULL UNIQUE,
    private_key VARCHAR(66) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

-- Insert default master admin (using first Ganache account)
INSERT INTO master_admin (
    username, 
    password_hash, 
    full_name, 
    email, 
    wallet_address, 
    private_key
) VALUES (
    'master_admin',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6hsxq5S/kS', -- password: admin123
    'Master Administrator',
    'master@academic-verification.com',
    '0x90F79bf6EB2c4f870365E785982E1f101E93b906', -- First Ganache account
    '0x7c852118294e51e653712a81e05800f419141751be58f605c371e15141b007a6' -- First Ganache private key
);

-- College Admins table
CREATE TABLE college_admins (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    wallet_address VARCHAR(42) NOT NULL UNIQUE,
    private_key VARCHAR(66) NOT NULL,
    university_short_code VARCHAR(10) NOT NULL,
    created_by_master BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (created_by_master) REFERENCES master_admin(id)
);

-- College Issuers table
CREATE TABLE college_issuers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    wallet_address VARCHAR(42) NOT NULL UNIQUE,
    private_key VARCHAR(66) NOT NULL,
    university_short_code VARCHAR(10) NOT NULL,
    created_by_admin BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (created_by_admin) REFERENCES college_admins(id)
);

-- Create indexes for better performance
CREATE INDEX idx_college_admins_university ON college_admins(university_short_code);
CREATE INDEX idx_college_issuers_university ON college_issuers(university_short_code);
CREATE INDEX idx_college_admins_wallet ON college_admins(wallet_address);
CREATE INDEX idx_college_issuers_wallet ON college_issuers(wallet_address);