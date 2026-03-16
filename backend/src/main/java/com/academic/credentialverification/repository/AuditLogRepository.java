package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository for audit log operations
 * Provides methods for retrieving and filtering audit logs
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    /**
     * Find audit logs by action type with pagination
     * @param actionType The action type to filter by
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    Page<AuditLog> findByActionTypeOrderByTimestampDesc(String actionType, Pageable pageable);
    
    /**
     * Find audit logs by user ID with pagination
     * @param userId The user ID to filter by
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    @Query("SELECT a FROM AuditLog a WHERE a.user.userId = :userId ORDER BY a.timestamp DESC")
    Page<AuditLog> findByUserIdOrderByTimestampDesc(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * Find audit logs within a date range with pagination
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    Page<AuditLog> findByTimestampBetweenOrderByTimestampDesc(Instant startDate, Instant endDate, Pageable pageable);
    
    /**
     * Find audit logs by action type and date range with pagination
     * @param actionType The action type to filter by
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    Page<AuditLog> findByActionTypeAndTimestampBetweenOrderByTimestampDesc(
            String actionType, Instant startDate, Instant endDate, Pageable pageable);
    
    /**
     * Find audit logs by user and date range with pagination
     * @param userId The user ID to filter by
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    @Query("SELECT a FROM AuditLog a WHERE a.user.userId = :userId AND a.timestamp BETWEEN :startDate AND :endDate ORDER BY a.timestamp DESC")
    Page<AuditLog> findByUserIdAndTimestampBetweenOrderByTimestampDesc(
            @Param("userId") Long userId, @Param("startDate") Instant startDate, 
            @Param("endDate") Instant endDate, Pageable pageable);
    
    /**
     * Find all audit logs with pagination (chronological order)
     * @param pageable Pagination information
     * @return Page of audit logs
     */
    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);
    
    /**
     * Count audit logs by action type
     * @param actionType The action type to count
     * @return Number of audit logs with the specified action type
     */
    long countByActionType(String actionType);
    
    /**
     * Count audit logs by user ID
     * @param userId The user ID to count
     * @return Number of audit logs for the specified user
     */
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.user.userId = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * Find audit logs containing specific details (JSON search)
     * @param searchTerm The term to search for in details JSON
     * @param pageable Pagination information
     * @return Page of audit logs containing the search term
     */
    @Query(value = "SELECT * FROM audit_logs WHERE details::text ILIKE %:searchTerm% ORDER BY timestamp DESC", 
           nativeQuery = true)
    Page<AuditLog> findByDetailsContaining(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    /**
     * Find recent audit logs (last N hours)
     * @param hoursAgo Number of hours to look back
     * @param pageable Pagination information
     * @return Page of recent audit logs
     */
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp >= :cutoffTime ORDER BY a.timestamp DESC")
    Page<AuditLog> findRecentLogs(@Param("cutoffTime") Instant cutoffTime, Pageable pageable);
}