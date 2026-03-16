package com.academic.credentialverification.dto;

import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.entity.CredentialStatus;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Response DTO for credential verification operations
 */
public class VerificationResponse {
    
    private String credentialHash;
    private VerificationStatus status;
    private String message;
    private CredentialData credentialData;
    private LocalDate issueDate;
    private String issuerName;
    private String studentName;
    private Instant verificationTimestamp;
    private String blockchainTxHash;
    private String currentHash;
    private String blockchainHash;
    
    // Default constructor
    public VerificationResponse() {
        this.verificationTimestamp = Instant.now();
    }
    
    // Constructor for detailed verification (with hash comparison)
    public VerificationResponse(String credentialHash, VerificationStatus status, String message,
                              CredentialData credentialData, LocalDate issueDate, String issuerName, 
                              String blockchainTxHash, String currentHash, String blockchainHash) {
        this();
        this.credentialHash = credentialHash;
        this.status = status;
        this.message = message;
        this.credentialData = credentialData;
        this.issueDate = issueDate;
        this.issuerName = issuerName;
        this.studentName = credentialData != null ? credentialData.getStudentName() : null;
        this.blockchainTxHash = blockchainTxHash;
        this.currentHash = currentHash;
        this.blockchainHash = blockchainHash;
    }

    // Constructor for successful verification
    public VerificationResponse(String credentialHash, CredentialData credentialData, 
                              LocalDate issueDate, String issuerName, String blockchainTxHash) {
        this();
        this.credentialHash = credentialHash;
        this.status = VerificationStatus.VERIFIED;
        this.message = "Credential verified successfully";
        this.credentialData = credentialData;
        this.issueDate = issueDate;
        this.issuerName = issuerName;
        this.studentName = credentialData != null ? credentialData.getStudentName() : null;
        this.blockchainTxHash = blockchainTxHash;
    }
    
    // Constructor for failed verification
    public VerificationResponse(String credentialHash, VerificationStatus status, String message) {
        this();
        this.credentialHash = credentialHash;
        this.status = status;
        this.message = message;
    }
    
    // Getters and Setters
    public String getCredentialHash() {
        return credentialHash;
    }
    
    public void setCredentialHash(String credentialHash) {
        this.credentialHash = credentialHash;
    }
    
    public VerificationStatus getStatus() {
        return status;
    }
    
    public void setStatus(VerificationStatus status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public CredentialData getCredentialData() {
        return credentialData;
    }
    
    public void setCredentialData(CredentialData credentialData) {
        this.credentialData = credentialData;
        if (credentialData != null) {
            this.studentName = credentialData.getStudentName();
        }
    }
    
    public LocalDate getIssueDate() {
        return issueDate;
    }
    
    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }
    
    public String getIssuerName() {
        return issuerName;
    }
    
    public void setIssuerName(String issuerName) {
        this.issuerName = issuerName;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public Instant getVerificationTimestamp() {
        return verificationTimestamp;
    }
    
    public void setVerificationTimestamp(Instant verificationTimestamp) {
        this.verificationTimestamp = verificationTimestamp;
    }
    
    public String getBlockchainTxHash() {
        return blockchainTxHash;
    }
    
    public void setBlockchainTxHash(String blockchainTxHash) {
        this.blockchainTxHash = blockchainTxHash;
    }
    
    public String getCurrentHash() {
        return currentHash;
    }
    
    public void setCurrentHash(String currentHash) {
        this.currentHash = currentHash;
    }
    
    public String getBlockchainHash() {
        return blockchainHash;
    }
    
    public void setBlockchainHash(String blockchainHash) {
        this.blockchainHash = blockchainHash;
    }
    
    /**
     * Check if the verification was successful
     */
    public boolean isVerified() {
        return status == VerificationStatus.VERIFIED;
    }
    
    /**
     * Check if the credential was found but is revoked
     */
    public boolean isRevoked() {
        return status == VerificationStatus.REVOKED;
    }
    
    /**
     * Check if the credential was not found
     */
    public boolean isNotFound() {
        return status == VerificationStatus.NOT_FOUND;
    }
    
    @Override
    public String toString() {
        return "VerificationResponse{" +
                "credentialHash='" + credentialHash + '\'' +
                ", status=" + status +
                ", message='" + message + '\'' +
                ", issuerName='" + issuerName + '\'' +
                ", studentName='" + studentName + '\'' +
                ", verificationTimestamp=" + verificationTimestamp +
                '}';
    }
    
    /**
     * Enumeration of possible verification statuses
     */
    public enum VerificationStatus {
        VERIFIED("Credential is valid and verified"),
        REVOKED("Credential has been revoked"),
        NOT_FOUND("Credential not found"),
        INVALID("Credential is invalid"),
        ERROR("Verification error occurred");
        
        private final String description;
        
        VerificationStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}