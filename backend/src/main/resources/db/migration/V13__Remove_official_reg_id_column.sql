-- Migration to remove official_reg_id column from credential tables
-- The official registration ID is now stored within the credential_data JSON

-- Remove official_reg_id column from TU credentials table
ALTER TABLE credentials_tu DROP COLUMN IF EXISTS official_reg_id;

-- Remove official_reg_id column from SRM credentials table  
ALTER TABLE credentials_srm DROP COLUMN IF EXISTS official_reg_id;

-- Remove official_reg_id column from any other existing credential tables
-- Note: This will be applied to all existing credential tables dynamically

-- Update any existing credential tables that might exist
-- The DynamicTableService will handle new tables without this column