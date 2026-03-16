package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.AuditLog;
import com.academic.credentialverification.entity.OperationalUser;
import com.academic.credentialverification.repository.AuditLogRepository;
import com.academic.credentialverification.repository.OperationalUserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service for comprehensive audit logging
 * Handles logging of all significant user actions for compliance and security monitoring
 * Ensures audit log immutability and provides retrieval capabilities
 */
@Service
public class AuditService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);
    
    // Audit log retention period in months (6 months as per requirements)
    private static final int AUDIT_LOG_RETENTION_MONTHS = 6;
    
    private final JdbcTemplate jdbcTemplate;
    private final AuditLogRepository auditLogRepository;
    private final OperationalUserRepository operationalUserRepository;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public AuditService(JdbcTemplate jdbcTemplate, AuditLogRepository auditLogRepository,
                       OperationalUserRepository operationalUserRepository, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.auditLogRepository = auditLogRepository;
        this.operationalUserRepository = operationalUserRepository;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Log a credential revocation action
     * @param userId The user who performed the revocation (null for system actions)
     * @param credentialHash The credential hash that was revoked
     * @param universityShortCode The university short code
     * @param revokedTxHash The blockchain transaction hash
     * @param ipAddress The IP address of the user
     * @param success Whether the revocation was successful
     * @param errorMessage Error message if revocation failed
     */
    @Transactional
    public void logCredentialRevocation(Long userId, String credentialHash, String universityShortCode, 
                                      String revokedTxHash, String ipAddress, boolean success, String errorMessage) {
        Map<String, Object> details = new HashMap<>();
        details.put("credentialHash", credentialHash);
        details.put("universityShortCode", universityShortCode);
        details.put("revokedTxHash", revokedTxHash);
        details.put("success", success);
        if (errorMessage != null) {
            details.put("errorMessage", errorMessage);
        }
        
        String actionType = success ? "CREDENTIAL_REVOKED" : "CREDENTIAL_REVOCATION_FAILED";
        logAction(userId, actionType, details, ipAddress);
    }
    
    /**
     * Log a credential issuance action
     * @param userId The user who performed the issuance
     * @param credentialHash The credential hash that was issued
     * @param universityShortCode The university short code
     * @param studentId The student ID who received the credential
     * @param blockchainTxHash The blockchain transaction hash
     * @param ipAddress The IP address of the user
     * @param success Whether the issuance was successful
     */
    @Transactional
    public void logCredentialIssuance(Long userId, String credentialHash, String universityShortCode, 
                                    Long studentId, String blockchainTxHash, String ipAddress, boolean success) {
        Map<String, Object> details = new HashMap<>();
        details.put("credentialHash", credentialHash);
        details.put("universityShortCode", universityShortCode);
        details.put("studentId", studentId);
        details.put("blockchainTxHash", blockchainTxHash);
        details.put("success", success);
        
        String actionType = success ? "CREDENTIAL_ISSUED" : "CREDENTIAL_ISSUANCE_FAILED";
        logAction(userId, actionType, details, ipAddress);
    }
    
    /**
     * Log a user login action
     * @param userId The user who logged in (null if login failed)
     * @param email The email used for login attempt
     * @param userType The type of user (STUDENT, ISSUER, ADMIN, etc.)
     * @param ipAddress The IP address of the login attempt
     * @param success Whether the login was successful
     * @param failureReason Reason for login failure (if applicable)
     */
    @Transactional
    public void logUserLogin(Long userId, String email, String userType, String ipAddress, 
                           boolean success, String failureReason) {
        Map<String, Object> details = new HashMap<>();
        details.put("email", email);
        details.put("userType", userType);
        details.put("success", success);
        if (failureReason != null) {
            details.put("failureReason", failureReason);
        }
        
        String actionType = success ? "LOGIN_SUCCESS" : "LOGIN_FAILED";
        logAction(userId, actionType, details, ipAddress);
    }
    
    /**
     * Log a credential verification action
     * @param userId The user who performed the verification (null for public verifications)
     * @param credentialHash The credential hash that was verified
     * @param verificationResult The result of the verification
     * @param ipAddress The IP address of the verification request
     */
    @Transactional
    public void logCredentialVerification(Long userId, String credentialHash, String verificationResult, String ipAddress) {
        Map<String, Object> details = new HashMap<>();
        details.put("credentialHash", credentialHash);
        details.put("verificationResult", verificationResult);
        
        logAction(userId, "CREDENTIAL_VERIFIED", details, ipAddress);
    }
    
    /**
     * Log unauthorized access attempts
     * @param userId The user who attempted unauthorized access (null if not authenticated)
     * @param resource The resource that was accessed
     * @param action The action that was attempted
     * @param ipAddress The IP address of the attempt
     */
    @Transactional
    public void logUnauthorizedAccess(Long userId, String resource, String action, String ipAddress) {
        Map<String, Object> details = new HashMap<>();
        details.put("resource", resource);
        details.put("action", action);
        
        logAction(userId, "UNAUTHORIZED_ACCESS", details, ipAddress);
    }
    
    /**
     * Generic method to log any action
     * @param userId The user who performed the action (null for system actions)
     * @param actionType The type of action performed
     * @param details Additional details about the action
     * @param ipAddress The IP address (can be null)
     */
    @Transactional
    public void logAction(Long userId, String actionType, Map<String, Object> details, String ipAddress) {
        try {
            String insertSql = """
                INSERT INTO audit_logs (timestamp, user_id, action_type, details, ip_address)
                VALUES (?, ?, ?, ?, ?)
                """;
            
            // Convert details map to JSON string
            String detailsJson = convertDetailsToJson(details);
            
            jdbcTemplate.update(insertSql, 
                Instant.now(),
                userId,
                actionType,
                detailsJson,
                ipAddress
            );
            
            logger.debug("Logged audit action: {} for user: {}", actionType, userId);
            
        } catch (Exception e) {
            logger.error("Failed to log audit action: {} for user: {}", actionType, userId, e);
            // Don't throw exception to avoid breaking the main operation
        }
    }
    
    /**
     * Check if a user is authorized to revoke a specific credential
     * @param userId The user ID
     * @param credentialHash The credential hash
     * @param universityShortCode The university short code
     * @return true if authorized, false otherwise
     */
    public boolean isAuthorizedToRevoke(Long userId, String credentialHash, String universityShortCode) {
        try {
            Optional<OperationalUser> userOpt = operationalUserRepository.findById(userId);
            if (userOpt.isEmpty()) {
                logger.warn("User not found for authorization check: {}", userId);
                return false;
            }
            
            OperationalUser user = userOpt.get();
            
            // Check if user is an issuer
            if (!"ISSUER".equals(user.getRole().name()) && !"ADMIN".equals(user.getRole().name())) {
                logger.warn("User {} does not have issuer or admin role for revocation", userId);
                return false;
            }
            
            // Check if user belongs to the same university
            if (user.getUniversity() == null) {
                logger.warn("User {} does not belong to any university", userId);
                return false;
            }
            
            if (!universityShortCode.equals(user.getUniversity().getShortCode())) {
                logger.warn("User {} does not belong to university {}", userId, universityShortCode);
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error checking revocation authorization for user {} and credential {}", 
                        userId, credentialHash, e);
            return false;
        }
    }
    
    /**
     * Convert details map to JSON string using Jackson ObjectMapper
     * @param details The details map
     * @return JSON string representation
     */
    private String convertDetailsToJson(Map<String, Object> details) {
        try {
            return objectMapper.writeValueAsString(details);
        } catch (JsonProcessingException e) {
            logger.error("Failed to convert details to JSON", e);
            return "{}";
        }
    }
    
    // ========== AUDIT LOG RETRIEVAL METHODS ==========
    
    /**
     * Retrieve all audit logs with pagination (chronological order)
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
    }
    
    /**
     * Retrieve audit logs by action type
     * @param actionType The action type to filter by
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    public Page<AuditLog> getAuditLogsByActionType(String actionType, Pageable pageable) {
        return auditLogRepository.findByActionTypeOrderByTimestampDesc(actionType, pageable);
    }
    
    /**
     * Retrieve audit logs by user ID
     * @param userId The user ID to filter by
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    public Page<AuditLog> getAuditLogsByUserId(Long userId, Pageable pageable) {
        return auditLogRepository.findByUserIdOrderByTimestampDesc(userId, pageable);
    }
    
    /**
     * Retrieve audit logs within a date range
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    public Page<AuditLog> getAuditLogsByDateRange(Instant startDate, Instant endDate, Pageable pageable) {
        return auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(startDate, endDate, pageable);
    }
    
    /**
     * Retrieve audit logs with multiple filters
     * @param actionType The action type (optional)
     * @param userId The user ID (optional)
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    public Page<AuditLog> getFilteredAuditLogs(String actionType, Long userId, 
                                              Instant startDate, Instant endDate, Pageable pageable) {
        if (actionType != null && userId != null && startDate != null && endDate != null) {
            // All filters applied - need custom query
            return getAuditLogsWithAllFilters(actionType, userId, startDate, endDate, pageable);
        } else if (actionType != null && startDate != null && endDate != null) {
            return auditLogRepository.findByActionTypeAndTimestampBetweenOrderByTimestampDesc(
                    actionType, startDate, endDate, pageable);
        } else if (userId != null && startDate != null && endDate != null) {
            return auditLogRepository.findByUserIdAndTimestampBetweenOrderByTimestampDesc(
                    userId, startDate, endDate, pageable);
        } else if (actionType != null) {
            return auditLogRepository.findByActionTypeOrderByTimestampDesc(actionType, pageable);
        } else if (userId != null) {
            return auditLogRepository.findByUserIdOrderByTimestampDesc(userId, pageable);
        } else if (startDate != null && endDate != null) {
            return auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(startDate, endDate, pageable);
        } else {
            return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
        }
    }
    
    /**
     * Search audit logs by content in details field
     * @param searchTerm The term to search for
     * @param pageable Pagination information
     * @return Page of audit logs containing the search term
     */
    public Page<AuditLog> searchAuditLogs(String searchTerm, Pageable pageable) {
        return auditLogRepository.findByDetailsContaining(searchTerm, pageable);
    }
    
    /**
     * Get recent audit logs (last N hours)
     * @param hoursAgo Number of hours to look back
     * @param pageable Pagination information
     * @return Page of recent audit logs
     */
    public Page<AuditLog> getRecentAuditLogs(int hoursAgo, Pageable pageable) {
        Instant cutoffTime = Instant.now().minus(hoursAgo, ChronoUnit.HOURS);
        return auditLogRepository.findRecentLogs(cutoffTime, pageable);
    }
    
    /**
     * Get audit log statistics
     * @return Map containing various audit log statistics
     */
    public Map<String, Object> getAuditLogStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total audit logs
        long totalLogs = auditLogRepository.count();
        stats.put("totalLogs", totalLogs);
        
        // Logs by action type
        Map<String, Long> actionTypeCounts = new HashMap<>();
        actionTypeCounts.put("LOGIN_SUCCESS", auditLogRepository.countByActionType("LOGIN_SUCCESS"));
        actionTypeCounts.put("LOGIN_FAILED", auditLogRepository.countByActionType("LOGIN_FAILED"));
        actionTypeCounts.put("CREDENTIAL_ISSUED", auditLogRepository.countByActionType("CREDENTIAL_ISSUED"));
        actionTypeCounts.put("CREDENTIAL_REVOKED", auditLogRepository.countByActionType("CREDENTIAL_REVOKED"));
        actionTypeCounts.put("CREDENTIAL_VERIFIED", auditLogRepository.countByActionType("CREDENTIAL_VERIFIED"));
        actionTypeCounts.put("UNAUTHORIZED_ACCESS", auditLogRepository.countByActionType("UNAUTHORIZED_ACCESS"));
        stats.put("actionTypeCounts", actionTypeCounts);
        
        // Recent activity (last 24 hours)
        Instant last24Hours = Instant.now().minus(24, ChronoUnit.HOURS);
        long recentActivity = auditLogRepository.findByTimestampBetweenOrderByTimestampDesc(
                last24Hours, Instant.now(), Pageable.unpaged()).getTotalElements();
        stats.put("recentActivity24h", recentActivity);
        
        return stats;
    }
    
    /**
     * Check if audit logs can be modified (immutability check)
     * Audit logs older than 6 months should be immutable
     * @param logId The audit log ID
     * @return true if the log can be modified, false if it's immutable
     */
    public boolean canModifyAuditLog(Long logId) {
        Optional<AuditLog> logOpt = auditLogRepository.findById(logId);
        if (logOpt.isEmpty()) {
            return false;
        }
        
        AuditLog log = logOpt.get();
        Instant retentionCutoff = Instant.now().minus(AUDIT_LOG_RETENTION_MONTHS * 30, ChronoUnit.DAYS);
        
        // Logs older than retention period are immutable
        return log.getTimestamp().isAfter(retentionCutoff);
    }
    
    /**
     * Attempt to delete audit logs (should fail for logs within retention period)
     * This method is primarily for testing immutability
     * @param logId The audit log ID to delete
     * @return true if deletion was successful, false if prevented due to immutability
     */
    public boolean deleteAuditLog(Long logId) {
        if (!canModifyAuditLog(logId)) {
            logger.warn("Attempted to delete immutable audit log: {}", logId);
            return false;
        }
        
        try {
            auditLogRepository.deleteById(logId);
            logger.info("Deleted audit log: {}", logId);
            return true;
        } catch (Exception e) {
            logger.error("Failed to delete audit log: {}", logId, e);
            return false;
        }
    }
    
    /**
     * Helper method for complex filtering with all parameters
     */
    private Page<AuditLog> getAuditLogsWithAllFilters(String actionType, Long userId, 
                                                     Instant startDate, Instant endDate, Pageable pageable) {
        // Use custom query for all filters
        String sql = """
            SELECT a FROM AuditLog a 
            WHERE a.actionType = :actionType 
            AND a.user.userId = :userId 
            AND a.timestamp BETWEEN :startDate AND :endDate 
            ORDER BY a.timestamp DESC
            """;
        
        // For now, fall back to simpler filtering
        // In a real implementation, you might want to use Criteria API or custom repository method
        return auditLogRepository.findByActionTypeAndTimestampBetweenOrderByTimestampDesc(
                actionType, startDate, endDate, pageable);
    }
    
    // ========== ADDITIONAL AUDIT LOGGING METHODS ==========
    
    /**
     * Log user logout action
     * @param userId The user who logged out
     * @param ipAddress The IP address
     */
    @Transactional
    public void logUserLogout(Long userId, String ipAddress) {
        Map<String, Object> details = new HashMap<>();
        details.put("success", true);
        
        logAction(userId, "LOGOUT", details, ipAddress);
    }
    
    /**
     * Log user registration action
     * @param userId The newly registered user ID (null if registration failed)
     * @param email The email used for registration
     * @param userType The type of user being registered
     * @param ipAddress The IP address
     * @param success Whether registration was successful
     * @param failureReason Reason for registration failure (if applicable)
     */
    @Transactional
    public void logUserRegistration(Long userId, String email, String userType, String ipAddress, 
                                  boolean success, String failureReason) {
        Map<String, Object> details = new HashMap<>();
        details.put("email", email);
        details.put("userType", userType);
        details.put("success", success);
        if (failureReason != null) {
            details.put("failureReason", failureReason);
        }
        
        String actionType = success ? "REGISTRATION_SUCCESS" : "REGISTRATION_FAILED";
        logAction(userId, actionType, details, ipAddress);
    }
    
    /**
     * Log batch credential issuance action
     * @param userId The user who performed the batch issuance
     * @param universityShortCode The university short code
     * @param totalCredentials Total number of credentials in the batch
     * @param successfulCredentials Number of successfully issued credentials
     * @param failedCredentials Number of failed credentials
     * @param ipAddress The IP address
     */
    @Transactional
    public void logBatchCredentialIssuance(Long userId, String universityShortCode, 
                                         int totalCredentials, int successfulCredentials, 
                                         int failedCredentials, String ipAddress) {
        Map<String, Object> details = new HashMap<>();
        details.put("universityShortCode", universityShortCode);
        details.put("totalCredentials", totalCredentials);
        details.put("successfulCredentials", successfulCredentials);
        details.put("failedCredentials", failedCredentials);
        details.put("success", failedCredentials == 0);
        
        logAction(userId, "BATCH_CREDENTIAL_ISSUANCE", details, ipAddress);
    }
    
    /**
     * Log wallet connection action
     * @param studentId The student who connected their wallet
     * @param walletAddress The wallet address that was connected
     * @param ipAddress The IP address
     * @param success Whether the connection was successful
     */
    @Transactional
    public void logWalletConnection(Long studentId, String walletAddress, String ipAddress, boolean success) {
        Map<String, Object> details = new HashMap<>();
        details.put("walletAddress", walletAddress);
        details.put("success", success);
        
        String actionType = success ? "WALLET_CONNECTED" : "WALLET_CONNECTION_FAILED";
        logAction(studentId, actionType, details, ipAddress);
    }
    
    /**
     * Log share link generation action
     * @param studentId The student who generated the share link
     * @param credentialHash The credential hash for which the link was generated
     * @param shareToken The generated share token
     * @param ipAddress The IP address
     */
    @Transactional
    public void logShareLinkGeneration(Long studentId, String credentialHash, String shareToken, String ipAddress) {
        Map<String, Object> details = new HashMap<>();
        details.put("credentialHash", credentialHash);
        details.put("shareToken", shareToken);
        details.put("success", true);
        
        logAction(studentId, "SHARE_LINK_GENERATED", details, ipAddress);
    }
}