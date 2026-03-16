-- Migration to update share_links table to use credential_id instead of blockchain_hash
-- This is part of the blockchain hash removal from MySQL storage

-- Add credential_id column
ALTER TABLE share_links ADD COLUMN credential_id BIGINT;

-- Add foreign key constraint (optional, depends on your database setup)
-- ALTER TABLE share_links ADD CONSTRAINT fk_share_links_credential_id 
--     FOREIGN KEY (credential_id) REFERENCES credentials(credential_id);

-- Note: We keep blockchain_hash column for backward compatibility during transition
-- In a future migration, we can remove it once all share links are migrated

-- Update existing share links to use credential_id where possible
-- This would require a data migration script that maps blockchain_hash to credential_id
-- For now, we'll leave existing records as-is and new records will use credential_id

-- Add index for performance
CREATE INDEX idx_share_links_credential_id ON share_links(credential_id);
CREATE INDEX idx_share_links_credential_id_active ON share_links(credential_id, is_active);