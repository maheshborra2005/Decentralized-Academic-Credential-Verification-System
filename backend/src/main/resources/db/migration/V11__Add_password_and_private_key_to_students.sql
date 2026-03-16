-- Migration to add password_hash and private_key columns to students table
-- This supports the new simplified student registration and login system

ALTER TABLE students 
ADD COLUMN password_hash VARCHAR(255) NULL COMMENT 'Hashed password for student login',
ADD COLUMN private_key VARCHAR(66) NULL COMMENT 'Encrypted private key for blockchain operations';

-- Update existing students to have empty password hash (they will need to re-register)
-- In production, you might want to handle this differently
UPDATE students SET password_hash = '', private_key = '' WHERE password_hash IS NULL;

-- Make the columns NOT NULL after setting default values
ALTER TABLE students 
MODIFY COLUMN password_hash VARCHAR(255) NOT NULL,
MODIFY COLUMN private_key VARCHAR(66) NOT NULL;

-- Add index on wallet_address for faster lookups during login
CREATE INDEX idx_students_wallet_address ON students(wallet_address);