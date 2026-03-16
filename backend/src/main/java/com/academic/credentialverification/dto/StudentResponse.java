package com.academic.credentialverification.dto;

import java.time.Instant;

/**
 * Response DTO for student information
 */
public class StudentResponse {
    
    private Long studentId;
    private String walletAddress;
    private String displayName;
    private String primaryEmail;
    private String phoneNo;
    private Instant createdAt;
    private boolean walletConnected;
    
    public StudentResponse() {}
    
    public StudentResponse(Long studentId, String walletAddress, String displayName, 
                          String primaryEmail, String phoneNo, Instant createdAt) {
        this.studentId = studentId;
        this.walletAddress = walletAddress;
        this.displayName = displayName;
        this.primaryEmail = primaryEmail;
        this.phoneNo = phoneNo;
        this.createdAt = createdAt;
        this.walletConnected = walletAddress != null && !walletAddress.isEmpty();
    }
    
    // Getters and Setters
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public String getWalletAddress() {
        return walletAddress;
    }
    
    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
        this.walletConnected = walletAddress != null && !walletAddress.isEmpty();
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public String getPrimaryEmail() {
        return primaryEmail;
    }
    
    public void setPrimaryEmail(String primaryEmail) {
        this.primaryEmail = primaryEmail;
    }
    
    public String getPhoneNo() {
        return phoneNo;
    }
    
    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    public boolean isWalletConnected() {
        return walletConnected;
    }
    
    public void setWalletConnected(boolean walletConnected) {
        this.walletConnected = walletConnected;
    }
}