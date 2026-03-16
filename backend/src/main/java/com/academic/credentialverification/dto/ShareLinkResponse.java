package com.academic.credentialverification.dto;

import java.time.Instant;

/**
 * Response DTO for share link generation
 */
public class ShareLinkResponse {
    
    private String shareUrl;
    private String token;
    private Instant expiresAt;
    private boolean isActive;
    
    public ShareLinkResponse() {}
    
    public ShareLinkResponse(String shareUrl, String token, Instant expiresAt, boolean isActive) {
        this.shareUrl = shareUrl;
        this.token = token;
        this.expiresAt = expiresAt;
        this.isActive = isActive;
    }
    
    // Getters and Setters
    public String getShareUrl() {
        return shareUrl;
    }
    
    public void setShareUrl(String shareUrl) {
        this.shareUrl = shareUrl;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public Instant getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
}