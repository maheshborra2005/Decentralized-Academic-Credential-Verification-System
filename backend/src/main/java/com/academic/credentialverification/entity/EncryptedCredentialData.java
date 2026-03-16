package com.academic.credentialverification.entity;

import com.academic.credentialverification.service.EncryptionService;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Embeddable;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Enhanced CredentialData with field-level encryption for sensitive PII
 * Automatically encrypts/decrypts sensitive fields during persistence operations
 */
@Embeddable
@Configurable
public class EncryptedCredentialData {
    
    // Encrypted fields (stored as encrypted strings in database)
    private String encryptedStudentName;
    private String encryptedStudentID;
    
    // Non-sensitive fields (stored in plaintext)
    private String degreeProgram;
    private String specialization;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfGraduation;
    
    private UniversityInfo issuingUniversity;
    private BigDecimal cgpa;
    private BigDecimal percentage;
    private String gradingSystem;
    private List<String> majorCourses;
    private String uniqueCredentialID;
    
    // Transient fields for plaintext access
    @JsonIgnore
    private transient String studentName;
    
    @JsonIgnore
    private transient String studentID;
    
    @Autowired
    @JsonIgnore
    private transient EncryptionService encryptionService;
    
    // Default constructor
    public EncryptedCredentialData() {}
    
    // Constructor with required fields
    public EncryptedCredentialData(String studentName, String studentID, String degreeProgram, 
                                 LocalDate dateOfGraduation, String uniqueCredentialID) {
        this.studentName = studentName;
        this.studentID = studentID;
        this.degreeProgram = degreeProgram;
        this.dateOfGraduation = dateOfGraduation;
        this.uniqueCredentialID = uniqueCredentialID;
    }
    
    /**
     * Encrypt sensitive fields before persisting to database
     */
    @PrePersist
    @PreUpdate
    public void encryptSensitiveFields() {
        if (encryptionService != null) {
            if (studentName != null) {
                this.encryptedStudentName = encryptionService.encrypt(studentName);
            }
            if (studentID != null) {
                this.encryptedStudentID = encryptionService.encrypt(studentID);
            }
        }
    }
    
    /**
     * Decrypt sensitive fields after loading from database
     */
    @PostLoad
    public void decryptSensitiveFields() {
        if (encryptionService != null) {
            if (encryptedStudentName != null) {
                this.studentName = encryptionService.decrypt(encryptedStudentName);
            }
            if (encryptedStudentID != null) {
                this.studentID = encryptionService.decrypt(encryptedStudentID);
            }
        }
    }
    
    // Getters and Setters for plaintext fields (these handle encryption/decryption)
    public String getStudentName() {
        if (studentName == null && encryptedStudentName != null && encryptionService != null) {
            this.studentName = encryptionService.decrypt(encryptedStudentName);
        }
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
        if (encryptionService != null && studentName != null) {
            this.encryptedStudentName = encryptionService.encrypt(studentName);
        }
    }
    
    public String getStudentID() {
        if (studentID == null && encryptedStudentID != null && encryptionService != null) {
            this.studentID = encryptionService.decrypt(encryptedStudentID);
        }
        return studentID;
    }
    
    public void setStudentID(String studentID) {
        this.studentID = studentID;
        if (encryptionService != null && studentID != null) {
            this.encryptedStudentID = encryptionService.encrypt(studentID);
        }
    }
    
    // Getters and setters for non-sensitive fields
    public String getDegreeProgram() {
        return degreeProgram;
    }
    
    public void setDegreeProgram(String degreeProgram) {
        this.degreeProgram = degreeProgram;
    }
    
    public String getSpecialization() {
        return specialization;
    }
    
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
    
    public LocalDate getDateOfGraduation() {
        return dateOfGraduation;
    }
    
    public void setDateOfGraduation(LocalDate dateOfGraduation) {
        this.dateOfGraduation = dateOfGraduation;
    }
    
    public UniversityInfo getIssuingUniversity() {
        return issuingUniversity;
    }
    
    public void setIssuingUniversity(UniversityInfo issuingUniversity) {
        this.issuingUniversity = issuingUniversity;
    }
    
    public BigDecimal getCgpa() {
        return cgpa;
    }
    
    public void setCgpa(BigDecimal cgpa) {
        this.cgpa = cgpa;
    }
    
    public BigDecimal getPercentage() {
        return percentage;
    }
    
    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
    
    public String getGradingSystem() {
        return gradingSystem;
    }
    
    public void setGradingSystem(String gradingSystem) {
        this.gradingSystem = gradingSystem;
    }
    
    // Backward compatibility methods - deprecated
    @Deprecated
    public BigDecimal getCumulativeGPA() {
        return cgpa; // Return CGPA for backward compatibility
    }
    
    @Deprecated
    public void setCumulativeGPA(BigDecimal cumulativeGPA) {
        this.cgpa = cumulativeGPA; // Set as CGPA for backward compatibility
        this.gradingSystem = "CGPA";
    }
    
    public List<String> getMajorCourses() {
        return majorCourses;
    }
    
    public void setMajorCourses(List<String> majorCourses) {
        this.majorCourses = majorCourses;
    }
    
    public String getUniqueCredentialID() {
        return uniqueCredentialID;
    }
    
    public void setUniqueCredentialID(String uniqueCredentialID) {
        this.uniqueCredentialID = uniqueCredentialID;
    }
    
    // Internal getters for encrypted fields (for persistence)
    @JsonIgnore
    public String getEncryptedStudentName() {
        return encryptedStudentName;
    }
    
    @JsonIgnore
    public void setEncryptedStudentName(String encryptedStudentName) {
        this.encryptedStudentName = encryptedStudentName;
    }
    
    @JsonIgnore
    public String getEncryptedStudentID() {
        return encryptedStudentID;
    }
    
    @JsonIgnore
    public void setEncryptedStudentID(String encryptedStudentID) {
        this.encryptedStudentID = encryptedStudentID;
    }
    
    /**
     * Set the encryption service (for dependency injection)
     */
    @JsonIgnore
    public void setEncryptionService(EncryptionService encryptionService) {
        this.encryptionService = encryptionService;
    }
    
    /**
     * Convert to regular CredentialData for compatibility
     */
    public CredentialData toCredentialData() {
        CredentialData data = new CredentialData();
        data.setStudentName(getStudentName());
        data.setStudentID(getStudentID());
        data.setDegreeProgram(degreeProgram);
        data.setSpecialization(specialization);
        data.setDateOfGraduation(dateOfGraduation);
        data.setIssuingUniversity(issuingUniversity);
        data.setCgpa(cgpa);
        data.setPercentage(percentage);
        data.setGradingSystem(gradingSystem);
        data.setMajorCourses(majorCourses);
        data.setUniqueCredentialID(uniqueCredentialID);
        return data;
    }
    
    /**
     * Create from regular CredentialData
     */
    public static EncryptedCredentialData fromCredentialData(CredentialData data) {
        EncryptedCredentialData encrypted = new EncryptedCredentialData();
        encrypted.setStudentName(data.getStudentName());
        encrypted.setStudentID(data.getStudentID());
        encrypted.setDegreeProgram(data.getDegreeProgram());
        encrypted.setSpecialization(data.getSpecialization());
        encrypted.setDateOfGraduation(data.getDateOfGraduation());
        encrypted.setIssuingUniversity(data.getIssuingUniversity());
        encrypted.setCgpa(data.getCgpa());
        encrypted.setPercentage(data.getPercentage());
        encrypted.setGradingSystem(data.getGradingSystem());
        encrypted.setMajorCourses(data.getMajorCourses());
        encrypted.setUniqueCredentialID(data.getUniqueCredentialID());
        return encrypted;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EncryptedCredentialData that = (EncryptedCredentialData) o;
        return Objects.equals(getStudentName(), that.getStudentName()) &&
               Objects.equals(getStudentID(), that.getStudentID()) &&
               Objects.equals(degreeProgram, that.degreeProgram) &&
               Objects.equals(specialization, that.specialization) &&
               Objects.equals(dateOfGraduation, that.dateOfGraduation) &&
               Objects.equals(issuingUniversity, that.issuingUniversity) &&
               Objects.equals(cgpa, that.cgpa) &&
               Objects.equals(percentage, that.percentage) &&
               Objects.equals(gradingSystem, that.gradingSystem) &&
               Objects.equals(majorCourses, that.majorCourses) &&
               Objects.equals(uniqueCredentialID, that.uniqueCredentialID);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(getStudentName(), getStudentID(), degreeProgram, specialization, 
                          dateOfGraduation, issuingUniversity, cgpa, percentage, gradingSystem, 
                          majorCourses, uniqueCredentialID);
    }
    
    @Override
    public String toString() {
        return "EncryptedCredentialData{" +
                "studentName='[ENCRYPTED]'" +
                ", studentID='[ENCRYPTED]'" +
                ", degreeProgram='" + degreeProgram + '\'' +
                ", specialization='" + specialization + '\'' +
                ", dateOfGraduation=" + dateOfGraduation +
                ", cgpa=" + cgpa +
                ", percentage=" + percentage +
                ", gradingSystem='" + gradingSystem + '\'' +
                ", uniqueCredentialID='" + uniqueCredentialID + '\'' +
                '}';
    }
}