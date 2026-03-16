package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity representing a university in the system
 */
@Entity
@Table(name = "universities")
public class University {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "university_id")
    private Long universityId;
    
    @Column(name = "short_code", unique = true, nullable = false, length = 50)
    private String shortCode;
    
    @Column(name = "name", unique = true, nullable = false)
    private String name;
    
    @Column(name = "country", length = 100)
    private String country;
    
    @Column(name = "address", columnDefinition = "TEXT")
    private String address;
    
    @Column(name = "website", length = 255)
    private String website;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    // Default constructor
    public University() {}
    
    // Constructor with required fields
    public University(String shortCode, String name) {
        this.shortCode = shortCode;
        this.name = name;
    }
    
    // Getters and Setters
    public Long getUniversityId() {
        return universityId;
    }
    
    public void setUniversityId(Long universityId) {
        this.universityId = universityId;
    }
    
    public String getShortCode() {
        return shortCode;
    }
    
    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getWebsite() {
        return website;
    }
    
    public void setWebsite(String website) {
        this.website = website;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        University that = (University) o;
        return Objects.equals(universityId, that.universityId) &&
               Objects.equals(shortCode, that.shortCode);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(universityId, shortCode);
    }
    
    @Override
    public String toString() {
        return "University{" +
                "universityId=" + universityId +
                ", shortCode='" + shortCode + '\'' +
                ", name='" + name + '\'' +
                ", country='" + country + '\'' +
                ", address='" + address + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}