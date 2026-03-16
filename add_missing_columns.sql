-- Add missing from_address and to_address columns to existing credential tables
-- This fixes the database schema mismatch issue

-- First, check if credentials_tu table exists and add columns
ALTER TABLE credentials_tu 
ADD COLUMN from_address VARCHAR(42),
ADD COLUMN to_address VARCHAR(42);

-- Add indexes for performance
CREATE INDEX idx_credentials_tu_from_address ON credentials_tu(from_address);
CREATE INDEX idx_credentials_tu_to_address ON credentials_tu(to_address);

-- Show the updated table structure
DESCRIBE credentials_tu;