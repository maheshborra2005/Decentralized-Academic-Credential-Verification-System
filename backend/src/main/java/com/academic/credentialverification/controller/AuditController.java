package com.academic.credentialverification.controller;

import com.academic.credentialverification.dto.AuditLogFilterRequest;
import com.academic.credentialverification.dto.AuditLogResponse;
import com.academic.credentialverification.dto.AuditLogStatisticsResponse;
import com.academic.credentialverification.entity.AuditLog;
import com.academic.credentialverification.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

/**
 * Controller for audit log management and admin dashboard
 * Provides endpoints for retrieving, filtering, and analyzing audit logs
 */
@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuditController.class);
    
    private final AuditService auditService;
    
    @Autowired
    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }
    
    /**
     * Get all audit logs with pagination
     * @param page Page number (default: 0)
     * @param size Page size (default: 20)
     * @param sortBy Sort field (default: timestamp)
     * @param sortDirection Sort direction (default: desc)
     * @return Page of audit logs
     */
    @GetMapping("/logs")
    public ResponseEntity<Page<AuditLogResponse>> getAllAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_ACCESS", 
                Map.of("endpoint", "/api/audit/logs", "page", page, "size", size), 
                request.getRemoteAddr());
            
            Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<AuditLog> auditLogs = auditService.getAllAuditLogs(pageable);
            Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving audit logs", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get filtered audit logs
     * @param filterRequest Filter criteria
     * @param request HTTP request
     * @return Page of filtered audit logs
     */
    @PostMapping("/logs/filter")
    public ResponseEntity<Page<AuditLogResponse>> getFilteredAuditLogs(
            @RequestBody AuditLogFilterRequest filterRequest,
            HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_FILTER", 
                Map.of("endpoint", "/api/audit/logs/filter", "filters", filterRequest), 
                request.getRemoteAddr());
            
            Sort sort = Sort.by(Sort.Direction.fromString(filterRequest.getSortDirection()), 
                               filterRequest.getSortBy());
            Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getSize(), sort);
            
            Page<AuditLog> auditLogs;
            
            if (filterRequest.getSearchTerm() != null && !filterRequest.getSearchTerm().trim().isEmpty()) {
                auditLogs = auditService.searchAuditLogs(filterRequest.getSearchTerm(), pageable);
            } else {
                auditLogs = auditService.getFilteredAuditLogs(
                    filterRequest.getActionType(),
                    filterRequest.getUserId(),
                    filterRequest.getStartDate(),
                    filterRequest.getEndDate(),
                    pageable
                );
            }
            
            Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error filtering audit logs", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get audit logs by action type
     * @param actionType The action type to filter by
     * @param page Page number
     * @param size Page size
     * @param request HTTP request
     * @return Page of audit logs
     */
    @GetMapping("/logs/action/{actionType}")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByActionType(
            @PathVariable String actionType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_ACTION_FILTER", 
                Map.of("endpoint", "/api/audit/logs/action/" + actionType, "actionType", actionType), 
                request.getRemoteAddr());
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
            Page<AuditLog> auditLogs = auditService.getAuditLogsByActionType(actionType, pageable);
            Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving audit logs by action type: {}", actionType, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get audit logs by user ID
     * @param userId The user ID to filter by
     * @param page Page number
     * @param size Page size
     * @param request HTTP request
     * @return Page of audit logs
     */
    @GetMapping("/logs/user/{userId}")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_USER_FILTER", 
                Map.of("endpoint", "/api/audit/logs/user/" + userId, "targetUserId", userId), 
                request.getRemoteAddr());
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
            Page<AuditLog> auditLogs = auditService.getAuditLogsByUserId(userId, pageable);
            Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving audit logs by user ID: {}", userId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get recent audit logs (last N hours)
     * @param hours Number of hours to look back (default: 24)
     * @param page Page number
     * @param size Page size
     * @param request HTTP request
     * @return Page of recent audit logs
     */
    @GetMapping("/logs/recent")
    public ResponseEntity<Page<AuditLogResponse>> getRecentAuditLogs(
            @RequestParam(defaultValue = "24") int hours,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_RECENT_ACCESS", 
                Map.of("endpoint", "/api/audit/logs/recent", "hours", hours), 
                request.getRemoteAddr());
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
            Page<AuditLog> auditLogs = auditService.getRecentAuditLogs(hours, pageable);
            Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving recent audit logs", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Search audit logs by content
     * @param searchTerm The term to search for
     * @param page Page number
     * @param size Page size
     * @param request HTTP request
     * @return Page of audit logs containing the search term
     */
    @GetMapping("/logs/search")
    public ResponseEntity<Page<AuditLogResponse>> searchAuditLogs(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_SEARCH", 
                Map.of("endpoint", "/api/audit/logs/search", "searchTerm", searchTerm), 
                request.getRemoteAddr());
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
            Page<AuditLog> auditLogs = auditService.searchAuditLogs(searchTerm, pageable);
            Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error searching audit logs with term: {}", searchTerm, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get audit log statistics
     * @param request HTTP request
     * @return Audit log statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<AuditLogStatisticsResponse> getAuditLogStatistics(HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_STATISTICS_ACCESS", 
                Map.of("endpoint", "/api/audit/statistics"), 
                request.getRemoteAddr());
            
            Map<String, Object> stats = auditService.getAuditLogStatistics();
            
            AuditLogStatisticsResponse response = new AuditLogStatisticsResponse(
                (Long) stats.get("totalLogs"),
                (Map<String, Long>) stats.get("actionTypeCounts"),
                (Long) stats.get("recentActivity24h"),
                stats
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving audit log statistics", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get audit logs within a date range
     * @param startDate Start date (ISO format)
     * @param endDate End date (ISO format)
     * @param page Page number
     * @param size Page size
     * @param request HTTP request
     * @return Page of audit logs within the date range
     */
    @GetMapping("/logs/daterange")
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        try {
            // Log the admin access
            auditService.logAction(null, "AUDIT_LOG_DATE_FILTER", 
                Map.of("endpoint", "/api/audit/logs/daterange", "startDate", startDate, "endDate", endDate), 
                request.getRemoteAddr());
            
            Instant start = Instant.parse(startDate);
            Instant end = Instant.parse(endDate);
            
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "timestamp"));
            Page<AuditLog> auditLogs = auditService.getAuditLogsByDateRange(start, end, pageable);
            Page<AuditLogResponse> response = auditLogs.map(this::convertToResponse);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error retrieving audit logs by date range: {} to {}", startDate, endDate, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Convert AuditLog entity to AuditLogResponse DTO
     * @param auditLog The audit log entity
     * @return AuditLogResponse DTO
     */
    private AuditLogResponse convertToResponse(AuditLog auditLog) {
        return new AuditLogResponse(
            auditLog.getLogId(),
            auditLog.getTimestamp(),
            auditLog.getUser() != null ? auditLog.getUser().getUserId() : null,
            auditLog.getUser() != null ? auditLog.getUser().getEmail() : null,
            auditLog.getActionType(),
            auditLog.getDetails(),
            auditLog.getIpAddress()
        );
    }
}