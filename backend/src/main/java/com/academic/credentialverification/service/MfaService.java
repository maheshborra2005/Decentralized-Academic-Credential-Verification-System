package com.academic.credentialverification.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for handling Multi-Factor Authentication (MFA) operations
 */
@Service
public class MfaService {

    private static final int OTP_LENGTH = 6;
    private static final int OTP_VALIDITY_MINUTES = 5;
    
    // In-memory storage for OTP codes (in production, use Redis or database)
    private final ConcurrentHashMap<String, OtpData> otpStorage = new ConcurrentHashMap<>();
    
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generate a new OTP for the given user
     */
    public String generateOtp(String userEmail) {
        String otp = generateRandomOtp();
        Instant expiryTime = Instant.now().plus(OTP_VALIDITY_MINUTES, ChronoUnit.MINUTES);
        
        otpStorage.put(userEmail, new OtpData(otp, expiryTime));
        
        // In a real implementation, you would send this OTP via email or SMS
        // For now, we'll just return it (for testing purposes)
        return otp;
    }

    /**
     * Validate the provided OTP for the given user
     */
    public boolean validateOtp(String userEmail, String providedOtp) {
        OtpData otpData = otpStorage.get(userEmail);
        
        if (otpData == null) {
            return false;
        }
        
        // Check if OTP has expired
        if (Instant.now().isAfter(otpData.getExpiryTime())) {
            otpStorage.remove(userEmail);
            return false;
        }
        
        // Check if OTP matches
        boolean isValid = otpData.getOtp().equals(providedOtp);
        
        // Remove OTP after validation (one-time use)
        if (isValid) {
            otpStorage.remove(userEmail);
        }
        
        return isValid;
    }

    /**
     * Generate MFA token after successful OTP validation
     */
    public String generateMfaToken(Long userId) {
        // Generate a temporary token that can be used to complete authentication
        // This is a simplified implementation - in production, use proper JWT with short expiry
        return "MFA_" + userId + "_" + System.currentTimeMillis();
    }

    /**
     * Validate MFA token
     */
    public boolean validateMfaToken(String token, Long userId) {
        if (token == null || !token.startsWith("MFA_" + userId + "_")) {
            return false;
        }
        
        try {
            String timestampStr = token.substring(("MFA_" + userId + "_").length());
            long timestamp = Long.parseLong(timestampStr);
            long currentTime = System.currentTimeMillis();
            
            // Token valid for 10 minutes
            return (currentTime - timestamp) < (10 * 60 * 1000);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Clear expired OTPs (cleanup method)
     */
    public void clearExpiredOtps() {
        Instant now = Instant.now();
        otpStorage.entrySet().removeIf(entry -> now.isAfter(entry.getValue().getExpiryTime()));
    }

    private String generateRandomOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(secureRandom.nextInt(10));
        }
        return otp.toString();
    }

    /**
     * Inner class to store OTP data
     */
    private static class OtpData {
        private final String otp;
        private final Instant expiryTime;

        public OtpData(String otp, Instant expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }

        public String getOtp() {
            return otp;
        }

        public Instant getExpiryTime() {
            return expiryTime;
        }
    }
}