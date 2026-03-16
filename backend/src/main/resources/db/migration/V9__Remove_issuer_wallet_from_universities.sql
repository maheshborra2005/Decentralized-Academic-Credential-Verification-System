-- Remove issuer_wallet_address from universities table
-- Since admins and issuers now have separate tables with their own wallets

-- Drop the unique constraint on issuer_wallet_address first
ALTER TABLE universities DROP INDEX issuer_wallet_address;

-- Remove the issuer_wallet_address column
ALTER TABLE universities DROP COLUMN issuer_wallet_address;