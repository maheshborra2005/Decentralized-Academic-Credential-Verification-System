package com.academic.credentialverification.dto;

/**
 * Response DTO for wallet nonce generation
 */
public class WalletNonceResponse {
    
    private String walletAddress;
    private String nonce;
    private String message;
    private boolean success;
    private String errorMessage;
    
    // Default constructor
    public WalletNonceResponse() {}
    
    // Constructor for success
    public WalletNonceResponse(String walletAddress, String nonce, String message) {
        this.walletAddress = walletAddress;
        this.nonce = nonce;
        this.message = message;
        this.success = true;
    }
    
    // Constructor for error
    public WalletNonceResponse(String errorMessage) {
        this.success = false;
        this.errorMessage = errorMessage;
    }
    
    // Getters and Setters
    public String getWalletAddress() {
        return walletAddress;
    }
    
    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
    }
    
    public String getNonce() {
        return nonce;
    }
    
    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    @Override
    public String toString() {
        return "WalletNonceResponse{" +
                "walletAddress='" + walletAddress + '\'' +
                ", nonce='" + nonce + '\'' +
                ", success=" + success +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}