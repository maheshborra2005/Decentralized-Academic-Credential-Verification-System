package com.academic.credentialverification.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite key for UniversityAdmin entity
 */
public class UniversityAdminId implements Serializable {
    
    private Long adminId;
    private Long universityId;
    
    // Default constructor
    public UniversityAdminId() {}
    
    // Constructor with fields
    public UniversityAdminId(Long adminId, Long universityId) {
        this.adminId = adminId;
        this.universityId = universityId;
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UniversityAdminId that = (UniversityAdminId) o;
        return Objects.equals(adminId, that.adminId) &&
               Objects.equals(universityId, that.universityId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(adminId, universityId);
    }
}