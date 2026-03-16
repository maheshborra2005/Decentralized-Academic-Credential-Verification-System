package com.academic.credentialverification.entity;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * Entity representing student authentication credentials
 * This has a 1:1 relationship with Student entity
 */
@Entity
@Table(name = "student_credentials")
public class StudentCredential {
    
    @Id
    @Column(name = "student_id")
    private Long studentId;
    
    @OneToOne
    @MapsId
    @JoinColumn(name = "student_id")
    private Student student;
    
    @Column(name = "login_email", unique = true, nullable = false)
    private String loginEmail;
    
    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    // Default constructor
    public StudentCredential() {}
    
    // Constructor with required fields
    public StudentCredential(Student student, String loginEmail, String passwordHash) {
        this.student = student;
        this.loginEmail = loginEmail;
        this.passwordHash = passwordHash;
        // Don't set studentId here - let @MapsId handle it
    }
    
    // Getters and Setters
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public void setStudent(Student student) {
        this.student = student;
        // Don't manually set studentId - let @MapsId handle it
    }
    
    public String getLoginEmail() {
        return loginEmail;
    }
    
    public void setLoginEmail(String loginEmail) {
        this.loginEmail = loginEmail;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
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
        StudentCredential that = (StudentCredential) o;
        return Objects.equals(studentId, that.studentId) &&
               Objects.equals(loginEmail, that.loginEmail);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(studentId, loginEmail);
    }
    
    @Override
    public String toString() {
        return "StudentCredential{" +
                "studentId=" + studentId +
                ", loginEmail='" + loginEmail + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}