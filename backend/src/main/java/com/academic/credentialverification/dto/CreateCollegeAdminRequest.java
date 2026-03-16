package com.academic.credentialverification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateCollegeAdminRequest {
    
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;
    
    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    private String password;
    
    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must not exceed 100 characters")
    private String fullName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
    
    @NotBlank(message = "Wallet address is required")
    @Pattern(regexp = "^0x[a-fA-F0-9]{40}$", message = "Wallet address must be a valid Ethereum address")
    private String walletAddress;
    
    @NotBlank(message = "Private key is required")
    @Pattern(regexp = "^0x[a-fA-F0-9]{64}$", message = "Private key must be a valid Ethereum private key")
    private String privateKey;
    
    @NotBlank(message = "University short code is required")
    @Size(max = 10, message = "University short code must not exceed 10 characters")
    private String universityShortCode;
    
    // Constructors
    public CreateCollegeAdminRequest() {}
    
    public CreateCollegeAdminRequest(String username, String password, String fullName, 
                                   String email, String walletAddress, String privateKey,
                                   String universityShortCode) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.walletAddress = walletAddress;
        this.privateKey = privateKey;
        this.universityShortCode = universityShortCode;
    }
    
    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getWalletAddress() { return walletAddress; }
    public void setWalletAddress(String walletAddress) { this.walletAddress = walletAddress; }
    
    public String getPrivateKey() { return privateKey; }
    public void setPrivateKey(String privateKey) { this.privateKey = privateKey; }
    
    public String getUniversityShortCode() { return universityShortCode; }
    public void setUniversityShortCode(String universityShortCode) { this.universityShortCode = universityShortCode; }
}