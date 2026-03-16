package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity representing the hierarchical admin structure
 */
@Entity
@Table(name = "university_admins")
@IdClass(UniversityAdminId.class)
public class UniversityAdmin {
    
    @Id
    @Column(name = "admin_id")
    private Long adminId;
    
    @Id
    @Column(name = "university_id")
    private Long universityId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", insertable = false, updatable = false)
    private OperationalUser admin;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id", insertable = false, updatable = false)
    private University university;
    
    @Column(name = "wallet_address", length = 42)
    private String walletAddress;
    
    @CreationTimestamp
    @Column(name = "assigned_at")
    private Instant assignedAt;
    
    @Column(name = "assigned_by")
    private Long assignedBy;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by", insertable = false, updatable = false)
    private OperationalUser assignedByUser;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    // Default constructor
    public UniversityAdmin() {}
    
    // Constructor with required fields
    public UniversityAdmin(Long adminId, Long universityId, String walletAddress, Long assignedBy) {
        this.adminId = adminId;
        this.universityId = universityId;
        this.walletAddress = walletAddress;
        this.assignedBy = assignedBy;
    }
    
    // Getters and Setters
    public Long getAdminId() {
        return adminId;
    }
    
    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }
    
    public Long getUniversityId() {
        return universityId;
    }
    
    public void setUniversityId(Long universityId) {
        this.universityId = universityId;
    }
    
    public OperationalUser getAdmin() {
        return admin;
    }
    
    public void setAdmin(OperationalUser admin) {
        this.admin = admin;
    }
    
    public University getUniversity() {
        return university;
    }
    
    public void setUniversity(University university) {
        this.university = university;
    }
    
    public String getWalletAddress() {
        return walletAddress;
    }
    
    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
    }
    
    public Instant getAssignedAt() {
        return assignedAt;
    }
    
    public void setAssignedAt(Instant assignedAt) {
        this.assignedAt = assignedAt;
    }
    
    public Long getAssignedBy() {
        return assignedBy;
    }
    
    public void setAssignedBy(Long assignedBy) {
        this.assignedBy = assignedBy;
    }
    
    public OperationalUser getAssignedByUser() {
        return assignedByUser;
    }
    
    public void setAssignedByUser(OperationalUser assignedByUser) {
        this.assignedByUser = assignedByUser;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UniversityAdmin that = (UniversityAdmin) o;
        return Objects.equals(adminId, that.adminId) &&
               Objects.equals(universityId, that.universityId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(adminId, universityId);
    }
    
    @Override
    public String toString() {
        return "UniversityAdmin{" +
                "adminId=" + adminId +
                ", universityId=" + universityId +
                ", walletAddress='" + walletAddress + '\'' +
                ", assignedAt=" + assignedAt +
                ", isActive=" + isActive +
                '}';
    }
}