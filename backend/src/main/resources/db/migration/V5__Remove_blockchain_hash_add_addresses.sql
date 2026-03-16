-- Migration to remove blockchain_hash column and add from_address, to_address columns
-- This implements the new verification approach where hash is not stored in MySQL

-- First, let's add the new columns to existing credential tables
-- We need to handle dynamic table names, so this will be a template

-- For the main credentials table (if it exists)
ALTER TABLE credentials 
ADD COLUMN IF NOT EXISTS from_address VARCHAR(42),
ADD COLUMN IF NOT EXISTS to_address VARCHAR(42);

-- Update existing records to set addresses from related data
-- This is a best-effort migration - some data might need manual cleanup

-- For university-specific tables, we'll need to handle them dynamically
-- The application will handle the migration of existing tables

-- Note: The blockchain_hash column will be dropped after ensuring all data is migrated
-- This is done in a separate step to ensure data safety

-- Add indexes for the new columns
CREATE INDEX IF NOT EXISTS idx_credentials_from_address ON credentials(from_address);
CREATE INDEX IF NOT EXISTS idx_credentials_to_address ON credentials(to_address);
CREATE INDEX IF NOT EXISTS idx_credentials_official_reg_id ON credentials(official_reg_id);

-- The actual column drop will be handled by the application to ensure
-- all university-specific tables are properly migrated