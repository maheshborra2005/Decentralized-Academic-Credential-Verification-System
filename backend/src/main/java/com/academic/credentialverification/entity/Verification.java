package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity representing verification attempts for audit purposes
 */
@Entity
@Table(name = "verifications")
public class Verification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "verification_id")
    private Long verificationId;
    
    @Column(name = "blockchain_hash", nullable = false, length = 64)
    private String blockchainHash;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verifier_user_id")
    private OperationalUser verifierUser;
    
    @CreationTimestamp
    @Column(name = "verification_date")
    private Instant verificationDate;
    
    @Column(name = "is_valid_on_chain", nullable = false)
    private Boolean isValidOnChain;
    
    @Column(name = "ip_address", nullable = false)
    private String ipAddress;
    
    // Default constructor
    public Verification() {}
    
    // Constructor with required fields
    public Verification(String blockchainHash, Boolean isValidOnChain, String ipAddress) {
        this.blockchainHash = blockchainHash;
        this.isValidOnChain = isValidOnChain;
        this.ipAddress = ipAddress;
    }
    
    // Getters and Setters
    public Long getVerificationId() {
        return verificationId;
    }
    
    public void setVerificationId(Long verificationId) {
        this.verificationId = verificationId;
    }
    
    public String getBlockchainHash() {
        return blockchainHash;
    }
    
    public void setBlockchainHash(String blockchainHash) {
        this.blockchainHash = blockchainHash;
    }
    
    public OperationalUser getVerifierUser() {
        return verifierUser;
    }
    
    public void setVerifierUser(OperationalUser verifierUser) {
        this.verifierUser = verifierUser;
    }
    
    public Instant getVerificationDate() {
        return verificationDate;
    }
    
    public void setVerificationDate(Instant verificationDate) {
        this.verificationDate = verificationDate;
    }
    
    public Boolean getIsValidOnChain() {
        return isValidOnChain;
    }
    
    public void setIsValidOnChain(Boolean isValidOnChain) {
        this.isValidOnChain = isValidOnChain;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Verification that = (Verification) o;
        return Objects.equals(verificationId, that.verificationId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(verificationId);
    }
    
    @Override
    public String toString() {
        return "Verification{" +
                "verificationId=" + verificationId +
                ", blockchainHash='" + blockchainHash + '\'' +
                ", verificationDate=" + verificationDate +
                ", isValidOnChain=" + isValidOnChain +
                ", ipAddress=" + ipAddress +
                '}';
    }
}