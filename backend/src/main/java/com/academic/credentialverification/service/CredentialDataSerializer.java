package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.CredentialData;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service for serializing CredentialData objects to JSON with consistent formatting
 */
@Service
public class CredentialDataSerializer {
    
    private static final Logger logger = LoggerFactory.getLogger(CredentialDataSerializer.class);
    
    private final ObjectMapper objectMapper;
    private final ObjectMapper prettyPrintMapper;
    
    @Autowired
    public CredentialDataSerializer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        // Create a separate mapper for pretty printing
        this.prettyPrintMapper = objectMapper.copy();
        this.prettyPrintMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.prettyPrintMapper.enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
    }
    
    /**
     * Serialize CredentialData object to compact JSON string
     * 
     * @param credentialData The credential data to serialize
     * @return JSON string representation
     * @throws CredentialDataSerializationException if serialization fails
     */
    public String serializeCredentialData(CredentialData credentialData) throws CredentialDataSerializationException {
        if (credentialData == null) {
            throw new CredentialDataSerializationException("CredentialData cannot be null");
        }
        
        try {
            return objectMapper.writeValueAsString(credentialData);
        } catch (JsonProcessingException e) {
            logger.error("Error serializing credential data", e);
            throw new CredentialDataSerializationException("Failed to serialize credential data: " + e.getMessage(), e);
        }
    }
    
    /**
     * Serialize CredentialData object to pretty-printed JSON string
     * 
     * @param credentialData The credential data to serialize
     * @return Pretty-printed JSON string representation
     * @throws CredentialDataSerializationException if serialization fails
     */
    public String prettyPrintCredentialData(CredentialData credentialData) throws CredentialDataSerializationException {
        if (credentialData == null) {
            throw new CredentialDataSerializationException("CredentialData cannot be null");
        }
        
        try {
            return prettyPrintMapper.writeValueAsString(credentialData);
        } catch (JsonProcessingException e) {
            logger.error("Error pretty-printing credential data", e);
            throw new CredentialDataSerializationException("Failed to pretty-print credential data: " + e.getMessage(), e);
        }
    }
    
    /**
     * Serialize CredentialData object to byte array for consistent encoding
     * 
     * @param credentialData The credential data to serialize
     * @return JSON byte array representation
     * @throws CredentialDataSerializationException if serialization fails
     */
    public byte[] serializeCredentialDataToBytes(CredentialData credentialData) throws CredentialDataSerializationException {
        if (credentialData == null) {
            throw new CredentialDataSerializationException("CredentialData cannot be null");
        }
        
        try {
            return objectMapper.writeValueAsBytes(credentialData);
        } catch (JsonProcessingException e) {
            logger.error("Error serializing credential data to bytes", e);
            throw new CredentialDataSerializationException("Failed to serialize credential data to bytes: " + e.getMessage(), e);
        }
    }
    
    /**
     * Custom exception for credential data serialization errors
     */
    public static class CredentialDataSerializationException extends Exception {
        public CredentialDataSerializationException(String message) {
            super(message);
        }
        
        public CredentialDataSerializationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}