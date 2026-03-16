-- Simple Sample Data for Academic Credential Verification System
-- This script adds sample data without duplicating existing records

USE blockchain_db;

-- =====================================================
-- 1. SAMPLE NOTIFICATIONS DATA
-- =====================================================

INSERT INTO notifications (student_id, subject, message, notification_type, credential_hash, is_read, created_at) VALUES
(1, 'Welcome to the System', 'Your student account has been created successfully.', 'SYSTEM', NULL, false, NOW()),
(2, 'Credential Verification Request', 'A verifier has requested to verify your Computer Science degree.', 'VERIFICATION', NULL, false, NOW()),
(3, 'New Credential Available', 'Your Bachelor of Engineering degree has been issued and is now available.', 'CREDENTIAL_ISSUED', 'sample_hash_12345', false, NOW()),
(4, 'Profile Update Required', 'Please update your contact information in your profile.', 'SYSTEM', NULL, true, NOW()),
(5, 'Credential Shared', 'You have successfully shared your credential with XYZ Company.', 'CREDENTIAL_SHARED', 'sample_hash_67890', true, NOW()),
(6, 'Degree Verification Complete', 'Your Engineering degree has been successfully verified by ABC Corp.', 'VERIFICATION', 'sample_hash_11111', true, NOW()),
(7, 'New Credential Issued', 'Your Master of Science degree has been issued.', 'CREDENTIAL_ISSUED', 'sample_hash_22222', false, NOW()),
(8, 'Account Security Alert', 'Your account was accessed from a new device.', 'SYSTEM', NULL, false, NOW()),
(9, 'Credential Expiry Notice', 'Your certification will expire in 30 days. Please renew.', 'SYSTEM', 'sample_hash_33333', false, NOW()),
(10, 'Verification Completed', 'Your degree has been successfully verified by TechCorp Inc.', 'VERIFICATION', 'sample_hash_44444', false, NOW()),
(11, 'New Credential Request', 'A new credential has been requested for your account.', 'SYSTEM', NULL, false, NOW()),
(12, 'Credential Update', 'Your credential information has been updated.', 'CREDENTIAL_ISSUED', 'sample_hash_55555', false, NOW()),
(13, 'System Maintenance', 'The system will undergo maintenance on Sunday.', 'SYSTEM', NULL, true, NOW()),
(14, 'Verification Success', 'Your credential has been successfully verified by Global Corp.', 'VERIFICATION', 'sample_hash_66666', true, NOW()),
(15, 'New Feature Available', 'Check out our new credential sharing feature!', 'SYSTEM', NULL, false, NOW());

-- =====================================================
-- 2. SAMPLE AUDIT LOGS DATA
-- =====================================================

INSERT INTO audit_logs (action_type, user_id, details, ip_address, timestamp) VALUES
('CREATE_STUDENT', NULL, 'New student registration completed', '192.168.1.200', NOW()),
('LOGIN', 2, 'Successful login attempt from issuer', '192.168.1.201', NOW()),
('ISSUE_CREDENTIAL', 2, 'Credential issued for Computer Science degree', '192.168.1.202', NOW()),
('VERIFY_CREDENTIAL', 3, 'Credential verification completed successfully', '192.168.1.203', NOW()),
('UPDATE_PROFILE', 1, 'Profile information updated', '192.168.1.204', NOW()),
('LOGIN', 1, 'Admin login from Tech University', '192.168.1.205', NOW()),
('ISSUE_CREDENTIAL', 2, 'Batch credential issuance for Engineering students', '192.168.1.206', NOW()),
('REVOKE_CREDENTIAL', 2, 'Credential revoked due to policy violation', '192.168.1.207', NOW()),
('SHARE_CREDENTIAL', 1, 'Credential shared with employer', '192.168.1.208', NOW()),
('VERIFY_CREDENTIAL', 3, 'Third-party verification request processed', '192.168.1.209', NOW()),
('LOGIN', 4, 'Verifier login from Tech University', '192.168.1.210', NOW()),
('CREATE_STUDENT', NULL, 'Student self-registration completed', '192.168.1.211', NOW()),
('UPDATE_CREDENTIAL', 2, 'Credential data updated', '192.168.1.212', NOW()),
('EXPORT_CREDENTIAL', 1, 'Credential exported to PDF', '192.168.1.213', NOW()),
('SYSTEM_BACKUP', 1, 'System backup completed successfully', '192.168.1.214', NOW());

-- =====================================================
-- 3. SAMPLE TRANSACTION RECORDS DATA
-- =====================================================

INSERT INTO transaction_records (transaction_hash, block_number, gas_used, gas_price, transaction_type, from_address, to_address, status, created_at) VALUES
('0xA234567890abcdef1234567890abcdef1234567890abcdef1234567890abcdef', 200, 21000, 20000000000, 'CREDENTIAL_ISSUE', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0xB345678901bcdef12345678901bcdef12345678901bcdef12345678901bcdef1', 201, 25000, 20000000000, 'CREDENTIAL_REVOKE', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0xC456789012cdef123456789012cdef123456789012cdef123456789012cdef12', 202, 22000, 20000000000, 'CREDENTIAL_ISSUE', '0xcb2680461c8dcFD3D9086f7bB1D01978561C1b35', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0xD56789013def1234567890123def1234567890123def1234567890123def123', 203, 23500, 20000000000, 'CREDENTIAL_VERIFY', '0x742d35Cc6634C0532925a3b8D4C9db96C4b5Da95', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0xE6789014ef123456789014ef123456789014ef123456789014ef123456789014', 204, 24000, 20000000000, 'CREDENTIAL_ISSUE', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0xF789015f123456789015f123456789015f123456789015f123456789015f1234', 205, 26000, 20000000000, 'CREDENTIAL_ISSUE', '0xcb2680461c8dcFD3D9086f7bB1D01978561C1b35', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0x189016f123456789016f123456789016f123456789016f123456789016f12345', 206, 27000, 20000000000, 'CREDENTIAL_VERIFY', '0x742d35Cc6634C0532925a3b8D4C9db96C4b5Da95', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0x289017f123456789017f123456789017f123456789017f123456789017f12346', 207, 28000, 20000000000, 'CREDENTIAL_ISSUE', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0x389018f123456789018f123456789018f123456789018f123456789018f12347', 208, 29000, 20000000000, 'CREDENTIAL_REVOKE', '0xcb2680461c8dcFD3D9086f7bB1D01978561C1b35', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0x489019f123456789019f123456789019f123456789019f123456789019f12348', 209, 30000, 20000000000, 'CREDENTIAL_VERIFY', '0x742d35Cc6634C0532925a3b8D4C9db96C4b5Da95', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0x589020f123456789020f123456789020f123456789020f123456789020f12349', 210, 31000, 20000000000, 'CREDENTIAL_ISSUE', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW()),
('0x689021f123456789021f123456789021f123456789021f123456789021f12350', 211, 32000, 20000000000, 'CREDENTIAL_VERIFY', '0xcb2680461c8dcFD3D9086f7bB1D01978561C1b35', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 'SUCCESS', NOW());

-- Display summary of inserted data
SELECT 'DATA INSERTION SUMMARY' as Info;
SELECT 'UNIVERSITIES' as Table_Name, COUNT(*) as Record_Count FROM universities
UNION ALL
SELECT 'STUDENTS', COUNT(*) FROM students
UNION ALL
SELECT 'OPERATIONAL_USERS', COUNT(*) FROM users_operational
UNION ALL
SELECT 'NOTIFICATIONS', COUNT(*) FROM notifications
UNION ALL
SELECT 'AUDIT_LOGS', COUNT(*) FROM audit_logs
UNION ALL
SELECT 'TRANSACTION_RECORDS', COUNT(*) FROM transaction_records
UNION ALL
SELECT 'CREDENTIALS_TU', COUNT(*) FROM credentials_tu;

-- Show student distribution by email domain
SELECT 'STUDENT EMAIL DOMAINS' as Info;
SELECT 
    SUBSTRING_INDEX(primary_email, '@', -1) as email_domain,
    COUNT(*) as student_count
FROM students 
GROUP BY SUBSTRING_INDEX(primary_email, '@', -1)
ORDER BY student_count DESC;

-- Show operational users by role
SELECT 'OPERATIONAL USERS BY ROLE' as Info;
SELECT 
    role,
    COUNT(*) as user_count
FROM users_operational
GROUP BY role
ORDER BY role;

-- Show recent notifications
SELECT 'RECENT NOTIFICATIONS' as Info;
SELECT 
    n.subject,
    s.display_name as student_name,
    n.notification_type,
    n.is_read
FROM notifications n
JOIN students s ON n.student_id = s.student_id
ORDER BY n.created_at DESC
LIMIT 10;