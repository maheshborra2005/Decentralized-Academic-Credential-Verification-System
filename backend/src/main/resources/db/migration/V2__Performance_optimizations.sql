-- Performance Optimization Migration
-- Version 2.0 - Additional indexes and optimizations (MySQL)

-- =====================================================
-- Additional Performance Indexes
-- =====================================================

-- Composite indexes for common query patterns
CREATE INDEX idx_verifications_hash_date 
ON verifications (blockchain_hash, verification_date DESC);

CREATE INDEX idx_audit_logs_user_time 
ON audit_logs (user_id, timestamp DESC);

CREATE INDEX idx_audit_logs_action_time 
ON audit_logs (action_type, timestamp DESC);

-- Indexes for active records (MySQL doesn't support partial indexes like PostgreSQL)
CREATE INDEX idx_share_links_active 
ON share_links (unique_token, is_active);

CREATE INDEX idx_operational_users_active 
ON users_operational (email, is_active);

CREATE INDEX idx_student_credentials_active 
ON student_credentials (login_email, is_active);

-- =====================================================
-- Query Performance Optimizations
-- =====================================================

-- Analyze tables to update statistics (MySQL syntax)
ANALYZE TABLE universities;
ANALYZE TABLE students;
ANALYZE TABLE student_credentials;
ANALYZE TABLE users_operational;
ANALYZE TABLE share_links;
ANALYZE TABLE verifications;
ANALYZE TABLE audit_logs;