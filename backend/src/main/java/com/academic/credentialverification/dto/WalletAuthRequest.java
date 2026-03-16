package com.academic.credentialverification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for wallet-based authentication
 */
public class WalletAuthRequest {
    
    @NotBlank(message = "Wallet address is required")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "Invalid Ethereum wallet address format")
    private String walletAddress;
    
    @NotBlank(message = "Signature is required")
    @Pattern(regexp = "^0x[a-fA-F0-9]{130}$", message = "Invalid signature format")
    private String signature;
    
    @NotBlank(message = "Message is required")
    private String message;
    
    // Default constructor
    public WalletAuthRequest() {}
    
    // Constructor with required fields
    public WalletAuthRequest(String walletAddress, String signature, String message) {
        this.walletAddress = walletAddress;
        this.signature = signature;
        this.message = message;
    }
    
    // Getters and Setters
    public String getWalletAddress() {
        return walletAddress;
    }
    
    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
    }
    
    public String getSignature() {
        return signature;
    }
    
    public void setSignature(String signature) {
        this.signature = signature;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    @Override
    public String toString() {
        return "WalletAuthRequest{" +
                "walletAddress='" + walletAddress + '\'' +
                ", signature='[REDACTED]'" +
                ", message='" + message + '\'' +
                '}';
    }
}