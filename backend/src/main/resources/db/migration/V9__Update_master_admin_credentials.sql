-- V9: Update Master Admin Credentials
-- Update the master admin credentials to user-specified values

-- Update existing master admin record
UPDATE master_admin 
SET 
    password_hash = '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', -- password: pass123
    wallet_address = '0x000352af44dea06F01a5c5419429bEe972a68779',
    private_key = '0xfb403f8dd4421bf48f6b39a66b628f39f0e2aa02743f2a360206c88666c7f1e4',
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'master_admin';

-- If no record was updated, insert the new one
INSERT INTO master_admin (
    username, 
    password_hash, 
    full_name, 
    email, 
    wallet_address, 
    private_key
) 
SELECT 
    'master_admin',
    '$2a$12$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', -- password: pass123
    'Master Administrator',
    'master@academic-verification.com',
    '0x000352af44dea06F01a5c5419429bEe972a68779',
    '0xfb403f8dd4421bf48f6b39a66b628f39f0e2aa02743f2a360206c88666c7f1e4'
WHERE NOT EXISTS (SELECT 1 FROM master_admin WHERE username = 'master_admin');