package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "college_admins")
public class CollegeAdmin {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String username;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
    
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    
    @Column(name = "wallet_address", nullable = false, unique = true, length = 42)
    private String walletAddress;
    
    @Column(name = "private_key", nullable = false, length = 66)
    private String privateKey;
    
    @Column(name = "university_short_code", nullable = false, length = 10)
    private String universityShortCode;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_master", nullable = false)
    private MasterAdmin createdByMaster;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_short_code", referencedColumnName = "short_code", insertable = false, updatable = false)
    private University university;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    // Constructors
    public CollegeAdmin() {}
    
    public CollegeAdmin(String username, String passwordHash, String fullName, 
                       String email, String walletAddress, String privateKey,
                       String universityShortCode, MasterAdmin createdByMaster) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.walletAddress = walletAddress;
        this.privateKey = privateKey;
        this.universityShortCode = universityShortCode;
        this.createdByMaster = createdByMaster;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.isActive = true;
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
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
    
    public MasterAdmin getCreatedByMaster() { return createdByMaster; }
    public void setCreatedByMaster(MasterAdmin createdByMaster) { this.createdByMaster = createdByMaster; }
    
    public University getUniversity() { return university; }
    public void setUniversity(University university) { this.university = university; }
    
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}