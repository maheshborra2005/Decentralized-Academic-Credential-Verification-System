package com.academic.credentialverification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service for sending email notifications
 * This is a mock implementation for development purposes
 * In production, this would integrate with an email service provider like SendGrid, AWS SES, etc.
 */
@Service
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    /**
     * Send email notification for credential issuance
     * @param email Recipient email address
     * @param studentName Student's name
     * @param subject Email subject
     * @param message Email message
     * @param universityName University name
     * @param degreeProgram Degree program
     * @param credentialHash Credential hash
     */
    public void sendCredentialIssuedEmail(String email, String studentName, String subject, String message,
                                        String universityName, String degreeProgram, String credentialHash) {
        
        // Mock email sending - in production, integrate with actual email service
        logger.info("MOCK EMAIL SENT:");
        logger.info("To: {}", email);
        logger.info("Subject: {}", subject);
        logger.info("Student: {}", studentName);
        logger.info("University: {}", universityName);
        logger.info("Degree: {}", degreeProgram);
        logger.info("Credential Hash: {}", credentialHash);
        logger.info("Message: {}", message);
        logger.info("--- END MOCK EMAIL ---");
        
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Send email notification for credential revocation
     * @param email Recipient email address
     * @param studentName Student's name
     * @param subject Email subject
     * @param message Email message
     * @param universityName University name
     * @param reason Revocation reason
     * @param credentialHash Credential hash
     */
    public void sendCredentialRevokedEmail(String email, String studentName, String subject, String message,
                                         String universityName, String reason, String credentialHash) {
        
        // Mock email sending - in production, integrate with actual email service
        logger.info("MOCK REVOCATION EMAIL SENT:");
        logger.info("To: {}", email);
        logger.info("Subject: {}", subject);
        logger.info("Student: {}", studentName);
        logger.info("University: {}", universityName);
        logger.info("Reason: {}", reason);
        logger.info("Credential Hash: {}", credentialHash);
        logger.info("Message: {}", message);
        logger.info("--- END MOCK EMAIL ---");
        
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Send custom email notification
     * @param email Recipient email address
     * @param studentName Student's name
     * @param subject Email subject
     * @param message Email message
     */
    public void sendCustomEmail(String email, String studentName, String subject, String message) {
        
        // Mock email sending - in production, integrate with actual email service
        logger.info("MOCK CUSTOM EMAIL SENT:");
        logger.info("To: {}", email);
        logger.info("Subject: {}", subject);
        logger.info("Student: {}", studentName);
        logger.info("Message: {}", message);
        logger.info("--- END MOCK EMAIL ---");
        
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}