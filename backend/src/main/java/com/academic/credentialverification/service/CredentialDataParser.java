package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.CredentialData;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service for parsing JSON to CredentialData objects with validation and error handling
 */
@Service
public class CredentialDataParser {
    
    private static final Logger logger = LoggerFactory.getLogger(CredentialDataParser.class);
    
    private final ObjectMapper objectMapper;
    
    @Autowired
    public CredentialDataParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    /**
     * Parse JSON string to CredentialData object
     * 
     * @param jsonString The JSON string to parse
     * @return CredentialData object
     * @throws CredentialDataParseException if parsing fails
     */
    public CredentialData parseCredentialData(String jsonString) throws CredentialDataParseException {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            throw new CredentialDataParseException("JSON string cannot be null or empty");
        }
        
        try {
            CredentialData credentialData = objectMapper.readValue(jsonString, CredentialData.class);
            validateCredentialData(credentialData);
            return credentialData;
        } catch (JsonMappingException e) {
            logger.error("JSON mapping error while parsing credential data", e);
            throw new CredentialDataParseException("Invalid JSON structure: " + e.getMessage(), e);
        } catch (JsonProcessingException e) {
            logger.error("JSON processing error while parsing credential data", e);
            throw new CredentialDataParseException("Invalid JSON format: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error while parsing credential data", e);
            throw new CredentialDataParseException("Unexpected parsing error: " + e.getMessage(), e);
        }
    }
    
    /**
     * Validate that required fields are present in the CredentialData
     * 
     * @param credentialData The credential data to validate
     * @throws CredentialDataParseException if validation fails
     */
    private void validateCredentialData(CredentialData credentialData) throws CredentialDataParseException {
        if (credentialData == null) {
            throw new CredentialDataParseException("Parsed credential data is null");
        }
        
        if (credentialData.getStudentName() == null || credentialData.getStudentName().trim().isEmpty()) {
            throw new CredentialDataParseException("Student name is required");
        }
        
        if (credentialData.getStudentID() == null || credentialData.getStudentID().trim().isEmpty()) {
            throw new CredentialDataParseException("Student ID is required");
        }
        
        if (credentialData.getDegreeProgram() == null || credentialData.getDegreeProgram().trim().isEmpty()) {
            throw new CredentialDataParseException("Degree program is required");
        }
        
        if (credentialData.getDateOfGraduation() == null) {
            throw new CredentialDataParseException("Date of graduation is required");
        }
        
        if (credentialData.getUniqueCredentialID() == null || credentialData.getUniqueCredentialID().trim().isEmpty()) {
            throw new CredentialDataParseException("Unique credential ID is required");
        }
    }
    
    /**
     * Custom exception for credential data parsing errors
     */
    public static class CredentialDataParseException extends Exception {
        public CredentialDataParseException(String message) {
            super(message);
        }
        
        public CredentialDataParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}