package com.academic.credentialverification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for student login request
 */
public class StudentLoginRequest {
    
    @NotBlank(message = "Wallet address is required")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "Invalid Ethereum wallet address format")
    private String walletAddress;
    
    @NotBlank(message = "Password is required")
    private String password;
    
    // Default constructor
    public StudentLoginRequest() {}
    
    // Constructor
    public StudentLoginRequest(String walletAddress, String password) {
        this.walletAddress = walletAddress;
        this.password = password;
    }
    
    // Getters and Setters
    public String getWalletAddress() {
        return walletAddress;
    }
    
    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
}