-- Final Sample Data for Academic Credential Verification System
-- This script adds unique additional data for testing

USE blockchain_db;

-- =====================================================
-- 1. ADDITIONAL UNIQUE STUDENTS DATA
-- =====================================================

INSERT INTO students (display_name, primary_email, phone_no, wallet_address, created_at) VALUES
-- Additional Computer Science Students
('Alex Chen', 'alex.chen@mit.edu', '+1-617-555-0201', '0xA11111111111111111111111111111111111112', NOW()),
('Sarah Williams', 'sarah.williams@stanford.edu', '+1-650-555-0202', '0xB22222222222222222222222222222222222223', NOW()),
('David Brown', 'david.brown@oxford.ac.uk', '+44-1865-555-0203', '0xC33333333333333333333333333333333333334', NOW()),
('Priya Sharma', 'priya.sharma@iitd.ac.in', '+91-11-555-0204', '0xD44444444444444444444444444444444444445', NOW()),
('James Wilson', 'james.wilson@utoronto.ca', '+1-416-555-0205', '0xE55555555555555555555555555555555555556', NOW()),

-- Additional Engineering Students
('Lisa Wang', 'lisa.wang@nus.edu.sg', '+65-6555-0206', '0xF66666666666666666666666666666666666667', NOW()),
('Marco Rossi', 'marco.rossi@ethz.ch', '+41-44-555-0207', '0x177777777777777777777777777777777777778', NOW()),
('Emma Johnson', 'emma.johnson@unimelb.edu.au', '+61-3-555-0208', '0x288888888888888888888888888888888888889', NOW()),
('Carlos Rodriguez', 'carlos.rodriguez@techuniversity.edu', '+1-555-555-0209', '0x39999999999999999999999999999999999999A', NOW()),
('Yuki Sato', 'yuki.sato@mit.edu', '+1-617-555-0210', '0x4AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAB', NOW()),

-- Additional Business Students
('Robert Kim', 'robert.kim@stanford.edu', '+1-650-555-0211', '0x5BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBC', NOW()),
('Sophie Martin', 'sophie.martin@oxford.ac.uk', '+44-1865-555-0212', '0x6CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCD', NOW()),
('Raj Patel', 'raj.patel@iitd.ac.in', '+91-11-555-0213', '0x7DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDE', NOW()),
('Anna Kowalski', 'anna.kowalski@utoronto.ca', '+1-416-555-0214', '0x8EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEF', NOW()),
('Hassan Ali', 'hassan.ali@nus.edu.sg', '+65-6555-0215', '0x9FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF0', NOW()),

-- Additional Science Students
('Marie Dubois', 'marie.dubois@ethz.ch', '+41-44-555-0216', '0xA01010101010101010101010101010101010101', NOW()),
('Tom Anderson', 'tom.anderson@unimelb.edu.au', '+61-3-555-0217', '0xB02020202020202020202020202020202020202', NOW()),
('Isabella Garcia', 'isabella.garcia@techuniversity.edu', '+1-555-555-0218', '0xC03030303030303030303030303030303030303', NOW()),
('Hiroshi Tanaka', 'hiroshi.tanaka@mit.edu', '+1-617-555-0219', '0xD04040404040404040404040404040404040404', NOW()),
('Elena Petrov', 'elena.petrov@stanford.edu', '+1-650-555-0220', '0xE05050505050505050505050505050505050505', NOW());

-- =====================================================
-- 2. SAMPLE NOTIFICATIONS DATA
-- =====================================================

INSERT INTO notifications (student_id, subject, message, notification_type, credential_hash, is_read, created_at) VALUES
(3, 'Welcome to the System', 'Your student account has been created successfully.', 'SYSTEM', NULL, false, NOW()),
(4, 'Credential Verification Request', 'A verifier has requested to verify your Computer Science degree.', 'VERIFICATION', NULL, false, NOW()),
(5, 'New Credential Available', 'Your Bachelor of Engineering degree has been issued and is now available.', 'CREDENTIAL_ISSUED', 'sample_hash_12345', false, NOW()),
(6, 'Profile Update Required', 'Please update your contact information in your profile.', 'SYSTEM', NULL, true, NOW()),
(7, 'Credential Shared', 'You have successfully shared your credential with XYZ Company.', 'CREDENTIAL_SHARED', 'sample_hash_67890', true, NOW()),
(8, 'Degree Verification Complete', 'Your Engineering degree has been successfully verified by ABC Corp.', 'VERIFICATION', 'sample_hash_11111', true, NOW()),
(9, 'New Credential Issued', 'Your Master of Science degree has been issued.', 'CREDENTIAL_ISSUED', 'sample_hash_22222', false, NOW()),
(10, 'Account Security Alert', 'Your account was accessed from a new device.', 'SYSTEM', NULL, false, NOW()),
(11, 'Credential Expiry Notice', 'Your certification will expire in 30 days. Please renew.', 'SYSTEM', 'sample_hash_33333', false, NOW()),
(12, 'Verification Completed', 'Your degree has been successfully verified by TechCorp Inc.', 'VERIFICATION', 'sample_hash_44444', false, NOW());

-- =====================================================
-- 3. SAMPLE AUDIT LOGS DATA
-- =====================================================

INSERT INTO audit_logs (action_type, user_id, details, ip_address, timestamp) VALUES
('CREATE_STUDENT', NULL, 'New student registration - Alex Chen', '192.168.1.200', NOW()),
('LOGIN', 5, 'Successful login attempt from issuer', '192.168.1.201', NOW()),
('ISSUE_CREDENTIAL', 6, 'Credential issued for Engineering degree', '192.168.1.202', NOW()),
('VERIFY_CREDENTIAL', 7, 'Credential verification completed successfully', '192.168.1.203', NOW()),
('UPDATE_PROFILE', 24, 'Profile information updated - Sarah Williams', '192.168.1.204', NOW()),
('LOGIN', 8, 'Admin login from MIT university', '192.168.1.205', NOW()),
('ISSUE_CREDENTIAL', 9, 'Batch credential issuance for Business students', '192.168.1.206', NOW()),
('REVOKE_CREDENTIAL', 10, 'Credential revoked due to academic misconduct', '192.168.1.207', NOW()),
('SHARE_CREDENTIAL', 25, 'Credential shared with employer', '192.168.1.208', NOW()),
('VERIFY_CREDENTIAL', 11, 'Third-party verification request processed', '192.168.1.209', NOW());

-- =====================================================
-- 4. SAMPLE TRANSACTION RECORDS DATA
-- =====================================================

INSERT INTO transaction_records (transaction_hash, block_number, gas_used, gas_price, transaction_type, contract_address, from_address, to_address, value_wei, status, created_at) VALUES
('0xA234567890abcdef1234567890abcdef1234567890abcdef1234567890abcdef', 200, 21000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x1111111111111111111111111111111111111111', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0xB345678901bcdef12345678901bcdef12345678901bcdef12345678901bcdef1', 201, 25000, 20000000000, 'CREDENTIAL_REVOKE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x2222222222222222222222222222222222222222', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0xC456789012cdef123456789012cdef123456789012cdef123456789012cdef12', 202, 22000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x3333333333333333333333333333333333333333', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0xD56789013def1234567890123def1234567890123def1234567890123def123', 203, 23500, 20000000000, 'CREDENTIAL_VERIFY', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x4444444444444444444444444444444444444444', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0xE6789014ef123456789014ef123456789014ef123456789014ef123456789014', 204, 24000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x5555555555555555555555555555555555555555', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0xF789015f123456789015f123456789015f123456789015f123456789015f1234', 205, 26000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x6666666666666666666666666666666666666666', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x189016f123456789016f123456789016f123456789016f123456789016f12345', 206, 27000, 20000000000, 'CREDENTIAL_VERIFY', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x7777777777777777777777777777777777777777', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x289017f123456789017f123456789017f123456789017f123456789017f12346', 207, 28000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x8888888888888888888888888888888888888888', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x389018f123456789018f123456789018f123456789018f123456789018f12347', 208, 29000, 20000000000, 'CREDENTIAL_REVOKE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x9999999999999999999999999999999999999999', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x489019f123456789019f123456789019f123456789019f123456789019f12348', 209, 30000, 20000000000, 'CREDENTIAL_VERIFY', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0xAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW());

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
SELECT 'TRANSACTION_RECORDS', COUNT(*) FROM transaction_records;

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