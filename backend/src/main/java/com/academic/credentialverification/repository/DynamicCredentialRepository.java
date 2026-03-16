package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.Credential;
import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.entity.CredentialStatus;
import com.academic.credentialverification.entity.Student;
import com.academic.credentialverification.service.DynamicTableService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for dynamic credential tables
 * Handles CRUD operations for university-specific credential tables
 */
@Repository
public class DynamicCredentialRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(DynamicCredentialRepository.class);
    
    private final JdbcTemplate jdbcTemplate;
    private final DynamicTableService dynamicTableService;
    private final StudentRepository studentRepository;
    private final ObjectMapper objectMapper;
    private final boolean isH2Database;
    
    @Autowired
    public DynamicCredentialRepository(JdbcTemplate jdbcTemplate, 
                                     DynamicTableService dynamicTableService,
                                     StudentRepository studentRepository,
                                     ObjectMapper objectMapper,
                                     @Value("${spring.datasource.url:}") String datasourceUrl) {
        this.jdbcTemplate = jdbcTemplate;
        this.dynamicTableService = dynamicTableService;
        this.studentRepository = studentRepository;
        this.objectMapper = objectMapper;
        this.isH2Database = datasourceUrl.contains("h2");
    }
    
    /**
     * Save a credential to the appropriate university table
     * @param credential The credential to save
     * @param universityShortCode The university's short code
     * @return The saved credential with generated ID
     */
    public Credential save(Credential credential, String universityShortCode) {
        String tableName = dynamicTableService.ensureCredentialTable(universityShortCode);
        
        String insertSql = String.format("""
            INSERT INTO %s (student_wallet_address, credential_data, 
                           issue_date, status, blockchain_tx_hash, from_address, to_address, revoked_tx_hash)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """, tableName);
        
        try {
            String credentialDataJson = objectMapper.writeValueAsString(credential.getCredentialData());
            
            KeyHolder keyHolder = new GeneratedKeyHolder();
            
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(insertSql, new String[]{"credential_id"});
                ps.setString(1, credential.getStudent().getWalletAddress());
                ps.setString(2, credentialDataJson);
                ps.setDate(3, Date.valueOf(credential.getIssueDate()));
                ps.setString(4, credential.getStatus().name());
                ps.setString(5, credential.getBlockchainTxHash());
                ps.setString(6, credential.getFromAddress());
                ps.setString(7, credential.getToAddress());
                ps.setString(8, credential.getRevokedTxHash());
                return ps;
            }, keyHolder);
            
            // Set the generated ID
            Number generatedId = keyHolder.getKey();
            if (generatedId != null) {
                credential.setCredentialId(generatedId.longValue());
            }
            
            logger.debug("Saved credential with ID {} to table {}", credential.getCredentialId(), tableName);
            return credential;
            
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize credential data for credential: {}", credential.getCredentialId(), e);
            throw new RuntimeException("Failed to serialize credential data", e);
        } catch (Exception e) {
            logger.error("Failed to save credential to table {}: {}", tableName, credential.getCredentialId(), e);
            throw new RuntimeException("Failed to save credential", e);
        }
    }
    
    /**
     * Find a credential by its official registration ID (now stored in credential_data JSON)
     * @param officialRegId The official registration ID
     * @param universityShortCode The university's short code
     * @return Optional containing the credential if found
     */
    public Optional<Credential> findByOfficialRegId(String officialRegId, String universityShortCode) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            return Optional.empty();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        String selectSql = String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s WHERE JSON_EXTRACT(credential_data, '$.officialRegId') = ?
            ORDER BY created_at DESC
            LIMIT 1
            """, tableName);
        
        try {
            List<Credential> credentials = jdbcTemplate.query(selectSql, new CredentialRowMapper(), officialRegId);
            if (credentials.isEmpty()) {
                return Optional.empty();
            }
            
            // If there are multiple credentials with the same official_reg_id, return the most recent one
            if (credentials.size() > 1) {
                logger.warn("Found {} credentials with official_reg_id {} in table {}. Returning the most recent one.", 
                           credentials.size(), officialRegId, tableName);
            }
            
            return Optional.of(credentials.get(0));
            
        } catch (Exception e) {
            logger.error("Error finding credential by official reg ID {} in table {}", officialRegId, tableName, e);
            throw new RuntimeException("Error finding credential by official reg ID", e);
        }
    }

    /**
     * Find a credential by its blockchain hash (deprecated - for backward compatibility)
     * @param hash The blockchain hash
     * @param universityShortCode The university's short code
     * @return Optional containing the credential if found
     */
    @Deprecated
    public Optional<Credential> findByHash(String hash, String universityShortCode) {
        // This method is deprecated since we no longer store blockchain_hash in MySQL
        // It's kept for backward compatibility but will always return empty
        logger.warn("findByHash is deprecated - blockchain hash is no longer stored in MySQL");
        return Optional.empty();
    }
    
    /**
     * Find all credentials for a student by wallet address
     * @param studentWalletAddress The student's wallet address
     * @param universityShortCode The university's short code
     * @return List of credentials for the student
     */
    public List<Credential> findByStudentWallet(String studentWalletAddress, String universityShortCode) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            return List.of();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        String selectSql = String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s WHERE student_wallet_address = ?
            ORDER BY created_at DESC
            """, tableName);
        
        try {
            return jdbcTemplate.query(selectSql, new CredentialRowMapper(), studentWalletAddress);
        } catch (Exception e) {
            logger.error("Error finding credentials for student wallet {} in table {}", studentWalletAddress, tableName, e);
            throw new RuntimeException("Error finding credentials for student wallet", e);
        }
    }
    
    /**
     * Update credential status (deprecated - blockchain hash no longer stored)
     * @param hash The blockchain hash
     * @param status The new status
     * @param universityShortCode The university's short code
     * @param revokedTxHash The revocation transaction hash (optional)
     */
    @Deprecated
    public void updateCredentialStatus(String hash, CredentialStatus status, String universityShortCode, String revokedTxHash) {
        logger.warn("updateCredentialStatus by hash is deprecated - blockchain hash is no longer stored in MySQL");
        throw new UnsupportedOperationException("Credential status update by hash is no longer supported. Use credential ID instead.");
    }

    /**
     * Update credential status by credential ID
     * @param credentialId The credential ID
     * @param status The new status
     * @param universityShortCode The university's short code
     * @param revokedTxHash The revocation transaction hash (optional)
     */
    public void updateCredentialStatusById(Long credentialId, CredentialStatus status, String universityShortCode, String revokedTxHash) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            throw new IllegalArgumentException("Credential table does not exist for university: " + universityShortCode);
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        String updateSql = String.format("""
            UPDATE %s SET status = ?, revoked_tx_hash = ? WHERE credential_id = ?
            """, tableName);
        
        try {
            int rowsUpdated = jdbcTemplate.update(updateSql, status.name(), revokedTxHash, credentialId);
            if (rowsUpdated == 0) {
                throw new IllegalArgumentException("No credential found with ID: " + credentialId);
            }
            logger.debug("Updated credential status to {} for ID {} in table {}", status, credentialId, tableName);
        } catch (Exception e) {
            logger.error("Error updating credential status for ID {} in table {}", credentialId, tableName, e);
            throw new RuntimeException("Error updating credential status", e);
        }
    }
    
    /**
     * Check if a credential exists by hash (deprecated)
     * @param hash The blockchain hash
     * @param universityShortCode The university's short code
     * @return true if credential exists, false otherwise
     */
    @Deprecated
    public boolean existsByHash(String hash, String universityShortCode) {
        logger.warn("existsByHash is deprecated - blockchain hash is no longer stored in MySQL");
        return false;
    }
    
    /**
     * Find all credentials for a student by wallet address across all university tables
     * @param studentWalletAddress The student's wallet address
     * @return List of all credentials for the student
     */
    public List<Credential> findAllCredentialsByStudentId(String studentWalletAddress) {
        List<String> universityTables = dynamicTableService.getAllCredentialTables();
        List<Credential> allCredentials = new java.util.ArrayList<>();
        
        for (String tableName : universityTables) {
            String selectSql = String.format("""
                SELECT credential_id, student_wallet_address,
                       credential_data, issue_date, status, blockchain_tx_hash, 
                       from_address, to_address, revoked_tx_hash, created_at
                FROM %s WHERE student_wallet_address = ?
                ORDER BY created_at DESC
                """, tableName);
            
            try {
                List<Credential> credentials = jdbcTemplate.query(selectSql, new CredentialRowMapper(), studentWalletAddress);
                allCredentials.addAll(credentials);
            } catch (Exception e) {
                logger.error("Error finding credentials for student wallet {} in table {}", studentWalletAddress, tableName, e);
                // Continue with other tables even if one fails
            }
        }
        
        // Sort by creation date descending
        allCredentials.sort((c1, c2) -> c2.getCreatedAt().compareTo(c1.getCreatedAt()));
        return allCredentials;
    }
    
    /**
     * Find all credentials for a student by wallet address across all university tables
     * @param studentWalletAddress The student's wallet address
     * @return List of all credentials for the student
     */
    public List<Credential> findAllCredentialsByWalletAddress(String studentWalletAddress) {
        List<String> universityTables = dynamicTableService.getAllCredentialTables();
        List<Credential> allCredentials = new java.util.ArrayList<>();
        
        for (String tableName : universityTables) {
            String selectSql = String.format("""
                SELECT credential_id, student_wallet_address,
                       credential_data, issue_date, status, blockchain_tx_hash, 
                       from_address, to_address, revoked_tx_hash, created_at
                FROM %s WHERE student_wallet_address = ?
                ORDER BY created_at DESC
                """, tableName);
            
            try {
                List<Credential> credentials = jdbcTemplate.query(selectSql, new CredentialRowMapper(), studentWalletAddress);
                allCredentials.addAll(credentials);
                logger.debug("Found {} credentials for wallet {} in table {}", credentials.size(), studentWalletAddress, tableName);
            } catch (Exception e) {
                logger.error("Error finding credentials for wallet {} in table {}", studentWalletAddress, tableName, e);
                // Continue with other tables even if one fails
            }
        }
        
        // Sort by creation date descending
        allCredentials.sort((c1, c2) -> c2.getCreatedAt().compareTo(c1.getCreatedAt()));
        logger.info("Found total {} credentials for wallet address {}", allCredentials.size(), studentWalletAddress);
        return allCredentials;
    }
    
    /**
     * Find a credential by ID and student wallet address across all university tables
     * @param credentialId The credential ID
     * @param studentWalletAddress The student wallet address
     * @return Optional containing the credential if found and belongs to the student
     */
    public Optional<Credential> findCredentialByIdAndStudentWallet(Long credentialId, String studentWalletAddress) {
        List<String> universityTables = dynamicTableService.getAllCredentialTables();
        
        for (String tableName : universityTables) {
            String selectSql = String.format("""
                SELECT credential_id, student_wallet_address,
                       credential_data, issue_date, status, blockchain_tx_hash, 
                       from_address, to_address, revoked_tx_hash, created_at
                FROM %s WHERE credential_id = ? AND student_wallet_address = ?
                """, tableName);
            
            try {
                Credential credential = jdbcTemplate.queryForObject(selectSql, new CredentialRowMapper(), credentialId, studentWalletAddress);
                if (credential != null) {
                    return Optional.of(credential);
                }
            } catch (EmptyResultDataAccessException e) {
                // Continue searching in other tables
            } catch (Exception e) {
                logger.error("Error finding credential {} for student wallet {} in table {}", credentialId, studentWalletAddress, tableName, e);
                // Continue with other tables even if one fails
            }
        }
        
        return Optional.empty();
    }

    /**
     * Find a credential by ID within a specific university table
     * @param credentialId The credential ID
     * @param universityShortCode The university's short code
     * @return Optional containing the credential if found
     */
    public Optional<Credential> findByIdAndUniversity(Long credentialId, String universityShortCode) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            return Optional.empty();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        String selectSql = String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s WHERE credential_id = ?
            """, tableName);
        
        try {
            Credential credential = jdbcTemplate.queryForObject(selectSql, new CredentialRowMapper(), credentialId);
            return Optional.ofNullable(credential);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            logger.error("Error finding credential by ID {} in table {}", credentialId, tableName, e);
            throw new RuntimeException("Error finding credential by ID", e);
        }
    }

    /**
     * Delete a credential by hash (deprecated - for testing purposes)
     * @param hash The blockchain hash
     * @param universityShortCode The university's short code
     * @return true if deleted, false if not found
     */
    @Deprecated
    public boolean deleteByHash(String hash, String universityShortCode) {
        logger.warn("deleteByHash is deprecated - blockchain hash is no longer stored in MySQL");
        return false;
    }
    
    /**
     * Check if a table has the old structure with student_id column
     * @param tableName The table name to check
     * @return true if table has student_id column, false if it has student_wallet_address
     */
    private boolean tableHasStudentIdColumn(String tableName) {
        try {
            String checkColumnSql = """
                SELECT COUNT(*) FROM information_schema.columns 
                WHERE table_schema = DATABASE() 
                AND table_name = ? 
                AND column_name = 'student_id'
                """;
            
            Integer count = jdbcTemplate.queryForObject(checkColumnSql, Integer.class, tableName);
            return count != null && count > 0;
            
        } catch (Exception e) {
            logger.warn("Error checking table structure for {}, assuming old structure", tableName, e);
            return true; // Default to old structure for safety
        }
    }
    private class CredentialRowMapper implements RowMapper<Credential> {
        // Cache for student objects to avoid repeated database queries
        private final java.util.Map<String, Student> studentCache = new java.util.HashMap<>();
        
        @Override
        public Credential mapRow(ResultSet rs, int rowNum) throws SQLException {
            Credential credential = new Credential();
            
            credential.setCredentialId(rs.getLong("credential_id"));
            credential.setIssueDate(rs.getDate("issue_date").toLocalDate());
            credential.setStatus(CredentialStatus.valueOf(rs.getString("status")));
            credential.setBlockchainTxHash(rs.getString("blockchain_tx_hash"));
            credential.setFromAddress(rs.getString("from_address"));
            credential.setToAddress(rs.getString("to_address"));
            credential.setRevokedTxHash(rs.getString("revoked_tx_hash"));
            credential.setCreatedAt(rs.getTimestamp("created_at").toInstant());
            
            // Get student with caching to avoid N+1 query problem
            String studentWalletAddress = rs.getString("student_wallet_address");
            Student student = studentCache.get(studentWalletAddress);
            
            if (student == null) {
                student = studentRepository.findByWalletAddress(studentWalletAddress)
                    .orElse(null);
                
                if (student == null) {
                    // Create a minimal student object if not found in global table
                    student = new Student();
                    student.setWalletAddress(studentWalletAddress);
                    student.setStudentName("Unknown Student"); // Will be overridden by credential data
                }
                
                studentCache.put(studentWalletAddress, student);
            }
            
            credential.setStudent(student);
            
            // Parse credential data JSON
            String credentialDataJson = rs.getString("credential_data");
            try {
                CredentialData credentialData = objectMapper.readValue(credentialDataJson, CredentialData.class);
                credential.setCredentialData(credentialData);
            } catch (JsonProcessingException e) {
                logger.error("Failed to parse credential data JSON for credential ID: {}", credential.getCredentialId(), e);
                throw new RuntimeException("Failed to parse credential data", e);
            }
            
            return credential;
        }
    }
    
    /**
     * Find a credential by its blockchain transaction hash within a specific university table
     * @param blockchainTxHash The blockchain transaction hash
     * @param universityShortCode The university's short code
     * @return Optional containing the credential if found
     */
    public Optional<Credential> findByBlockchainTxHash(String blockchainTxHash, String universityShortCode) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            return Optional.empty();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        String selectSql = String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s WHERE blockchain_tx_hash = ?
            """, tableName);
        
        try {
            Credential credential = jdbcTemplate.queryForObject(selectSql, new CredentialRowMapper(), blockchainTxHash);
            return Optional.ofNullable(credential);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            logger.error("Error finding credential by blockchain tx hash {} in table {}", blockchainTxHash, tableName, e);
            throw new RuntimeException("Error finding credential by blockchain tx hash", e);
        }
    }

    /**
     * Find recent credentials for a university with limit
     * @param universityShortCode The university's short code
     * @param limit Maximum number of credentials to return
     * @return List of recent credentials ordered by creation date descending
     */
    public List<Credential> findRecentCredentials(String universityShortCode, int limit) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        String selectSql = String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s ORDER BY created_at DESC LIMIT ?
            """, tableName);
        
        try {
            List<Credential> credentials = jdbcTemplate.query(selectSql, new CredentialRowMapper(), limit);
            logger.info("Found {} recent credentials for university {} (limit: {})", credentials.size(), universityShortCode, limit);
            return credentials;
        } catch (Exception e) {
            logger.error("Error retrieving recent credentials for university {}", universityShortCode, e);
            return List.of();
        }
    }

    /**
     * Find credentials with date filtering
     * @param universityShortCode The university's short code
     * @param startDate Start date filter (optional)
     * @param endDate End date filter (optional)
     * @param limit Maximum number of credentials to return
     * @return List of credentials matching the date filter
     */
    public List<Credential> findCredentialsWithDateFilter(String universityShortCode, LocalDate startDate, LocalDate endDate, int limit) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append(String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s WHERE 1=1
            """, tableName));
        
        List<Object> params = new java.util.ArrayList<>();
        
        if (startDate != null) {
            sqlBuilder.append(" AND issue_date >= ?");
            params.add(Date.valueOf(startDate));
        }
        
        if (endDate != null) {
            sqlBuilder.append(" AND issue_date <= ?");
            params.add(Date.valueOf(endDate));
        }
        
        sqlBuilder.append(" ORDER BY created_at DESC LIMIT ?");
        params.add(limit);
        
        try {
            List<Credential> credentials = jdbcTemplate.query(sqlBuilder.toString(), new CredentialRowMapper(), params.toArray());
            logger.info("Found {} credentials for university {} with date filter from {} to {} (limit: {})", 
                       credentials.size(), universityShortCode, startDate, endDate, limit);
            return credentials;
        } catch (Exception e) {
            logger.error("Error retrieving credentials with date filter for university {}", universityShortCode, e);
            return List.of();
        }
    }

    /**
     * Search credentials with text query and optional date filtering
     * @param universityShortCode The university's short code
     * @param searchQuery The text to search for
     * @param startDate Start date filter (optional)
     * @param endDate End date filter (optional)
     * @param limit Maximum number of credentials to return
     * @return List of credentials matching the search and date filters
     */
    public List<Credential> searchCredentialsWithDateFilter(String universityShortCode, String searchQuery, 
                                                          LocalDate startDate, LocalDate endDate, int limit) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append(String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s WHERE (
                JSON_EXTRACT(credential_data, '$.officialRegId') LIKE ? OR
                student_wallet_address LIKE ? OR
                JSON_EXTRACT(credential_data, '$.studentName') LIKE ? OR
                JSON_EXTRACT(credential_data, '$.studentID') LIKE ? OR
                JSON_EXTRACT(credential_data, '$.degreeProgram') LIKE ? OR
                JSON_EXTRACT(credential_data, '$.specialization') LIKE ?
            )
            """, tableName));
        
        List<Object> params = new java.util.ArrayList<>();
        String searchPattern = "%" + searchQuery + "%";
        
        // Add search parameters (6 times for the 6 LIKE conditions)
        for (int i = 0; i < 6; i++) {
            params.add(searchPattern);
        }
        
        if (startDate != null) {
            sqlBuilder.append(" AND issue_date >= ?");
            params.add(Date.valueOf(startDate));
        }
        
        if (endDate != null) {
            sqlBuilder.append(" AND issue_date <= ?");
            params.add(Date.valueOf(endDate));
        }
        
        sqlBuilder.append(" ORDER BY created_at DESC LIMIT ?");
        params.add(limit);
        
        try {
            List<Credential> credentials = jdbcTemplate.query(sqlBuilder.toString(), new CredentialRowMapper(), params.toArray());
            logger.info("Found {} credentials for university {} with search '{}' and date filter from {} to {} (limit: {})", 
                       credentials.size(), universityShortCode, searchQuery, startDate, endDate, limit);
            return credentials;
        } catch (Exception e) {
            logger.error("Error searching credentials for university {} with query '{}'", universityShortCode, searchQuery, e);
            return List.of();
        }
    }

    /**
     * Find all credentials from a specific university table
     * @param universityShortCode The university's short code
     * @return List of all credentials from the university table
     */
    public List<Credential> findAllByUniversity(String universityShortCode) {
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of();
        }
        
        String tableName = dynamicTableService.generateTableName(universityShortCode);
        String selectSql = String.format("""
            SELECT credential_id, student_wallet_address,
                   credential_data, issue_date, status, blockchain_tx_hash, 
                   from_address, to_address, revoked_tx_hash, created_at
            FROM %s ORDER BY created_at DESC
            """, tableName);
        
        try {
            List<Credential> credentials = jdbcTemplate.query(selectSql, new CredentialRowMapper());
            logger.info("Found {} credentials for university {}", credentials.size(), universityShortCode);
            return credentials;
        } catch (Exception e) {
            logger.error("Error retrieving all credentials for university {}", universityShortCode, e);
            return List.of();
        }
    }
}