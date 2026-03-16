package com.academic.credentialverification.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Embeddable class representing the detailed credential data stored as JSONB
 */
@Embeddable
public class CredentialData {
    
    private String studentName;
    private String studentID;
    private String officialRegId; // Official Registration ID - moved from separate column
    private String degreeProgram;
    private String specialization;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfGraduation;
    
    private UniversityInfo issuingUniversity;
    private BigDecimal cgpa; // CGPA out of 10
    private BigDecimal percentage; // Percentage out of 100
    private String gradingSystem; // "CGPA" or "PERCENTAGE"
    private List<String> majorCourses;
    private String uniqueCredentialID;
    
    // Default constructor
    public CredentialData() {}
    
    // Constructor with required fields
    public CredentialData(String studentName, String studentID, String degreeProgram, 
                         LocalDate dateOfGraduation, String uniqueCredentialID) {
        this.studentName = studentName;
        this.studentID = studentID;
        this.degreeProgram = degreeProgram;
        this.dateOfGraduation = dateOfGraduation;
        this.uniqueCredentialID = uniqueCredentialID;
    }
    
    // Getters and Setters
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getStudentID() {
        return studentID;
    }
    
    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }
    
    public String getOfficialRegId() {
        return officialRegId;
    }
    
    public void setOfficialRegId(String officialRegId) {
        this.officialRegId = officialRegId;
    }
    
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CredentialData that = (CredentialData) o;
        return Objects.equals(studentName, that.studentName) &&
               Objects.equals(studentID, that.studentID) &&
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
        return Objects.hash(studentName, studentID, degreeProgram, specialization, 
                          dateOfGraduation, issuingUniversity, cgpa, percentage, gradingSystem,
                          majorCourses, uniqueCredentialID);
    }
    
    @Override
    public String toString() {
        return "CredentialData{" +
                "studentName='" + studentName + '\'' +
                ", studentID='" + studentID + '\'' +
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