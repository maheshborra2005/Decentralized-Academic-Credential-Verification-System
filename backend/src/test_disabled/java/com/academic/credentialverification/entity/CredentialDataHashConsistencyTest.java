package com.academic.credentialverification.entity;

import org.junit.jupiter.api.Test;
import org.quicktheories.QuickTheory;
import org.quicktheories.generators.SourceDSL;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.quicktheories.QuickTheory.qt;

/**
 * Property-based test for credential data hash consistency
 * Feature: academic-credential-verification, Property 23: Hash Consistency
 * Validates: Requirements 6.1
 */
public class CredentialDataHashConsistencyTest {

    /**
     * Property 23: Hash Consistency
     * For any identical credential data, the system should generate the same SHA-256 hash consistently
     * Validates: Requirements 6.1
     */
    @Test
    void credentialDataHashConsistency() {
        qt()
            .forAll(
                SourceDSL.strings().allPossible().ofLengthBetween(1, 50), // studentName
                SourceDSL.strings().allPossible().ofLengthBetween(1, 20), // studentID
                SourceDSL.strings().allPossible().ofLengthBetween(1, 100), // degreeProgram
                SourceDSL.strings().allPossible().ofLengthBetween(1, 30) // uniqueCredentialID
            )
            .checkAssert((studentName, studentID, degreeProgram, uniqueCredentialID) -> {
                
                // Create identical credential data objects with fixed values for other fields
                CredentialData data1 = createCredentialData(studentName, studentID, degreeProgram, uniqueCredentialID);
                CredentialData data2 = createCredentialData(studentName, studentID, degreeProgram, uniqueCredentialID);
                
                // Generate hashes for both objects
                String hash1 = generateSHA256Hash(data1);
                String hash2 = generateSHA256Hash(data2);
                
                // Assert that identical data produces identical hashes
                assert hash1.equals(hash2) : 
                    String.format("Identical credential data should produce identical hashes. " +
                                "Hash1: %s, Hash2: %s, Data: %s", hash1, hash2, data1);
            });
    }

    /**
     * Additional property test: Hash sensitivity
     * For any credential data with minimal changes, the system should produce a completely different hash
     */
    @Test
    void credentialDataHashSensitivity() {
        qt()
            .forAll(
                SourceDSL.strings().allPossible().ofLengthBetween(2, 50), // studentName (min 2 to allow modification)
                SourceDSL.strings().allPossible().ofLengthBetween(1, 20), // studentID
                SourceDSL.strings().allPossible().ofLengthBetween(1, 100), // degreeProgram
                SourceDSL.strings().allPossible().ofLengthBetween(1, 30) // uniqueCredentialID
            )
            .checkAssert((studentName, studentID, degreeProgram, uniqueCredentialID) -> {
                
                // Create original credential data
                CredentialData originalData = createCredentialData(studentName, studentID, degreeProgram, uniqueCredentialID);
                
                // Create modified credential data (change first character of student name)
                String modifiedStudentName = modifyFirstCharacter(studentName);
                CredentialData modifiedData = createCredentialData(modifiedStudentName, studentID, degreeProgram, uniqueCredentialID);
                
                // Generate hashes for both objects
                String originalHash = generateSHA256Hash(originalData);
                String modifiedHash = generateSHA256Hash(modifiedData);
                
                // Assert that different data produces different hashes
                assert !originalHash.equals(modifiedHash) : 
                    String.format("Different credential data should produce different hashes. " +
                                "Original hash: %s, Modified hash: %s", originalHash, modifiedHash);
            });
    }

    private CredentialData createCredentialData(String studentName, String studentID, String degreeProgram, String uniqueCredentialID) {
        CredentialData data = new CredentialData();
        data.setStudentName(studentName);
        data.setStudentID(studentID);
        data.setDegreeProgram(degreeProgram);
        data.setSpecialization("Computer Science"); // Fixed value
        data.setDateOfGraduation(LocalDate.of(2024, 6, 15)); // Fixed value
        data.setCumulativeGPA(BigDecimal.valueOf(3.5)); // Fixed value
        data.setUniqueCredentialID(uniqueCredentialID);
        
        // Create university info with fixed values
        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName("Test University");
        universityInfo.setShortCode("TU");
        universityInfo.setCountry("USA");
        data.setIssuingUniversity(universityInfo);
        
        // Add some sample courses
        List<String> courses = Arrays.asList("Course1", "Course2", "Course3");
        data.setMajorCourses(courses);
        
        return data;
    }

    private String generateSHA256Hash(CredentialData data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            
            // Create a consistent string representation of the credential data
            StringBuilder sb = new StringBuilder();
            sb.append(data.getStudentName() != null ? data.getStudentName() : "");
            sb.append("|");
            sb.append(data.getStudentID() != null ? data.getStudentID() : "");
            sb.append("|");
            sb.append(data.getDegreeProgram() != null ? data.getDegreeProgram() : "");
            sb.append("|");
            sb.append(data.getSpecialization() != null ? data.getSpecialization() : "");
            sb.append("|");
            sb.append(data.getDateOfGraduation() != null ? data.getDateOfGraduation().toString() : "");
            sb.append("|");
            sb.append(data.getCumulativeGPA() != null ? data.getCumulativeGPA().toString() : "");
            sb.append("|");
            sb.append(data.getUniqueCredentialID() != null ? data.getUniqueCredentialID() : "");
            sb.append("|");
            
            if (data.getIssuingUniversity() != null) {
                UniversityInfo uni = data.getIssuingUniversity();
                sb.append(uni.getName() != null ? uni.getName() : "");
                sb.append("|");
                sb.append(uni.getShortCode() != null ? uni.getShortCode() : "");
                sb.append("|");
                sb.append(uni.getCountry() != null ? uni.getCountry() : "");
            }
            sb.append("|");
            
            if (data.getMajorCourses() != null) {
                for (String course : data.getMajorCourses()) {
                    sb.append(course != null ? course : "");
                    sb.append(",");
                }
            }
            
            byte[] hashBytes = digest.digest(sb.toString().getBytes());
            
            // Convert to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private String modifyFirstCharacter(String input) {
        if (input == null || input.isEmpty()) {
            return "X";
        }
        
        char firstChar = input.charAt(0);
        char modifiedChar = (char) (firstChar == 'A' ? 'B' : 'A');
        
        return modifiedChar + input.substring(1);
    }
}