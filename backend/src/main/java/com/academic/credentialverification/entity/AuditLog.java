package com.academic.credentialverification.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * Entity representing audit logs for comprehensive system activity tracking
 */
@Entity
@Table(name = "audit_logs")
public class AuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;
    
    @CreationTimestamp
    @Column(name = "timestamp")
    private Instant timestamp;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private OperationalUser user;
    
    @Column(name = "action_type", nullable = false, length = 100)
    private String actionType;
    
    @Type(JsonType.class)
    @Column(name = "details", nullable = false, columnDefinition = "TEXT")
    private Map<String, Object> details;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    // Default constructor
    public AuditLog() {}
    
    // Constructor with required fields
    public AuditLog(String actionType, Map<String, Object> details) {
        this.actionType = actionType;
        this.details = details;
    }
    
    // Constructor with user
    public AuditLog(OperationalUser user, String actionType, Map<String, Object> details, String ipAddress) {
        this.user = user;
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
    
    public OperationalUser getUser() {
        return user;
    }
    
    public void setUser(OperationalUser user) {
        this.user = user;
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AuditLog auditLog = (AuditLog) o;
        return Objects.equals(logId, auditLog.logId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(logId);
    }
    
    @Override
    public String toString() {
        return "AuditLog{" +
                "logId=" + logId +
                ", timestamp=" + timestamp +
                ", actionType='" + actionType + '\'' +
                ", ipAddress=" + ipAddress +
                '}';
    }
}