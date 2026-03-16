-- Sample Data for Academic Credential Verification System
-- This script adds comprehensive test data for all tables

USE blockchain_db;

-- =====================================================
-- 1. UNIVERSITIES DATA
-- =====================================================

INSERT INTO universities (name, short_code, country, address, issuer_wallet_address, created_at) VALUES
('Massachusetts Institute of Technology', 'MIT', 'USA', '77 Massachusetts Ave, Cambridge, MA 02139', '0x1111111111111111111111111111111111111111', NOW()),
('Stanford University', 'STAN', 'USA', '450 Serra Mall, Stanford, CA 94305', '0x2222222222222222222222222222222222222222', NOW()),
('University of Oxford', 'OXF', 'UK', 'Wellington Square, Oxford OX1 2JD', '0x3333333333333333333333333333333333333333', NOW()),
('Indian Institute of Technology Delhi', 'IITD', 'India', 'Hauz Khas, New Delhi, Delhi 110016', '0x4444444444444444444444444444444444444444', NOW()),
('University of Toronto', 'UOT', 'Canada', '27 King\'s College Cir, Toronto, ON M5S 1A1', '0x5555555555555555555555555555555555555555', NOW()),
('National University of Singapore', 'NUS', 'Singapore', '21 Lower Kent Ridge Rd, Singapore 119077', '0x6666666666666666666666666666666666666666', NOW()),
('ETH Zurich', 'ETHZ', 'Switzerland', 'Rämistrasse 101, 8092 Zürich', '0x7777777777777777777777777777777777777777', NOW()),
('University of Melbourne', 'UMEL', 'Australia', 'Parkville VIC 3010, Australia', '0x8888888888888888888888888888888888888888', NOW());

-- =====================================================
-- 2. STUDENTS DATA
-- =====================================================

INSERT INTO students (display_name, primary_email, phone_no, wallet_address, created_at) VALUES
-- Computer Science Students
('Alice Johnson', 'alice.johnson@mit.edu', '+1-617-555-0101', '0xA111111111111111111111111111111111111111', NOW()),
('Bob Smith', 'bob.smith@stanford.edu', '+1-650-555-0102', '0xB222222222222222222222222222222222222222', NOW()),
('Charlie Brown', 'charlie.brown@oxford.ac.uk', '+44-1865-555-0103', '0xC333333333333333333333333333333333333333', NOW()),
('Diana Prince', 'diana.prince@iitd.ac.in', '+91-11-555-0104', '0xD444444444444444444444444444444444444444', NOW()),
('Edward Wilson', 'edward.wilson@utoronto.ca', '+1-416-555-0105', '0xE555555555555555555555555555555555555555', NOW()),

-- Engineering Students
('Fiona Chen', 'fiona.chen@nus.edu.sg', '+65-6555-0106', '0xF666666666666666666666666666666666666666', NOW()),
('George Miller', 'george.miller@ethz.ch', '+41-44-555-0107', '0x1777777777777777777777777777777777777777', NOW()),
('Hannah Davis', 'hannah.davis@unimelb.edu.au', '+61-3-555-0108', '0x2888888888888888888888888888888888888888', NOW()),
('Ivan Rodriguez', 'ivan.rodriguez@techuniversity.edu', '+1-555-555-0109', '0x3999999999999999999999999999999999999999', NOW()),
('Julia Kim', 'julia.kim@mit.edu', '+1-617-555-0110', '0x4AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA', NOW()),

-- Business Students
('Kevin Lee', 'kevin.lee@stanford.edu', '+1-650-555-0111', '0x5BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB', NOW()),
('Laura Martinez', 'laura.martinez@oxford.ac.uk', '+44-1865-555-0112', '0x6CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC', NOW()),
('Michael Thompson', 'michael.thompson@iitd.ac.in', '+91-11-555-0113', '0x7DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD', NOW()),
('Nina Patel', 'nina.patel@utoronto.ca', '+1-416-555-0114', '0x8EEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEEE', NOW()),
('Oscar Garcia', 'oscar.garcia@nus.edu.sg', '+65-6555-0115', '0x9FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF', NOW()),

-- Science Students
('Paula White', 'paula.white@ethz.ch', '+41-44-555-0116', '0xA010101010101010101010101010101010101010', NOW()),
('Quinn Taylor', 'quinn.taylor@unimelb.edu.au', '+61-3-555-0117', '0xB020202020202020202020202020202020202020', NOW()),
('Rachel Green', 'rachel.green@techuniversity.edu', '+1-555-555-0118', '0xC030303030303030303030303030303030303030', NOW()),
('Samuel Jackson', 'samuel.jackson@mit.edu', '+1-617-555-0119', '0xD040404040404040404040404040404040404040', NOW()),
('Tina Turner', 'tina.turner@stanford.edu', '+1-650-555-0120', '0xE050505050505050505050505050505050505050', NOW());

-- =====================================================
-- 3. OPERATIONAL USERS DATA
-- =====================================================

-- Get university IDs for reference
SET @mit_id = (SELECT university_id FROM universities WHERE short_code = 'MIT');
SET @stan_id = (SELECT university_id FROM universities WHERE short_code = 'STAN');
SET @oxf_id = (SELECT university_id FROM universities WHERE short_code = 'OXF');
SET @iitd_id = (SELECT university_id FROM universities WHERE short_code = 'IITD');
SET @uot_id = (SELECT university_id FROM universities WHERE short_code = 'UOT');
SET @nus_id = (SELECT university_id FROM universities WHERE short_code = 'NUS');
SET @ethz_id = (SELECT university_id FROM universities WHERE short_code = 'ETHZ');
SET @umel_id = (SELECT university_id FROM universities WHERE short_code = 'UMEL');

INSERT INTO users_operational (email, password_hash, role, university_id, is_active, is_mfa_enabled, created_at) VALUES
-- MIT Users (password: MIT123!)
('admin@mit.edu', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @mit_id, true, false, NOW()),
('issuer@mit.edu', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @mit_id, true, false, NOW()),
('verifier@mit.edu', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @mit_id, true, false, NOW()),

-- Stanford Users (password: STAN123!)
('admin@stanford.edu', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @stan_id, true, false, NOW()),
('issuer@stanford.edu', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @stan_id, true, false, NOW()),
('verifier@stanford.edu', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @stan_id, true, false, NOW()),

-- Oxford Users (password: OXF123!)
('admin@oxford.ac.uk', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @oxf_id, true, false, NOW()),
('issuer@oxford.ac.uk', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @oxf_id, true, false, NOW()),
('verifier@oxford.ac.uk', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @oxf_id, true, false, NOW()),

-- IIT Delhi Users (password: IITD123!)
('admin@iitd.ac.in', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @iitd_id, true, false, NOW()),
('issuer@iitd.ac.in', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @iitd_id, true, false, NOW()),
('verifier@iitd.ac.in', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @iitd_id, true, false, NOW()),

-- University of Toronto Users (password: UOT123!)
('admin@utoronto.ca', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @uot_id, true, false, NOW()),
('issuer@utoronto.ca', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @uot_id, true, false, NOW()),
('verifier@utoronto.ca', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @uot_id, true, false, NOW()),

-- NUS Users (password: NUS123!)
('admin@nus.edu.sg', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @nus_id, true, false, NOW()),
('issuer@nus.edu.sg', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @nus_id, true, false, NOW()),
('verifier@nus.edu.sg', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @nus_id, true, false, NOW()),

-- ETH Zurich Users (password: ETHZ123!)
('admin@ethz.ch', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @ethz_id, true, false, NOW()),
('issuer@ethz.ch', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @ethz_id, true, false, NOW()),
('verifier@ethz.ch', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @ethz_id, true, false, NOW()),

-- University of Melbourne Users (password: UMEL123!)
('admin@unimelb.edu.au', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ADMIN', @umel_id, true, false, NOW()),
('issuer@unimelb.edu.au', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'ISSUER', @umel_id, true, false, NOW()),
('verifier@unimelb.edu.au', '$2a$10$N.zmdr9k7uOCQb97.AnqJOFcqvz8CS3y.l8VPiO4.OfVc2RjvtIJG', 'VERIFIER', @umel_id, true, false, NOW());

-- =====================================================
-- 4. SAMPLE NOTIFICATIONS DATA
-- =====================================================

INSERT INTO notifications (student_id, subject, message, notification_type, credential_hash, is_read, created_at) VALUES
(3, 'Welcome to the System', 'Your student account has been created successfully.', 'SYSTEM', NULL, false, NOW()),
(4, 'Credential Verification Request', 'A verifier has requested to verify your Computer Science degree.', 'VERIFICATION', NULL, false, NOW()),
(5, 'New Credential Available', 'Your Bachelor of Engineering degree has been issued and is now available.', 'CREDENTIAL_ISSUED', 'sample_hash_12345', false, NOW()),
(6, 'Profile Update Required', 'Please update your contact information in your profile.', 'SYSTEM', NULL, true, NOW()),
(7, 'Credential Shared', 'You have successfully shared your credential with XYZ Company.', 'CREDENTIAL_SHARED', 'sample_hash_67890', true, NOW());

-- =====================================================
-- 5. SAMPLE AUDIT LOGS DATA
-- =====================================================

INSERT INTO audit_logs (action, entity_type, entity_id, user_id, user_type, details, ip_address, user_agent, created_at) VALUES
('CREATE', 'STUDENT', '3', NULL, 'STUDENT', 'Student registration completed', '192.168.1.100', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', NOW()),
('LOGIN', 'USER', '5', 5, 'OPERATIONAL', 'Successful login attempt', '192.168.1.101', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)', NOW()),
('ISSUE_CREDENTIAL', 'CREDENTIAL', '1', 6, 'OPERATIONAL', 'Credential issued for Computer Science degree', '192.168.1.102', 'Mozilla/5.0 (X11; Linux x86_64)', NOW()),
('VERIFY_CREDENTIAL', 'VERIFICATION', '1', 7, 'OPERATIONAL', 'Credential verification completed', '192.168.1.103', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)', NOW()),
('UPDATE', 'STUDENT', '4', 4, 'STUDENT', 'Profile information updated', '192.168.1.104', 'Mozilla/5.0 (iPhone; CPU iPhone OS 14_7_1)', NOW());

-- =====================================================
-- 6. SAMPLE TRANSACTION RECORDS DATA
-- =====================================================

INSERT INTO transaction_records (transaction_hash, block_number, gas_used, gas_price, transaction_type, contract_address, from_address, to_address, value_wei, status, created_at) VALUES
('0x1234567890abcdef1234567890abcdef1234567890abcdef1234567890abcdef', 100, 21000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x2345678901bcdef12345678901bcdef12345678901bcdef12345678901bcdef1', 101, 25000, 20000000000, 'CREDENTIAL_REVOKE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x58a53457fa235f94fDaBFDA17e8e022AC839c490', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x3456789012cdef123456789012cdef123456789012cdef123456789012cdef12', 102, 22000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0xcb2680461c8dcFD3D9086f7bB1D01978561C1b35', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x456789013def1234567890123def1234567890123def1234567890123def123', 103, 23500, 20000000000, 'CREDENTIAL_VERIFY', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x1234567890123456789012345678901234567890', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW()),
('0x56789014ef123456789014ef123456789014ef123456789014ef123456789014', 104, 24000, 20000000000, 'CREDENTIAL_ISSUE', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', '0x2345678901234567890123456789012345678901', '0x71ECFe393B59DDcA89d1ec9c5fF510Fa2dBC30C4', 0, 'SUCCESS', NOW());

-- Display summary of inserted data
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

-- Show university distribution
SELECT 'UNIVERSITY DISTRIBUTION' as Info;
SELECT name, short_code, country FROM universities ORDER BY short_code;

-- Show student distribution by email domain
SELECT 'STUDENT EMAIL DOMAINS' as Info;
SELECT 
    SUBSTRING_INDEX(primary_email, '@', -1) as email_domain,
    COUNT(*) as student_count
FROM students 
GROUP BY SUBSTRING_INDEX(primary_email, '@', -1)
ORDER BY student_count DESC;