package com.academic.credentialverification.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entity representing a credential - table name determined at runtime based on university
 * This entity is used for dynamic credential tables (e.g., credentials_GTU)
 */
@Entity
public class Credential {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "credential_id")
    private Long credentialId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Type(JsonType.class)
    @Column(name = "credential_data", nullable = false, columnDefinition = "TEXT")
    private CredentialData credentialData;
    
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private CredentialStatus status = CredentialStatus.ISSUED;
    
    @Column(name = "blockchain_tx_hash", nullable = false, length = 66)
    private String blockchainTxHash;
    
    @Column(name = "from_address", nullable = false, length = 42)
    private String fromAddress;
    
    @Column(name = "to_address", nullable = false, length = 42)
    private String toAddress;
    
    @Column(name = "revoked_tx_hash", length = 66)
    private String revokedTxHash;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    // Default constructor
    public Credential() {}
    
    // Constructor with required fields
    public Credential(Student student, CredentialData credentialData, LocalDate issueDate, String blockchainTxHash,
                     String fromAddress, String toAddress) {
        this.student = student;
        this.credentialData = credentialData;
        this.issueDate = issueDate;
        this.blockchainTxHash = blockchainTxHash;
        this.fromAddress = fromAddress;
        this.toAddress = toAddress;
    }
    
    // Getters and Setters
    public Long getCredentialId() {
        return credentialId;
    }
    
    public void setCredentialId(Long credentialId) {
        this.credentialId = credentialId;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public void setStudent(Student student) {
        this.student = student;
    }
    
    public CredentialData getCredentialData() {
        return credentialData;
    }
    
    public void setCredentialData(CredentialData credentialData) {
        this.credentialData = credentialData;
    }
    
    public LocalDate getIssueDate() {
        return issueDate;
    }
    
    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }
    
    public CredentialStatus getStatus() {
        return status;
    }
    
    public void setStatus(CredentialStatus status) {
        this.status = status;
    }
    
    public String getBlockchainTxHash() {
        return blockchainTxHash;
    }
    
    public void setBlockchainTxHash(String blockchainTxHash) {
        this.blockchainTxHash = blockchainTxHash;
    }
    
    public String getFromAddress() {
        return fromAddress;
    }
    
    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }
    
    public String getToAddress() {
        return toAddress;
    }
    
    public void setToAddress(String toAddress) {
        this.toAddress = toAddress;
    }
    
    public String getRevokedTxHash() {
        return revokedTxHash;
    }
    
    public void setRevokedTxHash(String revokedTxHash) {
        this.revokedTxHash = revokedTxHash;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Check if the credential is currently active (issued and not revoked)
     */
    public boolean isActive() {
        return status == CredentialStatus.ISSUED;
    }
    
    /**
     * Revoke this credential with the given transaction hash
     */
    public void revoke(String revokedTxHash) {
        this.status = CredentialStatus.REVOKED;
        this.revokedTxHash = revokedTxHash;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Credential that = (Credential) o;
        return Objects.equals(credentialId, that.credentialId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(credentialId);
    }
    
    @Override
    public String toString() {
        return "Credential{" +
                "credentialId=" + credentialId +
                ", issueDate=" + issueDate +
                ", status=" + status +
                ", blockchainTxHash='" + blockchainTxHash + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}