package com.academic.credentialverification.dto;

import jakarta.validation.constraints.NotBlank;

public class AdminLoginRequest {
    
    @NotBlank(message = "Wallet address is required")
    private String walletAddress;
    
    @NotBlank(message = "Password is required")
    private String password;
    
    // Constructors
    public AdminLoginRequest() {}
    
    public AdminLoginRequest(String walletAddress, String password) {
        this.walletAddress = walletAddress;
        this.password = password;
    }
    
    // Getters and Setters
    public String getWalletAddress() { return walletAddress; }
    public void setWalletAddress(String walletAddress) { this.walletAddress = walletAddress; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}