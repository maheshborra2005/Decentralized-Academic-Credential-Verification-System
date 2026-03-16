package com.academic.credentialverification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * DTO for MFA verification request
 */
public class MfaVerificationRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    
    @NotBlank(message = "OTP code is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP must be 6 digits")
    private String otpCode;
    
    private String mfaToken; // Optional: for cases where MFA token is provided
    
    // Default constructor
    public MfaVerificationRequest() {}
    
    // Constructor
    public MfaVerificationRequest(String email, String otpCode) {
        this.email = email;
        this.otpCode = otpCode;
    }
    
    // Getters and Setters
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getOtpCode() {
        return otpCode;
    }
    
    public void setOtpCode(String otpCode) {
        this.otpCode = otpCode;
    }
    
    public String getMfaToken() {
        return mfaToken;
    }
    
    public void setMfaToken(String mfaToken) {
        this.mfaToken = mfaToken;
    }
}