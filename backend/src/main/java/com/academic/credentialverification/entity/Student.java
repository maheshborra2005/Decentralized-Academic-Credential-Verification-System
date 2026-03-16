package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;

/**
 * Entity representing a student in the system - now wallet-centric
 */
@Entity
@Table(name = "students")
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;
    
    @Column(name = "wallet_address", unique = true, nullable = false, length = 42)
    private String walletAddress;
    
    @Column(name = "student_name", nullable = false)
    private String studentName;
    
    @Column(name = "display_name", nullable = false)
    private String displayName;
    
    @Column(name = "primary_email", unique = true, nullable = false)
    private String primaryEmail;
    
    @Column(name = "email", nullable = true)
    private String email;
    
    @Column(name = "phone_no", length = 20)
    private String phoneNo;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "private_key", nullable = false, length = 66)
    private String privateKey;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    // Default constructor
    public Student() {}
    
    // Constructor with required fields (wallet-based)
    public Student(String walletAddress, String displayName, String primaryEmail) {
        this.walletAddress = walletAddress;
        this.displayName = displayName;
        this.studentName = displayName; // Use display name as student name
        this.primaryEmail = primaryEmail;
        this.email = primaryEmail; // Use primary email as email
    }
    
    // Constructor with password and private key
    public Student(String walletAddress, String displayName, String primaryEmail, String passwordHash, String privateKey) {
        this.walletAddress = walletAddress;
        this.displayName = displayName;
        this.studentName = displayName;
        this.primaryEmail = primaryEmail;
        this.email = primaryEmail;
        this.passwordHash = passwordHash;
        this.privateKey = privateKey;
    }
    
    // Getters and Setters
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public String getWalletAddress() {
        return walletAddress;
    }
    
    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
        // Keep student name in sync with display name
        if (this.studentName == null || this.studentName.isEmpty()) {
            this.studentName = displayName;
        }
    }
    
    public String getPrimaryEmail() {
        return primaryEmail;
    }
    
    public void setPrimaryEmail(String primaryEmail) {
        this.primaryEmail = primaryEmail;
        // Keep email in sync with primary email if not set
        if (this.email == null || this.email.isEmpty()) {
            this.email = primaryEmail;
        }
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNo() {
        return phoneNo;
    }
    
    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getPrivateKey() {
        return privateKey;
    }
    
    public void setPrivateKey(String privateKey) {
        this.privateKey = privateKey;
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
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId) &&
               Objects.equals(walletAddress, student.walletAddress);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(studentId, walletAddress);
    }
    
    @Override
    public String toString() {
        return "Student{" +
                "studentId=" + studentId +
                ", walletAddress='" + walletAddress + '\'' +
                ", displayName='" + displayName + '\'' +
                ", primaryEmail='" + primaryEmail + '\'' +
                ", phoneNo='" + phoneNo + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}