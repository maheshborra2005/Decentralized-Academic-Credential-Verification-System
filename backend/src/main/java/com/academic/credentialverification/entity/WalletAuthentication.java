package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity for wallet-based authentication
 */
@Entity
@Table(name = "wallet_authentication")
public class WalletAuthentication {
    
    @Id
    @Column(name = "wallet_address", length = 42)
    private String walletAddress;
    
    @Column(name = "nonce", nullable = false)
    private String nonce;
    
    @Column(name = "last_login")
    private Instant lastLogin;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    // Default constructor
    public WalletAuthentication() {}
    
    // Constructor with required fields
    public WalletAuthentication(String walletAddress, String nonce) {
        this.walletAddress = walletAddress;
        this.nonce = nonce;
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
    
    public Instant getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(Instant lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    public Instant getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WalletAuthentication that = (WalletAuthentication) o;
        return Objects.equals(walletAddress, that.walletAddress);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(walletAddress);
    }
    
    @Override
    public String toString() {
        return "WalletAuthentication{" +
                "walletAddress='" + walletAddress + '\'' +
                ", nonce='" + nonce + '\'' +
                ", lastLogin=" + lastLogin +
                ", createdAt=" + createdAt +
                '}';
    }
}