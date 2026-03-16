package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity representing shareable verification links for credentials
 * Updated to support credential_id instead of blockchain_hash for new verification approach
 */
@Entity
@Table(name = "share_links")
public class ShareLink {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "link_id")
    private Long linkId;
    
    @Deprecated
    @Column(name = "blockchain_hash", length = 64)
    private String blockchainHash;
    
    @Column(name = "credential_id")
    private Long credentialId;
    
    @Column(name = "unique_token", unique = true, nullable = false, length = 32)
    private String uniqueToken;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "expires_at")
    private Instant expiresAt;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    // Default constructor
    public ShareLink() {}
    
    // New constructor with credential ID
    public ShareLink(Long credentialId, String uniqueToken) {
        this.credentialId = credentialId;
        this.uniqueToken = uniqueToken;
    }
    
    // Legacy constructor with blockchain hash (deprecated)
    @Deprecated
    public ShareLink(String blockchainHash, String uniqueToken) {
        this.blockchainHash = blockchainHash;
        this.uniqueToken = uniqueToken;
    }
    
    // Getters and Setters
    public Long getLinkId() {
        return linkId;
    }
    
    public void setLinkId(Long linkId) {
        this.linkId = linkId;
    }
    
    @Deprecated
    public String getBlockchainHash() {
        return blockchainHash;
    }
    
    @Deprecated
    public void setBlockchainHash(String blockchainHash) {
        this.blockchainHash = blockchainHash;
    }
    
    public Long getCredentialId() {
        return credentialId;
    }
    
    public void setCredentialId(Long credentialId) {
        this.credentialId = credentialId;
    }
    
    public String getUniqueToken() {
        return uniqueToken;
    }
    
    public void setUniqueToken(String uniqueToken) {
        this.uniqueToken = uniqueToken;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Instant getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Check if the share link is currently valid (active and not expired)
     */
    public boolean isValid() {
        if (!isActive) {
            return false;
        }
        if (expiresAt != null && Instant.now().isAfter(expiresAt)) {
            return false;
        }
        return true;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ShareLink shareLink = (ShareLink) o;
        return Objects.equals(linkId, shareLink.linkId) &&
               Objects.equals(uniqueToken, shareLink.uniqueToken);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(linkId, uniqueToken);
    }
    
    @Override
    public String toString() {
        return "ShareLink{" +
                "linkId=" + linkId +
                ", blockchainHash='" + blockchainHash + '\'' +
                ", uniqueToken='" + uniqueToken + '\'' +
                ", isActive=" + isActive +
                ", expiresAt=" + expiresAt +
                ", createdAt=" + createdAt +
                '}';
    }
}