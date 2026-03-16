-- Update missing created_at timestamps for existing records
-- This migration ensures all existing records have proper created_at values

-- Update universities table - set created_at to current timestamp for records that don't have it
UPDATE universities 
SET created_at = CURRENT_TIMESTAMP 
WHERE created_at IS NULL;

-- Update college_admins table - set created_at to current timestamp for records that don't have it
UPDATE college_admins 
SET created_at = CURRENT_TIMESTAMP 
WHERE created_at IS NULL;

-- Update college_issuers table - set created_at to current timestamp for records that don't have it
UPDATE college_issuers 
SET created_at = CURRENT_TIMESTAMP 
WHERE created_at IS NULL;

-- Update master_admins table - set created_at to current timestamp for records that don't have it
UPDATE master_admins 
SET created_at = CURRENT_TIMESTAMP 
WHERE created_at IS NULL;

-- Ensure created_at columns are NOT NULL going forward
ALTER TABLE universities ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE college_admins ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE college_issuers ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE master_admins ALTER COLUMN created_at SET NOT NULL;