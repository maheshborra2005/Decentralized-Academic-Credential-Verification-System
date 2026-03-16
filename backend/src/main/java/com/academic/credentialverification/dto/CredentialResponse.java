package com.academic.credentialverification.dto;

import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.entity.CredentialStatus;

import java.time.LocalDate;

/**
 * Response DTO for credential operations
 * Note: blockchainHash is no longer stored in MySQL - verification is done by comparing
 * current data hash with blockchain stored hash retrieved from transaction
 */
public class CredentialResponse {
    
    private Long credentialId;
    private String officialRegId;
    private CredentialData credentialData;
    private LocalDate issueDate;
    private CredentialStatus status;
    private String blockchainTxHash;
    private String message;
    
    public CredentialResponse() {}
    
    public CredentialResponse(Long credentialId, String officialRegId,
                            CredentialData credentialData, LocalDate issueDate, CredentialStatus status,
                            String blockchainTxHash, String message) {
        this.credentialId = credentialId;
        this.officialRegId = officialRegId;
        this.credentialData = credentialData;
        this.issueDate = issueDate;
        this.status = status;
        this.blockchainTxHash = blockchainTxHash;
        this.message = message;
    }
    
    // Legacy constructor for backward compatibility
    @Deprecated
    public CredentialResponse(Long credentialId, String blockchainHash, String officialRegId,
                            CredentialData credentialData, LocalDate issueDate, CredentialStatus status,
                            String blockchainTxHash, String message) {
        this.credentialId = credentialId;
        this.officialRegId = officialRegId;
        this.credentialData = credentialData;
        this.issueDate = issueDate;
        this.status = status;
        this.blockchainTxHash = blockchainTxHash;
        this.message = message;
        // blockchainHash is ignored in new approach
    }
    
    public Long getCredentialId() {
        return credentialId;
    }
    
    public void setCredentialId(Long credentialId) {
        this.credentialId = credentialId;
    }
    
    @Deprecated
    public String getBlockchainHash() {
        // Return null since we no longer store blockchain hash in MySQL
        // Use verification endpoint to get current vs blockchain hash comparison
        return null;
    }
    
    @Deprecated
    public void setBlockchainHash(String blockchainHash) {
        // No-op since we no longer store blockchain hash in MySQL
    }
    
    public String getOfficialRegId() {
        return officialRegId;
    }
    
    public void setOfficialRegId(String officialRegId) {
        this.officialRegId = officialRegId;
    }
    
    public CredentialData getCredentialData() {
        return credentialData;
    }
    
    public void setCredentialData(CredentialData credentialData) {
        this.credentialData = credentialData;
    }
    
    public LocalDate getIssueDate() {
        return issueDate;
    }
    
    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }
    
    public CredentialStatus getStatus() {
        return status;
    }
    
    public void setStatus(CredentialStatus status) {
        this.status = status;
    }
    
    public String getBlockchainTxHash() {
        return blockchainTxHash;
    }
    
    public void setBlockchainTxHash(String blockchainTxHash) {
        this.blockchainTxHash = blockchainTxHash;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}