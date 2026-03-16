package com.academic.credentialverification.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.util.Map;

/**
 * Response DTO for audit log information
 */
public class AuditLogResponse {
    
    private Long logId;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant timestamp;
    
    private Long userId;
    private String userEmail;
    private String actionType;
    private Map<String, Object> details;
    private String ipAddress;
    
    // Default constructor
    public AuditLogResponse() {}
    
    // Constructor with all fields
    public AuditLogResponse(Long logId, Instant timestamp, Long userId, String userEmail, 
                           String actionType, Map<String, Object> details, String ipAddress) {
        this.logId = logId;
        this.timestamp = timestamp;
        this.userId = userId;
        this.userEmail = userEmail;
        this.actionType = actionType;
        this.details = details;
        this.ipAddress = ipAddress;
    }
    
    // Getters and Setters
    public Long getLogId() {
        return logId;
    }
    
    public void setLogId(Long logId) {
        this.logId = logId;
    }
    
    public Instant getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getUserEmail() {
        return userEmail;
    }
    
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
    
    public String getActionType() {
        return actionType;
    }
    
    public void setActionType(String actionType) {
        this.actionType = actionType;
    }
    
    public Map<String, Object> getDetails() {
        return details;
    }
    
    public void setDetails(Map<String, Object> details) {
        this.details = details;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}