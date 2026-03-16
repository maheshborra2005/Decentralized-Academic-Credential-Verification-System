package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.University;
import com.academic.credentialverification.repository.UniversityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing dynamic credential tables per university
 * Each university gets its own credential table based on their short_code
 */
@Service
public class DynamicTableService {
    
    private static final Logger logger = LoggerFactory.getLogger(DynamicTableService.class);
    
    private static final String TABLE_PREFIX = "credentials_";
    
    // MySQL version (production) - simplified structure without official_reg_id column
    private static final String CREATE_TABLE_SQL_MYSQL = """
        CREATE TABLE IF NOT EXISTS %s (
            credential_id BIGINT AUTO_INCREMENT PRIMARY KEY,
            student_wallet_address VARCHAR(42) NOT NULL,
            credential_data JSON NOT NULL,
            issue_date DATE NOT NULL,
            status VARCHAR(50) NOT NULL DEFAULT 'ISSUED',
            blockchain_tx_hash VARCHAR(66) NOT NULL,
            revoked_tx_hash VARCHAR(66),
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            from_address VARCHAR(42),
            to_address VARCHAR(42),
            
            INDEX idx_blockchain_tx_hash (blockchain_tx_hash),
            INDEX idx_student_wallet (student_wallet_address),
            INDEX idx_from_address (from_address),
            INDEX idx_to_address (to_address)
        )
        """;
    
    // MySQL table existence check
    private static final String CHECK_TABLE_EXISTS_MYSQL = """
        SELECT EXISTS (
            SELECT 1 FROM information_schema.tables 
            WHERE table_schema = DATABASE() 
            AND table_name = ?
        )
        """;
    
    private final JdbcTemplate jdbcTemplate;
    private final UniversityRepository universityRepository;
    
    // Cache to track which tables have been created to avoid redundant operations
    private final Set<String> createdTables = ConcurrentHashMap.newKeySet();
    
    @Autowired
    public DynamicTableService(JdbcTemplate jdbcTemplate, 
                              UniversityRepository universityRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.universityRepository = universityRepository;
    }
    
    /**
     * Generate table name based on university short code
     * @param universityShortCode The university's short code
     * @return The table name (e.g., "credentials_GTU")
     */
    public String generateTableName(String universityShortCode) {
        if (universityShortCode == null || universityShortCode.trim().isEmpty()) {
            throw new IllegalArgumentException("University short code cannot be null or empty");
        }
        
        // Sanitize the short code to ensure it's safe for SQL table names
        String sanitized = universityShortCode.trim().toUpperCase().replaceAll("[^A-Z0-9_]", "_");
        return TABLE_PREFIX + sanitized;
    }
    
    /**
     * Create credential table for a university if it doesn't exist
     * @param universityShortCode The university's short code
     * @return The created table name
     */
    @Transactional
    public String createCredentialTableForUniversity(String universityShortCode) {
        // Validate that the university exists
        University university = universityRepository.findByShortCode(universityShortCode)
            .orElseThrow(() -> new IllegalArgumentException("University not found with short code: " + universityShortCode));
        
        String tableName = generateTableName(universityShortCode);
        
        // Check if we've already created this table in this session
        if (createdTables.contains(tableName)) {
            logger.debug("Table {} already created in this session", tableName);
            return tableName;
        }
        
        try {
            // Create the table using MySQL-specific SQL (includes indexes)
            String createTableQuery = String.format(CREATE_TABLE_SQL_MYSQL, tableName);
            jdbcTemplate.execute(createTableQuery);
            logger.info("Created credential table with indexes: {}", tableName);
            
            // Mark as created
            createdTables.add(tableName);
            
            return tableName;
            
        } catch (Exception e) {
            logger.error("Failed to create credential table for university: {}", universityShortCode, e);
            throw new RuntimeException("Failed to create credential table for university: " + universityShortCode, e);
        }
    }
    
    /**
     * Check if a credential table exists for the given university
     * @param universityShortCode The university's short code
     * @return true if the table exists, false otherwise
     */
    public boolean tableExists(String universityShortCode) {
        String tableName = generateTableName(universityShortCode);
        
        // Check cache first
        if (createdTables.contains(tableName)) {
            return true;
        }
        
        try {
            // Use MySQL-specific table existence check
            Boolean exists = jdbcTemplate.queryForObject(CHECK_TABLE_EXISTS_MYSQL, Boolean.class, tableName);
            boolean tableExists = exists != null && exists;
            if (tableExists) {
                createdTables.add(tableName);
            }
            return tableExists;
            
        } catch (Exception e) {
            logger.error("Error checking if table exists: {}", tableName, e);
            return false;
        }
    }
    
    /**
     * Ensure credential table exists for university, creating it if necessary
     * @param universityShortCode The university's short code
     * @return The table name
     */
    public String ensureCredentialTable(String universityShortCode) {
        if (!tableExists(universityShortCode)) {
            return createCredentialTableForUniversity(universityShortCode);
        }
        return generateTableName(universityShortCode);
    }
    
    /**
     * Get all credential table names that exist in the database
     * @return List of all credential table names
     */
    public java.util.List<String> getAllCredentialTables() {
        try {
            String query = """
                SELECT table_name FROM information_schema.tables 
                WHERE table_schema = DATABASE() 
                AND table_name LIKE 'credentials_%'
                """;
            
            return jdbcTemplate.queryForList(query, String.class);
            
        } catch (Exception e) {
            logger.error("Error getting all credential tables", e);
            return java.util.List.of();
        }
    }

    /**
     * Get all created table names (for testing/debugging purposes)
     * @return Set of created table names
     */
    public Set<String> getCreatedTables() {
        return Set.copyOf(createdTables);
    }
    
    /**
     * Clear the created tables cache (for testing purposes)
     */
    public void clearCache() {
        createdTables.clear();
    }
}