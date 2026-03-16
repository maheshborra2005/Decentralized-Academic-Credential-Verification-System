package com.academic.credentialverification.dto;

import java.util.Map;

/**
 * Response DTO for audit log statistics
 */
public class AuditLogStatisticsResponse {
    
    private Long totalLogs;
    private Map<String, Long> actionTypeCounts;
    private Long recentActivity24h;
    private Map<String, Object> additionalStats;
    
    // Default constructor
    public AuditLogStatisticsResponse() {}
    
    // Constructor with main fields
    public AuditLogStatisticsResponse(Long totalLogs, Map<String, Long> actionTypeCounts, 
                                     Long recentActivity24h, Map<String, Object> additionalStats) {
        this.totalLogs = totalLogs;
        this.actionTypeCounts = actionTypeCounts;
        this.recentActivity24h = recentActivity24h;
        this.additionalStats = additionalStats;
    }
    
    // Getters and Setters
    public Long getTotalLogs() {
        return totalLogs;
    }
    
    public void setTotalLogs(Long totalLogs) {
        this.totalLogs = totalLogs;
    }
    
    public Map<String, Long> getActionTypeCounts() {
        return actionTypeCounts;
    }
    
    public void setActionTypeCounts(Map<String, Long> actionTypeCounts) {
        this.actionTypeCounts = actionTypeCounts;
    }
    
    public Long getRecentActivity24h() {
        return recentActivity24h;
    }
    
    public void setRecentActivity24h(Long recentActivity24h) {
        this.recentActivity24h = recentActivity24h;
    }
    
    public Map<String, Object> getAdditionalStats() {
        return additionalStats;
    }
    
    public void setAdditionalStats(Map<String, Object> additionalStats) {
        this.additionalStats = additionalStats;
    }
}