package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Entity representing in-app notifications for students
 */
@Entity
@Table(name = "notifications")
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long notificationId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Column(nullable = false)
    private String subject;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;
    
    @Column(nullable = false)
    private String notificationType; // CREDENTIAL_ISSUED, CREDENTIAL_REVOKED, SYSTEM_MESSAGE
    
    @Column(length = 64)
    private String credentialHash; // Optional reference to specific credential
    
    @Column(nullable = false)
    private Boolean isRead = false;
    
    @CreationTimestamp
    private Instant createdAt;
    
    private Instant readAt;
    
    public Notification() {}
    
    public Notification(Student student, String subject, String message, String notificationType, String credentialHash) {
        this.student = student;
        this.subject = subject;
        this.message = message;
        this.notificationType = notificationType;
        this.credentialHash = credentialHash;
    }
    
    public Long getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public void setStudent(Student student) {
        this.student = student;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getNotificationType() {
        return notificationType;
    }
    
    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }
    
    public String getCredentialHash() {
        return credentialHash;
    }
    
    public void setCredentialHash(String credentialHash) {
        this.credentialHash = credentialHash;
    }
    
    public Boolean getIsRead() {
        return isRead;
    }
    
    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    public Instant getReadAt() {
        return readAt;
    }
    
    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }
}