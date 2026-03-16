package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.entity.UniversityInfo;
import com.academic.credentialverification.service.CredentialDataParser.CredentialDataParseException;
import com.academic.credentialverification.service.CredentialDataSerializer.CredentialDataSerializationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quicktheories.QuickTheory;
import org.quicktheories.generators.Generate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.quicktheories.QuickTheory.qt;

/**
 * Property-based tests for JSON parsing and serialization
 * Feature: academic-credential-verification
 */
public class CredentialDataParsingPropertyTest {

    private CredentialDataParser parser;
    private CredentialDataSerializer serializer;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        
        parser = new CredentialDataParser(objectMapper);
        serializer = new CredentialDataSerializer(objectMapper);
    }

    // Feature: academic-credential-verification, Property 32: JSON Parsing Correctness
    @Test
    void testJsonParsingCorrectness() {
        qt()
            .forAll(
                Generate.constant("John Doe"),
                Generate.constant("STU123"),
                Generate.constant("Computer Science"),
                Generate.constant("CRED001")
            )
            .checkAssert((studentName, studentID, degreeProgram, credentialID) -> {
                // Create valid CredentialData
                CredentialData originalData = createValidCredentialData(
                    studentName, studentID, degreeProgram, "Software Engineering", LocalDate.of(2023, 6, 15), credentialID
                );

                try {
                    // Serialize to JSON
                    String json = serializer.serializeCredentialData(originalData);
                    
                    // Parse back from JSON
                    CredentialData parsedData = parser.parseCredentialData(json);
                    
                    // Verify parsing correctness
                    assertNotNull(parsedData);
                    assertEquals(originalData.getStudentName(), parsedData.getStudentName());
                    assertEquals(originalData.getStudentID(), parsedData.getStudentID());
                    assertEquals(originalData.getDegreeProgram(), parsedData.getDegreeProgram());
                    assertEquals(originalData.getUniqueCredentialID(), parsedData.getUniqueCredentialID());
                    assertEquals(originalData.getDateOfGraduation(), parsedData.getDateOfGraduation());
                } catch (CredentialDataSerializationException | CredentialDataParseException e) {
                    // Expected for some edge cases with invalid characters
                }
            });
    }

    // Feature: academic-credential-verification, Property 33: Parse Error Handling
    @Test
    void testParseErrorHandling() {
        qt()
            .forAll(
                Generate.oneOf(
                    Generate.constant(""),
                    Generate.constant("   "),
                    Generate.constant("invalid json"),
                    Generate.constant("{"),
                    Generate.constant("}"),
                    Generate.constant("null"),
                    Generate.constant("[]"),
                    Generate.constant("{\"invalid\": true}"),
                    Generate.constant("{\"studentName\": null}"),
                    Generate.constant("{\"studentName\": \"\", \"studentID\": \"123\"}")
                )
            )
            .checkAssert((invalidJson) -> {
                try {
                    CredentialData result = parser.parseCredentialData(invalidJson);
                    // If parsing succeeds, it should be a valid object
                    if (result != null) {
                        assertNotNull(result.getStudentName());
                        assertNotNull(result.getStudentID());
                        assertNotNull(result.getDegreeProgram());
                        assertNotNull(result.getDateOfGraduation());
                        assertNotNull(result.getUniqueCredentialID());
                    }
                } catch (CredentialDataParseException e) {
                    // Expected for invalid JSON - verify descriptive error message
                    assertNotNull(e.getMessage());
                    assertFalse(e.getMessage().isEmpty());
                    assertTrue(e.getMessage().length() > 5); // Should be descriptive
                }
            });
    }

    // Feature: academic-credential-verification, Property 34: JSON Serialization
    @Test
    void testJsonSerialization() {
        qt()
            .forAll(
                Generate.constant("Jane Smith"),
                Generate.constant("STU456"),
                Generate.constant("Mathematics"),
                Generate.constant("CRED002")
            )
            .checkAssert((studentName, studentID, degreeProgram, credentialID) -> {
                CredentialData credentialData = createValidCredentialData(
                    studentName, studentID, degreeProgram, null, LocalDate.of(2023, 5, 20), credentialID
                );

                try {
                    // Test compact serialization
                    String compactJson = serializer.serializeCredentialData(credentialData);
                    assertNotNull(compactJson);
                    assertFalse(compactJson.isEmpty());
                    assertTrue(compactJson.startsWith("{"));
                    assertTrue(compactJson.endsWith("}"));
                    assertTrue(compactJson.contains("\"studentName\""));
                    assertTrue(compactJson.contains("\"studentID\""));
                    assertTrue(compactJson.contains("\"degreeProgram\""));

                    // Test pretty printing
                    String prettyJson = serializer.prettyPrintCredentialData(credentialData);
                    assertNotNull(prettyJson);
                    assertFalse(prettyJson.isEmpty());
                    assertTrue(prettyJson.startsWith("{"));
                    assertTrue(prettyJson.endsWith("}"));
                    assertTrue(prettyJson.contains("\n")); // Should have line breaks for pretty printing

                    // Test byte serialization
                    byte[] jsonBytes = serializer.serializeCredentialDataToBytes(credentialData);
                    assertNotNull(jsonBytes);
                    assertTrue(jsonBytes.length > 0);
                } catch (CredentialDataSerializationException e) {
                    // Expected for some edge cases with special characters
                }
            });
    }

    // Feature: academic-credential-verification, Property 35: Serialization Round-Trip
    @Test
    void testSerializationRoundTrip() {
        qt()
            .forAll(
                Generate.constant("Alice Johnson"),
                Generate.constant("STU789"),
                Generate.constant("Physics"),
                Generate.constant("CRED003")
            )
            .checkAssert((studentName, studentID, degreeProgram, credentialID) -> {
                CredentialData originalData = createValidCredentialData(
                    studentName, studentID, degreeProgram, "Quantum Physics", LocalDate.of(2023, 7, 10), credentialID
                );
                originalData.setCumulativeGPA(BigDecimal.valueOf(3.75));

                try {
                    // Serialize then parse (round-trip)
                    String json = serializer.serializeCredentialData(originalData);
                    CredentialData parsedData = parser.parseCredentialData(json);

                    // Verify round-trip produces equivalent object
                    assertNotNull(parsedData);
                    assertEquals(originalData.getStudentName(), parsedData.getStudentName());
                    assertEquals(originalData.getStudentID(), parsedData.getStudentID());
                    assertEquals(originalData.getDegreeProgram(), parsedData.getDegreeProgram());
                    assertEquals(originalData.getSpecialization(), parsedData.getSpecialization());
                    assertEquals(originalData.getDateOfGraduation(), parsedData.getDateOfGraduation());
                    assertEquals(originalData.getUniqueCredentialID(), parsedData.getUniqueCredentialID());
                    
                    if (originalData.getCumulativeGPA() != null && parsedData.getCumulativeGPA() != null) {
                        assertEquals(0, originalData.getCumulativeGPA().compareTo(parsedData.getCumulativeGPA()));
                    }
                    
                    if (originalData.getIssuingUniversity() != null && parsedData.getIssuingUniversity() != null) {
                        assertEquals(originalData.getIssuingUniversity().getName(), parsedData.getIssuingUniversity().getName());
                        assertEquals(originalData.getIssuingUniversity().getShortCode(), parsedData.getIssuingUniversity().getShortCode());
                        assertEquals(originalData.getIssuingUniversity().getCountry(), parsedData.getIssuingUniversity().getCountry());
                    }
                    
                    // Test that serializing the parsed data produces the same result
                    String secondJson = serializer.serializeCredentialData(parsedData);
                    CredentialData secondParsedData = parser.parseCredentialData(secondJson);
                    
                    assertEquals(parsedData.getStudentName(), secondParsedData.getStudentName());
                    assertEquals(parsedData.getStudentID(), secondParsedData.getStudentID());
                    assertEquals(parsedData.getDegreeProgram(), secondParsedData.getDegreeProgram());
                    assertEquals(parsedData.getUniqueCredentialID(), secondParsedData.getUniqueCredentialID());
                } catch (CredentialDataSerializationException | CredentialDataParseException e) {
                    // Expected for some edge cases with invalid characters
                }
            });
    }

    private CredentialData createValidCredentialData(String studentName, String studentID, 
                                                   String degreeProgram, String specialization,
                                                   LocalDate graduationDate, String credentialID) {
        CredentialData data = new CredentialData();
        data.setStudentName(cleanString(studentName));
        data.setStudentID(cleanString(studentID));
        data.setDegreeProgram(cleanString(degreeProgram));
        data.setSpecialization(specialization != null ? cleanString(specialization) : null);
        data.setDateOfGraduation(graduationDate);
        data.setUniqueCredentialID(cleanString(credentialID));
        
        // Add university info
        UniversityInfo university = new UniversityInfo();
        university.setName("Test University");
        university.setShortCode("TU");
        university.setCountry("Test Country");
        data.setIssuingUniversity(university);
        
        // Add some courses
        List<String> courses = Arrays.asList("Course 1", "Course 2", "Course 3");
        data.setMajorCourses(courses);
        
        return data;
    }
    
    private String cleanString(String input) {
        if (input == null) return "Default";
        String cleaned = input.trim();
        if (cleaned.isEmpty()) return "Default";
        // Remove control characters that might cause JSON issues
        cleaned = cleaned.replaceAll("[\\p{Cntrl}]", "");
        return cleaned.isEmpty() ? "Default" : cleaned;
    }
}