package com.academic.credentialverification.dto;

import com.academic.credentialverification.entity.CredentialData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for credential issuance - now supports wallet-based identification
 */
public class CredentialRequest {
    
    // Legacy field - kept for backward compatibility
    private Long studentId;
    
    // New primary identifier - wallet address
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "Invalid Ethereum wallet address format")
    private String studentWalletAddress;
    
    @NotBlank(message = "Official registration ID is required")
    private String officialRegId;
    
    @Valid
    @NotNull(message = "Credential data is required")
    private CredentialData credentialData;
    
    public CredentialRequest() {}
    
    // Legacy constructor
    @Deprecated
    public CredentialRequest(Long studentId, String officialRegId, CredentialData credentialData) {
        this.studentId = studentId;
        this.officialRegId = officialRegId;
        this.credentialData = credentialData;
    }
    
    // New wallet-based constructor
    public CredentialRequest(String studentWalletAddress, String officialRegId, CredentialData credentialData) {
        this.studentWalletAddress = studentWalletAddress;
        this.officialRegId = officialRegId;
        this.credentialData = credentialData;
    }
    
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public String getStudentWalletAddress() {
        return studentWalletAddress;
    }
    
    public void setStudentWalletAddress(String studentWalletAddress) {
        this.studentWalletAddress = studentWalletAddress;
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
    
    /**
     * Check if this request uses wallet-based identification
     * @return true if wallet address is provided, false otherwise
     */
    public boolean isWalletBased() {
        return studentWalletAddress != null && !studentWalletAddress.trim().isEmpty();
    }
    
    /**
     * Get the primary identifier (wallet address if available, otherwise student ID)
     * @return The primary identifier as a string
     */
    public String getPrimaryIdentifier() {
        if (isWalletBased()) {
            return studentWalletAddress;
        }
        return studentId != null ? studentId.toString() : null;
    }
    
    @Override
    public String toString() {
        return "CredentialRequest{" +
                "studentId=" + studentId +
                ", studentWalletAddress='" + studentWalletAddress + '\'' +
                ", officialRegId='" + officialRegId + '\'' +
                ", credentialData=" + credentialData +
                '}';
    }
}