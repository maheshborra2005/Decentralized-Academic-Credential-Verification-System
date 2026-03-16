-- V8: Insert Master Admin
-- Insert the master admin if it doesn't exist

-- First, create the master_admin table if it doesn't exist
CREATE TABLE IF NOT EXISTS master_admin (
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

-- Insert default master admin if not exists
INSERT IGNORE INTO master_admin (
    username, 
    password_hash, 
    full_name, 
    email, 
    wallet_address, 
    private_key
) VALUES (
    'master_admin',
    '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', -- password: pass123
    'Master Administrator',
    'master@academic-verification.com',
    '0x000352af44dea06F01a5c5419429bEe972a68779', -- User specified wallet
    '0xfb403f8dd4421bf48f6b39a66b628f39f0e2aa02743f2a360206c88666c7f1e4' -- User specified private key
);

-- Create college_admins table if it doesn't exist
CREATE TABLE IF NOT EXISTS college_admins (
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

-- Create college_issuers table if it doesn't exist
CREATE TABLE IF NOT EXISTS college_issuers (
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

-- Create indexes if they don't exist
CREATE INDEX IF NOT EXISTS idx_college_admins_university ON college_admins(university_short_code);
CREATE INDEX IF NOT EXISTS idx_college_issuers_university ON college_issuers(university_short_code);
CREATE INDEX IF NOT EXISTS idx_college_admins_wallet ON college_admins(wallet_address);
CREATE INDEX IF NOT EXISTS idx_college_issuers_wallet ON college_issuers(wallet_address);