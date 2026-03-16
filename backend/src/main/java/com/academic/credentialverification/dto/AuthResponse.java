package com.academic.credentialverification.dto;

/**
 * DTO for authentication response
 */
public class AuthResponse {
    
    private String token;
    private String userType; // "STUDENT" or "OPERATIONAL"
    private String role; // For operational users: "ADMIN", "ISSUER", "VERIFIER"
    private String email;
    private Long userId;
    private String message;
    private boolean requiresMfa;
    
    // Default constructor
    public AuthResponse() {}
    
    // Constructor for successful authentication
    public AuthResponse(String token, String userType, String role, String email, Long userId) {
        this.token = token;
        this.userType = userType;
        this.role = role;
        this.email = email;
        this.userId = userId;
        this.message = "Authentication successful";
        this.requiresMfa = false;
    }
    
    // Constructor for MFA required
    public AuthResponse(String message, boolean requiresMfa) {
        this.message = message;
        this.requiresMfa = requiresMfa;
    }
    
    // Constructor for error messages
    public AuthResponse(String message) {
        this.message = message;
        this.requiresMfa = false;
    }
    
    // Getters and Setters
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isRequiresMfa() {
        return requiresMfa;
    }
    
    public void setRequiresMfa(boolean requiresMfa) {
        this.requiresMfa = requiresMfa;
    }
}