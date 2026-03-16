package com.academic.credentialverification.dto;

/**
 * Request DTO for sending notifications
 */
public class NotificationRequest {
    
    private Long studentId;
    private String email;
    private String subject;
    private String message;
    private String notificationType; // EMAIL, IN_APP, BOTH
    private String credentialHash;
    
    public NotificationRequest() {}
    
    public NotificationRequest(Long studentId, String email, String subject, String message, 
                             String notificationType, String credentialHash) {
        this.studentId = studentId;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.notificationType = notificationType;
        this.credentialHash = credentialHash;
    }
    
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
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
}