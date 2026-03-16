-- V4: Wallet-based Architecture Migration
-- This migration transforms the system to be wallet-centric and adds hierarchical admin structure

-- Add new role for university admins
ALTER TABLE operational_users ADD COLUMN IF NOT EXISTS university_id BIGINT;
ALTER TABLE operational_users ADD CONSTRAINT fk_operational_user_university 
    FOREIGN KEY (university_id) REFERENCES universities(university_id);

-- Update students table to be wallet-centric
ALTER TABLE students DROP CONSTRAINT IF EXISTS students_pkey;
ALTER TABLE students ADD COLUMN IF NOT EXISTS wallet_address VARCHAR(42);
ALTER TABLE students ADD COLUMN IF NOT EXISTS university_id BIGINT;
ALTER TABLE students ADD CONSTRAINT fk_student_university 
    FOREIGN KEY (university_id) REFERENCES universities(university_id);

-- Create unique constraint on wallet address
ALTER TABLE students ADD CONSTRAINT uk_student_wallet UNIQUE (wallet_address);

-- Update students to use wallet as primary identifier
-- For existing students without wallet, generate placeholder addresses
UPDATE students SET wallet_address = CONCAT('0x', LPAD(TO_HEX(student_id), 40, '0')) 
WHERE wallet_address IS NULL;

-- Make wallet_address NOT NULL after populating
ALTER TABLE students ALTER COLUMN wallet_address SET NOT NULL;

-- Add from_address and to_address to all credential tables
DO $$
DECLARE
    table_name TEXT;
    university_record RECORD;
BEGIN
    -- Get all universities and update their credential tables
    FOR university_record IN SELECT university_id, short_code FROM universities LOOP
        table_name := 'credentials_' || LOWER(university_record.short_code);
        
        -- Check if table exists
        IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = table_name) THEN
            -- Add from_address and to_address columns
            EXECUTE format('ALTER TABLE %I ADD COLUMN IF NOT EXISTS from_address VARCHAR(42)', table_name);
            EXECUTE format('ALTER TABLE %I ADD COLUMN IF NOT EXISTS to_address VARCHAR(42)', table_name);
            
            -- Update existing records with university issuer wallet and student wallet
            EXECUTE format('
                UPDATE %I c 
                SET from_address = u.issuer_wallet_address,
                    to_address = s.wallet_address
                FROM universities u, students s 
                WHERE u.university_id = %L 
                AND s.student_id = c.student_id
                AND c.from_address IS NULL
            ', table_name, university_record.university_id);
            
            -- Make columns NOT NULL after populating
            EXECUTE format('ALTER TABLE %I ALTER COLUMN from_address SET NOT NULL', table_name);
            EXECUTE format('ALTER TABLE %I ALTER COLUMN to_address SET NOT NULL', table_name);
            
            -- Add indexes for performance
            EXECUTE format('CREATE INDEX IF NOT EXISTS idx_%I_from_address ON %I (from_address)', table_name, table_name);
            EXECUTE format('CREATE INDEX IF NOT EXISTS idx_%I_to_address ON %I (to_address)', table_name, table_name);
            EXECUTE format('CREATE INDEX IF NOT EXISTS idx_%I_addresses ON %I (from_address, to_address)', table_name, table_name);
        END IF;
    END LOOP;
END $$;

-- Create university_admins table for hierarchical admin structure
CREATE TABLE IF NOT EXISTS university_admins (
    admin_id BIGINT NOT NULL,
    university_id BIGINT NOT NULL,
    wallet_address VARCHAR(42),
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assigned_by BIGINT,
    is_active BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (admin_id, university_id),
    FOREIGN KEY (admin_id) REFERENCES operational_users(user_id),
    FOREIGN KEY (university_id) REFERENCES universities(university_id),
    FOREIGN KEY (assigned_by) REFERENCES operational_users(user_id)
);

-- Create index for university admin lookups
CREATE INDEX IF NOT EXISTS idx_university_admins_university ON university_admins (university_id);
CREATE INDEX IF NOT EXISTS idx_university_admins_wallet ON university_admins (wallet_address);

-- Add super admin role (update existing admin to super admin)
UPDATE operational_users SET role = 'SUPER_ADMIN' WHERE role = 'ADMIN' AND user_id = 1;

-- Insert university admin relationships for existing users
INSERT INTO university_admins (admin_id, university_id, wallet_address, assigned_by)
SELECT 
    ou.user_id,
    ou.university_id,
    u.issuer_wallet_address,
    1 -- Assigned by super admin
FROM operational_users ou
JOIN universities u ON ou.university_id = u.university_id
WHERE ou.role IN ('ISSUER', 'VERIFIER') 
AND ou.university_id IS NOT NULL
ON CONFLICT (admin_id, university_id) DO NOTHING;

-- Create wallet_authentication table for wallet-based auth
CREATE TABLE IF NOT EXISTS wallet_authentication (
    wallet_address VARCHAR(42) PRIMARY KEY,
    nonce VARCHAR(255) NOT NULL,
    last_login TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for wallet auth lookups
CREATE INDEX IF NOT EXISTS idx_wallet_auth_nonce ON wallet_authentication (nonce);

-- Add wallet signature verification table
CREATE TABLE IF NOT EXISTS wallet_signatures (
    signature_id BIGSERIAL PRIMARY KEY,
    wallet_address VARCHAR(42) NOT NULL,
    message_hash VARCHAR(66) NOT NULL,
    signature VARCHAR(132) NOT NULL,
    operation_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    used BOOLEAN DEFAULT FALSE
);

-- Create indexes for signature verification
CREATE INDEX IF NOT EXISTS idx_wallet_signatures_wallet ON wallet_signatures (wallet_address);
CREATE INDEX IF NOT EXISTS idx_wallet_signatures_hash ON wallet_signatures (message_hash);
CREATE INDEX IF NOT EXISTS idx_wallet_signatures_operation ON wallet_signatures (operation_type);

-- Update audit logs to include wallet addresses
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS wallet_address VARCHAR(42);
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS from_address VARCHAR(42);
ALTER TABLE audit_logs ADD COLUMN IF NOT EXISTS to_address VARCHAR(42);

-- Create indexes for audit log wallet lookups
CREATE INDEX IF NOT EXISTS idx_audit_logs_wallet ON audit_logs (wallet_address);
CREATE INDEX IF NOT EXISTS idx_audit_logs_from_address ON audit_logs (from_address);
CREATE INDEX IF NOT EXISTS idx_audit_logs_to_address ON audit_logs (to_address);

-- Update verification table to include wallet addresses
ALTER TABLE verifications ADD COLUMN IF NOT EXISTS verifier_wallet VARCHAR(42);
ALTER TABLE verifications ADD COLUMN IF NOT EXISTS student_wallet VARCHAR(42);

-- Create indexes for verification wallet lookups
CREATE INDEX IF NOT EXISTS idx_verifications_verifier_wallet ON verifications (verifier_wallet);
CREATE INDEX IF NOT EXISTS idx_verifications_student_wallet ON verifications (student_wallet);

-- Create university_wallet_mapping table for flexible wallet management
CREATE TABLE IF NOT EXISTS university_wallet_mapping (
    mapping_id BIGSERIAL PRIMARY KEY,
    university_id BIGINT NOT NULL,
    wallet_address VARCHAR(42) NOT NULL,
    wallet_type VARCHAR(20) NOT NULL CHECK (wallet_type IN ('ISSUER', 'ADMIN', 'BACKUP')),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    FOREIGN KEY (university_id) REFERENCES universities(university_id),
    FOREIGN KEY (created_by) REFERENCES operational_users(user_id),
    UNIQUE (university_id, wallet_address, wallet_type)
);

-- Create indexes for wallet mapping
CREATE INDEX IF NOT EXISTS idx_university_wallet_mapping_university ON university_wallet_mapping (university_id);
CREATE INDEX IF NOT EXISTS idx_university_wallet_mapping_wallet ON university_wallet_mapping (wallet_address);
CREATE INDEX IF NOT EXISTS idx_university_wallet_mapping_type ON university_wallet_mapping (wallet_type);

-- Insert existing university issuer wallets into mapping
INSERT INTO university_wallet_mapping (university_id, wallet_address, wallet_type, created_by)
SELECT 
    university_id,
    issuer_wallet_address,
    'ISSUER',
    1
FROM universities 
WHERE issuer_wallet_address IS NOT NULL
ON CONFLICT (university_id, wallet_address, wallet_type) DO NOTHING;

-- Create function to get student by wallet address
CREATE OR REPLACE FUNCTION get_student_by_wallet(wallet_addr VARCHAR(42))
RETURNS TABLE (
    student_id BIGINT,
    wallet_address VARCHAR(42),
    display_name VARCHAR(255),
    primary_email VARCHAR(255),
    university_id BIGINT,
    university_name VARCHAR(255),
    university_short_code VARCHAR(10)
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        s.student_id,
        s.wallet_address,
        s.display_name,
        s.primary_email,
        s.university_id,
        u.name,
        u.short_code
    FROM students s
    LEFT JOIN universities u ON s.university_id = u.university_id
    WHERE s.wallet_address = wallet_addr;
END;
$$ LANGUAGE plpgsql;

-- Create function to check university access for user
CREATE OR REPLACE FUNCTION check_university_access(user_id_param BIGINT, university_id_param BIGINT)
RETURNS BOOLEAN AS $$
DECLARE
    user_role VARCHAR(20);
    has_access BOOLEAN := FALSE;
BEGIN
    -- Get user role
    SELECT role INTO user_role FROM operational_users WHERE user_id = user_id_param;
    
    -- Super admin has access to all universities
    IF user_role = 'SUPER_ADMIN' THEN
        RETURN TRUE;
    END IF;
    
    -- Check if user is admin/issuer/verifier for this university
    SELECT EXISTS(
        SELECT 1 FROM university_admins ua
        JOIN operational_users ou ON ua.admin_id = ou.user_id
        WHERE ua.admin_id = user_id_param 
        AND ua.university_id = university_id_param
        AND ua.is_active = TRUE
        AND ou.is_active = TRUE
    ) INTO has_access;
    
    RETURN has_access;
END;
$$ LANGUAGE plpgsql;

-- Create function to get credentials by wallet address
CREATE OR REPLACE FUNCTION get_credentials_by_wallet(wallet_addr VARCHAR(42))
RETURNS TABLE (
    credential_id BIGINT,
    blockchain_hash VARCHAR(64),
    official_reg_id VARCHAR(100),
    credential_data JSONB,
    issue_date TIMESTAMP,
    status VARCHAR(20),
    blockchain_tx_hash VARCHAR(66),
    from_address VARCHAR(42),
    to_address VARCHAR(42),
    university_short_code VARCHAR(10)
) AS $$
DECLARE
    university_record RECORD;
    table_name TEXT;
BEGIN
    -- Loop through all universities and their credential tables
    FOR university_record IN SELECT university_id, short_code FROM universities LOOP
        table_name := 'credentials_' || LOWER(university_record.short_code);
        
        -- Check if table exists
        IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = table_name) THEN
            -- Return credentials from this university's table
            RETURN QUERY EXECUTE format('
                SELECT 
                    c.credential_id,
                    c.blockchain_hash,
                    c.official_reg_id,
                    c.credential_data,
                    c.issue_date,
                    c.status,
                    c.blockchain_tx_hash,
                    c.from_address,
                    c.to_address,
                    %L as university_short_code
                FROM %I c
                WHERE c.to_address = %L
                ORDER BY c.issue_date DESC
            ', university_record.short_code, table_name, wallet_addr);
        END IF;
    END LOOP;
END;
$$ LANGUAGE plpgsql;

-- Add comments for documentation
COMMENT ON TABLE university_admins IS 'Hierarchical admin structure linking users to universities';
COMMENT ON TABLE wallet_authentication IS 'Wallet-based authentication with nonce management';
COMMENT ON TABLE wallet_signatures IS 'Wallet signature verification for secure operations';
COMMENT ON TABLE university_wallet_mapping IS 'Flexible mapping of wallets to universities';
COMMENT ON FUNCTION get_student_by_wallet(VARCHAR) IS 'Retrieve student information by wallet address';
COMMENT ON FUNCTION check_university_access(BIGINT, BIGINT) IS 'Check if user has access to specific university';
COMMENT ON FUNCTION get_credentials_by_wallet(VARCHAR) IS 'Get all credentials for a wallet address across universities';

-- Update existing data to ensure consistency
UPDATE students SET university_id = 1 WHERE university_id IS NULL AND student_id <= 2;
UPDATE operational_users SET university_id = 1 WHERE university_id IS NULL AND role IN ('ISSUER', 'VERIFIER');