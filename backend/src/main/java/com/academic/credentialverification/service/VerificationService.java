package com.academic.credentialverification.service;

import com.academic.credentialverification.dto.VerificationResponse;
import com.academic.credentialverification.entity.*;
import com.academic.credentialverification.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Service for credential verification operations
 * Handles blockchain verification, off-chain data retrieval, and audit logging
 */
@Service
public class VerificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(VerificationService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String TOKEN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    
    private final BlockchainService blockchainService;
    private final CredentialService credentialService;
    private final VerificationRepository verificationRepository;
    private final ShareLinkRepository shareLinkRepository;
    private final UniversityRepository universityRepository;
    
    @Autowired
    public VerificationService(BlockchainService blockchainService,
                             CredentialService credentialService,
                             VerificationRepository verificationRepository,
                             ShareLinkRepository shareLinkRepository,
                             UniversityRepository universityRepository) {
        this.blockchainService = blockchainService;
        this.credentialService = credentialService;
        this.verificationRepository = verificationRepository;
        this.shareLinkRepository = shareLinkRepository;
        this.universityRepository = universityRepository;
    }
    
    /**
     * Verify a credential using transaction hash and university short code
     * This is the new verification approach where:
     * 1. Verifier provides transaction hash + college ID
     * 2. Backend finds blockchain data using transaction hash
     * 3. Uses college ID to find correct MySQL table
     * 4. Uses transaction hash to find specific record in that table
     * 5. Calculates SHA hash of current MySQL record
     * 6. Compares with blockchain transaction data
     * 
     * @param transactionHash The blockchain transaction hash
     * @param universityShortCode The university's short code (college ID)
     * @param verifierUserId Optional verifier user ID for audit logging
     * @param ipAddress IP address of the verifier for audit logging
     * @return VerificationResponse with verification results
     */
    @Transactional
    public VerificationResponse verifyCredentialByTxHash(String transactionHash, String universityShortCode, 
                                                        Long verifierUserId, String ipAddress) {
        logger.info("Starting credential verification by transaction hash: {} for university: {}", 
                   transactionHash, universityShortCode);
        
        try {
            // Step 1: Validate inputs
            if (transactionHash == null || transactionHash.trim().isEmpty()) {
                throw new IllegalArgumentException("Transaction hash cannot be null or empty");
            }
            if (universityShortCode == null || universityShortCode.trim().isEmpty()) {
                throw new IllegalArgumentException("University short code cannot be null or empty");
            }
            
            // Step 2: Use college ID to find correct MySQL table and transaction hash to find specific record
            Optional<Credential> credentialOpt = credentialService.findCredentialByTxHash(transactionHash, universityShortCode);
            if (credentialOpt.isEmpty()) {
                logger.info("Credential not found in university {} table with transaction hash: {}", 
                           universityShortCode, transactionHash);
                return new VerificationResponse(null, VerificationResponse.VerificationStatus.NOT_FOUND, 
                                              "Credential not found in university database");
            }
            
            Credential credential = credentialOpt.get();
            logger.info("Found credential with ID {} for transaction hash {}", credential.getCredentialId(), transactionHash);
            
            // Step 3: Calculate SHA hash of current MySQL record
            String currentHash = credentialService.generateCredentialHash(credential.getCredentialData());
            logger.info("Calculated current hash: {}", currentHash);
            
            // Step 4: Find hash on blockchain - extract SHA hash from that transaction
            String blockchainHash = blockchainService.getCredentialHashFromTransaction(transactionHash);
            logger.info("Extracted blockchain hash: {}", blockchainHash);
            
            boolean isValid = false;
            String message;
            
            if (blockchainHash != null) {
                // Step 5: Compare - if equal → successful verification
                isValid = currentHash.equals(blockchainHash);
                
                if (isValid) {
                    message = "Credential verified successfully - data integrity confirmed";
                    logger.info("VERIFICATION SUCCESS: Hashes match for transaction {}", transactionHash);
                } else {
                    message = "Credential verification failed - data has been modified";
                    logger.warn("VERIFICATION FAILED: Hash mismatch for transaction {}. Current: {}, Blockchain: {}", 
                               transactionHash, currentHash, blockchainHash);
                }
            } else {
                // Fallback: Check if the credential exists on blockchain with current hash
                logger.warn("Could not extract hash from blockchain transaction {}, trying fallback verification", transactionHash);
                
                isValid = blockchainService.isCredentialValid(currentHash);
                
                if (isValid) {
                    message = "Credential verified on blockchain (fallback method - hash extraction failed)";
                    blockchainHash = currentHash; // For response consistency
                    logger.info("VERIFICATION SUCCESS (fallback): Credential found on blockchain for tx hash: {}", transactionHash);
                } else {
                    message = "Credential not found on blockchain or has been revoked";
                    logger.warn("VERIFICATION FAILED (fallback): Credential not found on blockchain for tx hash: {}", transactionHash);
                }
            }
            
            // Log verification attempt
            logVerificationAttempt(currentHash, verifierUserId, ipAddress, isValid);
            
            // Return verification result
            VerificationResponse.VerificationStatus status = isValid ? 
                VerificationResponse.VerificationStatus.VERIFIED : 
                VerificationResponse.VerificationStatus.INVALID;
            
            return new VerificationResponse(currentHash, status, message, 
                                          credential.getCredentialData(), credential.getIssueDate(), 
                                          getUniversityName(universityShortCode), transactionHash,
                                          currentHash, blockchainHash);
            
        } catch (Exception e) {
            logger.error("Credential verification failed for transaction hash: {} at university: {}", 
                        transactionHash, universityShortCode, e);
            
            // Log failed verification attempt
            try {
                logVerificationAttempt(null, verifierUserId, ipAddress, false);
            } catch (Exception logError) {
                logger.error("Failed to log verification attempt", logError);
            }
            
            return new VerificationResponse(null, VerificationResponse.VerificationStatus.ERROR, 
                                          "Verification failed: " + e.getMessage());
        }
    }

    /**
     * Verify a credential by its blockchain hash
     * @param hash The credential's blockchain hash
     * @param verifierUserId Optional verifier user ID for audit logging
     * @param ipAddress IP address of the verifier for audit logging
     * @return VerificationResponse with verification results
     */
    @Transactional
    public VerificationResponse verifyCredential(String hash, Long verifierUserId, String ipAddress) {
        logger.info("Starting credential verification for hash: {}", hash);
        
        try {
            // Validate hash format
            validateHash(hash);
            
            // Step 1: Check blockchain validity
            boolean isValidOnChain = blockchainService.isCredentialValid(hash);
            
            // Log verification attempt for audit purposes
            logVerificationAttempt(hash, verifierUserId, ipAddress, isValidOnChain);
            
            if (!isValidOnChain) {
                // Check if credential exists but is revoked
                Optional<BlockchainService.CredentialRecord> blockchainRecord = blockchainService.getCredentialRecord(hash);
                if (blockchainRecord.isPresent() && blockchainRecord.get().isRevoked()) {
                    logger.info("Credential verification failed - credential is revoked: {}", hash);
                    return new VerificationResponse(hash, VerificationResponse.VerificationStatus.REVOKED, 
                                                  "Credential has been revoked");
                } else {
                    logger.info("Credential verification failed - not found on blockchain: {}", hash);
                    return new VerificationResponse(hash, VerificationResponse.VerificationStatus.NOT_FOUND, 
                                                  "Credential not found or invalid");
                }
            }
            
            // Step 2: Retrieve off-chain data
            CredentialData credentialData = retrieveOffChainData(hash);
            if (credentialData == null) {
                logger.warn("Credential valid on blockchain but off-chain data not found: {}", hash);
                return new VerificationResponse(hash, VerificationResponse.VerificationStatus.ERROR, 
                                              "Credential verified on blockchain but detailed data unavailable");
            }
            
            // Step 3: Get additional credential information
            Optional<Credential> credentialOpt = findCredentialInAllUniversities(hash);
            if (credentialOpt.isEmpty()) {
                logger.warn("Credential valid on blockchain but not found in any university database: {}", hash);
                return new VerificationResponse(hash, VerificationResponse.VerificationStatus.ERROR, 
                                              "Credential verified but institutional data unavailable");
            }
            
            Credential credential = credentialOpt.get();
            
            // Get university information
            String issuerName = "Unknown Issuer";
            try {
                // Find university by checking which table contains this credential
                List<University> universities = universityRepository.findAll();
                for (University university : universities) {
                    if (credentialService.credentialExists(hash, university.getShortCode())) {
                        issuerName = university.getName();
                        break;
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to retrieve issuer name for credential: {}", hash, e);
            }
            
            logger.info("Credential verification successful for hash: {}", hash);
            return new VerificationResponse(hash, credentialData, credential.getIssueDate(), 
                                          issuerName, credential.getBlockchainTxHash());
            
        } catch (Exception e) {
            logger.error("Credential verification failed for hash: {}", hash, e);
            
            // Log failed verification attempt
            try {
                logVerificationAttempt(hash, verifierUserId, ipAddress, false);
            } catch (Exception logError) {
                logger.error("Failed to log verification attempt", logError);
            }
            
            return new VerificationResponse(hash, VerificationResponse.VerificationStatus.ERROR, 
                                          "Verification failed: " + e.getMessage());
        }
    }
    
    /**
     * Verify a credential using a shareable link token
     * @param token The unique share link token
     * @param verifierUserId Optional verifier user ID for audit logging
     * @param ipAddress IP address of the verifier for audit logging
     * @return VerificationResponse with verification results
     */
    @Transactional
    public VerificationResponse verifyByShareLink(String token, Long verifierUserId, String ipAddress) {
        logger.info("Starting credential verification by share link: {}", token);
        
        try {
            // Find share link by token
            Optional<ShareLink> shareLinkOpt = shareLinkRepository.findByUniqueToken(token);
            if (shareLinkOpt.isEmpty()) {
                logger.info("Share link not found: {}", token);
                return new VerificationResponse(null, VerificationResponse.VerificationStatus.NOT_FOUND, 
                                              "Share link not found or invalid");
            }
            
            ShareLink shareLink = shareLinkOpt.get();
            
            // Check if share link is valid (active and not expired)
            if (!shareLink.isValid()) {
                logger.info("Share link is inactive or expired: {}", token);
                return new VerificationResponse(shareLink.getBlockchainHash(), 
                                              VerificationResponse.VerificationStatus.INVALID, 
                                              "Share link is inactive or expired");
            }
            
            // Verify the credential using its hash
            return verifyCredential(shareLink.getBlockchainHash(), verifierUserId, ipAddress);
            
        } catch (Exception e) {
            logger.error("Share link verification failed for token: {}", token, e);
            return new VerificationResponse(null, VerificationResponse.VerificationStatus.ERROR, 
                                          "Share link verification failed: " + e.getMessage());
        }
    }
    
    /**
     * Generate a shareable verification link for a credential
     * @param credentialHash The credential's blockchain hash
     * @param expirationHours Hours until the link expires (null for no expiration)
     * @return The generated ShareLink entity
     */
    @Transactional
    public ShareLink generateShareLink(String credentialHash, Integer expirationHours) {
        logger.info("Generating share link for credential: {}", credentialHash);
        
        try {
            validateHash(credentialHash);
            
            // Check if credential exists and is valid
            boolean isValidOnChain = blockchainService.isCredentialValid(credentialHash);
            if (!isValidOnChain) {
                throw new IllegalArgumentException("Cannot create share link for invalid or revoked credential");
            }
            
            // Generate unique token
            String uniqueToken = generateUniqueToken();
            
            // Calculate expiration time
            Instant expiresAt = null;
            if (expirationHours != null && expirationHours > 0) {
                expiresAt = Instant.now().plus(expirationHours, ChronoUnit.HOURS);
            }
            
            // Create and save share link
            ShareLink shareLink = new ShareLink(credentialHash, uniqueToken);
            shareLink.setExpiresAt(expiresAt);
            
            ShareLink savedLink = shareLinkRepository.save(shareLink);
            
            logger.info("Share link generated successfully - Token: {}, Hash: {}", uniqueToken, credentialHash);
            return savedLink;
            
        } catch (Exception e) {
            logger.error("Failed to generate share link for credential: {}", credentialHash, e);
            throw new RuntimeException("Share link generation failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Deactivate a share link
     * @param token The share link token to deactivate
     * @return true if deactivated successfully, false if not found
     */
    @Transactional
    public boolean deactivateShareLink(String token) {
        Optional<ShareLink> shareLinkOpt = shareLinkRepository.findByUniqueToken(token);
        if (shareLinkOpt.isPresent()) {
            ShareLink shareLink = shareLinkOpt.get();
            shareLink.setIsActive(false);
            shareLinkRepository.save(shareLink);
            logger.info("Share link deactivated: {}", token);
            return true;
        }
        return false;
    }
    
    /**
     * Get verification history for a credential
     * @param credentialHash The credential's blockchain hash
     * @return List of verification attempts
     */
    public List<Verification> getVerificationHistory(String credentialHash) {
        return verificationRepository.findByBlockchainHashOrderByVerificationDateDesc(credentialHash);
    }
    
    /**
     * Get verification statistics for a credential
     * @param credentialHash The credential's blockchain hash
     * @return Array containing [total_attempts, successful_attempts]
     */
    public long[] getVerificationStatistics(String credentialHash) {
        long totalAttempts = verificationRepository.countByBlockchainHash(credentialHash);
        long successfulAttempts = verificationRepository.countByBlockchainHashAndIsValidOnChain(credentialHash, true);
        return new long[]{totalAttempts, successfulAttempts};
    }
    
    /**
     * Clean up expired share links
     * @return Number of links deactivated
     */
    @Transactional
    public int cleanupExpiredShareLinks() {
        int deactivated = shareLinkRepository.deactivateExpiredLinks(Instant.now());
        if (deactivated > 0) {
            logger.info("Deactivated {} expired share links", deactivated);
        }
        return deactivated;
    }
    
    // Private helper methods
    
    /**
     * Retrieve off-chain credential data by searching all university tables
     */
    private CredentialData retrieveOffChainData(String hash) {
        Optional<Credential> credentialOpt = findCredentialInAllUniversities(hash);
        return credentialOpt.map(Credential::getCredentialData).orElse(null);
    }
    
    /**
     * Find a credential in all university tables
     */
    private Optional<Credential> findCredentialInAllUniversities(String hash) {
        try {
            List<University> universities = universityRepository.findAll();
            for (University university : universities) {
                Optional<Credential> credentialOpt = credentialService.findCredentialByHash(hash, university.getShortCode());
                if (credentialOpt.isPresent()) {
                    return credentialOpt;
                }
            }
        } catch (Exception e) {
            logger.error("Error searching for credential in university tables", e);
        }
        return Optional.empty();
    }
    
    /**
     * Log verification attempt for audit purposes
     */
    private void logVerificationAttempt(String hash, Long verifierUserId, String ipAddress, boolean isValidOnChain) {
        try {
            Verification verification = new Verification(hash, isValidOnChain, ipAddress);
            if (verifierUserId != null) {
                // Note: In a real implementation, you'd fetch the OperationalUser entity
                // For now, we'll leave it null as it's optional
            }
            
            verificationRepository.save(verification);
            logger.debug("Verification attempt logged for hash: {}", hash);
            
        } catch (Exception e) {
            logger.error("Failed to log verification attempt", e);
        }
    }
    
    /**
     * Get university name by short code
     */
    private String getUniversityName(String universityShortCode) {
        try {
            Optional<University> universityOpt = universityRepository.findByShortCode(universityShortCode);
            return universityOpt.map(University::getName).orElse("Unknown University");
        } catch (Exception e) {
            logger.warn("Failed to retrieve university name for short code: {}", universityShortCode, e);
            return "Unknown University";
        }
    }

    /**
     * Generate a unique token for share links
     */
    private String generateUniqueToken() {
        String token;
        int attempts = 0;
        do {
            token = generateRandomToken(32);
            attempts++;
            if (attempts > 10) {
                throw new RuntimeException("Failed to generate unique token after 10 attempts");
            }
        } while (shareLinkRepository.existsByUniqueToken(token));
        
        return token;
    }
    
    /**
     * Generate a random alphanumeric token
     */
    private String generateRandomToken(int length) {
        StringBuilder token = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            token.append(TOKEN_CHARS.charAt(SECURE_RANDOM.nextInt(TOKEN_CHARS.length())));
        }
        return token.toString();
    }
    
    /**
     * Validate hash format
     */
    private void validateHash(String hash) {
        if (hash == null || hash.trim().isEmpty()) {
            throw new IllegalArgumentException("Credential hash cannot be null or empty");
        }
        if (hash.length() != 64) {
            throw new IllegalArgumentException("Invalid hash length. Expected 64 characters for SHA-256 hash");
        }
        if (!hash.matches("^[a-fA-F0-9]+$")) {
            throw new IllegalArgumentException("Invalid hash format. Hash must contain only hexadecimal characters");
        }
    }
}