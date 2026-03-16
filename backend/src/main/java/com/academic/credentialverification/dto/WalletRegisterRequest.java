package com.academic.credentialverification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for wallet-based student registration
 */
public class WalletRegisterRequest {
    
    @NotBlank(message = "Wallet address is required")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "Invalid Ethereum wallet address format")
    private String walletAddress;
    
    @NotBlank(message = "Display name is required")
    @Size(min = 2, max = 100, message = "Display name must be between 2 and 100 characters")
    private String displayName;
    
    @NotBlank(message = "Primary email is required")
    @Email(message = "Invalid email format")
    private String primaryEmail;
    
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phoneNo;
    
    private Long universityId;
    
    // Default constructor
    public WalletRegisterRequest() {}
    
    // Constructor with required fields
    public WalletRegisterRequest(String walletAddress, String displayName, String primaryEmail) {
        this.walletAddress = walletAddress;
        this.displayName = displayName;
        this.primaryEmail = primaryEmail;
    }
    
    // Getters and Setters
    public String getWalletAddress() {
        return walletAddress;
    }
    
    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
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
    
    public Long getUniversityId() {
        return universityId;
    }
    
    public void setUniversityId(Long universityId) {
        this.universityId = universityId;
    }
    
    @Override
    public String toString() {
        return "WalletRegisterRequest{" +
                "walletAddress='" + walletAddress + '\'' +
                ", displayName='" + displayName + '\'' +
                ", primaryEmail='" + primaryEmail + '\'' +
                ", phoneNo='" + phoneNo + '\'' +
                ", universityId=" + universityId +
                '}';
    }
}