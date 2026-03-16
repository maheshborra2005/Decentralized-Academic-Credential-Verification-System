package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.Credential;
import com.academic.credentialverification.entity.CredentialData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Service for creating secure backups of credential documents
 * Ensures data recovery capabilities while maintaining security
 */
@Service
public class BackupService {

    private static final Logger logger = LoggerFactory.getLogger(BackupService.class);
    
    private final EncryptionService encryptionService;
    private final ObjectMapper objectMapper;
    private final Path backupDirectory;
    private final boolean encryptBackups;

    @Autowired
    public BackupService(
            EncryptionService encryptionService,
            ObjectMapper objectMapper,
            @Value("${backup.directory:./backups}") String backupDirectoryPath,
            @Value("${backup.encrypt:true}") boolean encryptBackups) {
        
        this.encryptionService = encryptionService;
        this.objectMapper = objectMapper;
        this.encryptBackups = encryptBackups;
        this.backupDirectory = Paths.get(backupDirectoryPath);
        
        initializeBackupDirectory();
    }

    /**
     * Create a secure backup of credential data
     * @param credential The credential to backup
     * @return Path to the backup file
     */
    public Path createCredentialBackup(Credential credential) {
        if (credential == null) {
            throw new IllegalArgumentException("Credential cannot be null");
        }

        try {
            // Calculate current hash for backup identification
            String currentHash = calculateCredentialHash(credential.getCredentialData());
            
            // Create backup data structure
            CredentialBackup backup = new CredentialBackup(
                credential.getCredentialId(),
                currentHash,
                credential.getCredentialData().getOfficialRegId(),
                credential.getCredentialData(),
                credential.getIssueDate(),
                credential.getStatus(),
                credential.getBlockchainTxHash(),
                credential.getRevokedTxHash(),
                credential.getCreatedAt(),
                Instant.now()
            );

            // Serialize to JSON
            String jsonData = objectMapper.writeValueAsString(backup);

            // Encrypt if enabled
            String finalData = encryptBackups ? encryptionService.encrypt(jsonData) : jsonData;

            // Generate backup filename using credential ID
            String filename = generateBackupFilename(credential.getCredentialId());
            Path backupPath = backupDirectory.resolve(filename);

            // Write to file
            Files.write(backupPath, finalData.getBytes(), 
                       StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);

            logger.info("Created backup for credential ID {} at {}", credential.getCredentialId(), backupPath);
            return backupPath;

        } catch (Exception e) {
            logger.error("Failed to create backup for credential ID {}", credential.getCredentialId(), e);
            throw new RuntimeException("Backup creation failed", e);
        }
    }

    /**
     * Restore credential data from backup
     * @param credentialId The ID of the credential to restore
     * @return Optional containing the restored credential data
     */
    public Optional<CredentialBackup> restoreCredentialBackup(Long credentialId) {
        if (credentialId == null) {
            throw new IllegalArgumentException("Credential ID cannot be null");
        }

        try {
            String filename = generateBackupFilename(credentialId);
            Path backupPath = backupDirectory.resolve(filename);

            if (!Files.exists(backupPath)) {
                logger.warn("Backup file not found for credential ID {}", credentialId);
                return Optional.empty();
            }

            // Read backup file
            String fileData = Files.readString(backupPath);

            // Decrypt if needed
            String jsonData = encryptBackups ? encryptionService.decrypt(fileData) : fileData;

            // Deserialize from JSON
            CredentialBackup backup = objectMapper.readValue(jsonData, CredentialBackup.class);

            logger.info("Restored backup for credential ID {}", credentialId);
            return Optional.of(backup);

        } catch (Exception e) {
            logger.error("Failed to restore backup for credential ID {}", credentialId, e);
            return Optional.empty();
        }
    }

    /**
     * Legacy method - restore credential data from backup by hash
     * @param credentialHash The hash of the credential to restore
     * @return Optional containing the restored credential data
     */
    @Deprecated
    public Optional<CredentialBackup> restoreCredentialBackupByHash(String credentialHash) {
        if (credentialHash == null || credentialHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Credential hash cannot be null or empty");
        }

        try {
            String filename = generateBackupFilenameByHash(credentialHash);
            Path backupPath = backupDirectory.resolve(filename);

            if (!Files.exists(backupPath)) {
                logger.warn("Backup file not found for credential hash {}", credentialHash);
                return Optional.empty();
            }

            // Read backup file
            String fileData = Files.readString(backupPath);

            // Decrypt if needed
            String jsonData = encryptBackups ? encryptionService.decrypt(fileData) : fileData;

            // Deserialize from JSON
            CredentialBackup backup = objectMapper.readValue(jsonData, CredentialBackup.class);

            logger.info("Restored backup for credential hash {}", credentialHash);
            return Optional.of(backup);

        } catch (Exception e) {
            logger.error("Failed to restore backup for credential hash {}", credentialHash, e);
            return Optional.empty();
        }
    }

    /**
     * Verify backup integrity by comparing with original data
     * @param credential Original credential
     * @param backup Restored backup data
     * @return true if backup matches original data
     */
    public boolean verifyBackupIntegrity(Credential credential, CredentialBackup backup) {
        if (credential == null || backup == null) {
            return false;
        }

        try {
            // Compare critical fields
            boolean idMatch = credential.getCredentialId().equals(backup.getCredentialId());
            boolean regIdMatch = credential.getCredentialData().getOfficialRegId().equals(backup.getOfficialRegId());
            boolean dataMatch = credential.getCredentialData().equals(backup.getCredentialData());
            boolean dateMatch = credential.getIssueDate().equals(backup.getIssueDate());
            boolean statusMatch = credential.getStatus().equals(backup.getStatus());
            boolean txHashMatch = credential.getBlockchainTxHash().equals(backup.getBlockchainTxHash());

            // Verify current hash matches backup hash
            String currentHash = calculateCredentialHash(credential.getCredentialData());
            boolean hashMatch = currentHash.equals(backup.getCurrentHash());

            boolean isValid = idMatch && regIdMatch && dataMatch && dateMatch && statusMatch && txHashMatch && hashMatch;

            if (!isValid) {
                logger.warn("Backup integrity check failed for credential ID {}", credential.getCredentialId());
            }

            return isValid;

        } catch (Exception e) {
            logger.error("Failed to verify backup integrity for credential ID {}", credential.getCredentialId(), e);
            return false;
        }
    }

    /**
     * Check if a backup exists for the given credential ID
     * @param credentialId The credential ID to check
     * @return true if backup exists
     */
    public boolean backupExists(Long credentialId) {
        if (credentialId == null) {
            return false;
        }

        String filename = generateBackupFilename(credentialId);
        Path backupPath = backupDirectory.resolve(filename);
        return Files.exists(backupPath);
    }

    /**
     * Delete backup file for the given credential ID
     * @param credentialId The credential ID
     * @return true if backup was deleted successfully
     */
    public boolean deleteBackup(Long credentialId) {
        if (credentialId == null) {
            return false;
        }

        try {
            String filename = generateBackupFilename(credentialId);
            Path backupPath = backupDirectory.resolve(filename);
            
            if (Files.exists(backupPath)) {
                Files.delete(backupPath);
                logger.info("Deleted backup for credential ID {}", credentialId);
                return true;
            }
            
            return false;

        } catch (Exception e) {
            logger.error("Failed to delete backup for credential ID {}", credentialId, e);
            return false;
        }
    }

    /**
     * Legacy methods for backward compatibility
     */
    @Deprecated
    public boolean backupExistsByHash(String credentialHash) {
        if (credentialHash == null || credentialHash.trim().isEmpty()) {
            return false;
        }

        String filename = generateBackupFilenameByHash(credentialHash);
        Path backupPath = backupDirectory.resolve(filename);
        return Files.exists(backupPath);
    }

    @Deprecated
    public boolean deleteBackupByHash(String credentialHash) {
        if (credentialHash == null || credentialHash.trim().isEmpty()) {
            return false;
        }

        try {
            String filename = generateBackupFilenameByHash(credentialHash);
            Path backupPath = backupDirectory.resolve(filename);
            
            if (Files.exists(backupPath)) {
                Files.delete(backupPath);
                logger.info("Deleted backup for credential hash {}", credentialHash);
                return true;
            }
            
            return false;

        } catch (Exception e) {
            logger.error("Failed to delete backup for credential hash {}", credentialHash, e);
            return false;
        }
    }

    /**
     * Initialize backup directory if it doesn't exist
     */
    private void initializeBackupDirectory() {
        try {
            if (!Files.exists(backupDirectory)) {
                Files.createDirectories(backupDirectory);
                logger.info("Created backup directory: {}", backupDirectory);
            }
        } catch (IOException e) {
            logger.error("Failed to create backup directory: {}", backupDirectory, e);
            throw new RuntimeException("Backup directory initialization failed", e);
        }
    }

    /**
     * Generate a secure filename for backup based on credential ID
     * @param credentialId The credential ID
     * @return Filename for the backup
     */
    private String generateBackupFilename(Long credentialId) {
        try {
            // Create a hash of the credential ID for filename (additional security)
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(credentialId.toString().getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return "credential_" + hexString.toString().substring(0, 16) + ".backup";
            
        } catch (Exception e) {
            logger.error("Failed to generate backup filename", e);
            // Fallback to simple filename
            return "credential_" + credentialId + ".backup";
        }
    }

    /**
     * Legacy method - generate filename by hash
     */
    @Deprecated
    private String generateBackupFilenameByHash(String credentialHash) {
        try {
            // Create a hash of the credential hash for filename (additional security)
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(credentialHash.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return "credential_" + hexString.toString().substring(0, 16) + ".backup";
            
        } catch (Exception e) {
            logger.error("Failed to generate backup filename", e);
            // Fallback to simple filename
            return "credential_" + credentialHash.substring(0, 16) + ".backup";
        }
    }

    /**
     * Calculate credential hash for backup purposes
     */
    private String calculateCredentialHash(CredentialData credentialData) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            
            // Create a consistent string representation of the credential data
            String dataString = createHashableString(credentialData);
            
            byte[] hashBytes = digest.digest(dataString.getBytes(StandardCharsets.UTF_8));
            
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
            logger.error("SHA-256 algorithm not available", e);
            throw new RuntimeException("Failed to generate credential hash", e);
        }
    }

    /**
     * Create a consistent string representation of credential data for hashing
     */
    private String createHashableString(CredentialData credentialData) {
        StringBuilder sb = new StringBuilder();
        
        // Add fields in a consistent order
        sb.append("studentName:").append(credentialData.getStudentName() != null ? credentialData.getStudentName() : "");
        sb.append("|studentID:").append(credentialData.getStudentID() != null ? credentialData.getStudentID() : "");
        sb.append("|degreeProgram:").append(credentialData.getDegreeProgram() != null ? credentialData.getDegreeProgram() : "");
        sb.append("|specialization:").append(credentialData.getSpecialization() != null ? credentialData.getSpecialization() : "");
        sb.append("|dateOfGraduation:").append(credentialData.getDateOfGraduation() != null ? credentialData.getDateOfGraduation().toString() : "");
        sb.append("|cumulativeGPA:").append(credentialData.getCgpa() != null ? credentialData.getCgpa().toString() : "");
        sb.append("|percentage:").append(credentialData.getPercentage() != null ? credentialData.getPercentage().toString() : "");
        sb.append("|gradingSystem:").append(credentialData.getGradingSystem() != null ? credentialData.getGradingSystem() : "");
        sb.append("|uniqueCredentialID:").append(credentialData.getUniqueCredentialID() != null ? credentialData.getUniqueCredentialID() : "");
        
        // Add university info
        if (credentialData.getIssuingUniversity() != null) {
            sb.append("|universityName:").append(credentialData.getIssuingUniversity().getName() != null ? credentialData.getIssuingUniversity().getName() : "");
            sb.append("|universityCountry:").append(credentialData.getIssuingUniversity().getCountry() != null ? credentialData.getIssuingUniversity().getCountry() : "");
        }
        
        // Add major courses (sorted for consistency)
        if (credentialData.getMajorCourses() != null && !credentialData.getMajorCourses().isEmpty()) {
            sb.append("|majorCourses:");
            credentialData.getMajorCourses().stream()
                .sorted()
                .forEach(course -> sb.append(course).append(","));
        }
        
        return sb.toString();
    }

    /**
     * Data class for credential backup
     */
    public static class CredentialBackup {
        private Long credentialId;
        private String currentHash; // Hash calculated at backup time
        private String officialRegId;
        private CredentialData credentialData;
        private java.time.LocalDate issueDate;
        private com.academic.credentialverification.entity.CredentialStatus status;
        private String blockchainTxHash;
        private String revokedTxHash;
        private Instant createdAt;
        private Instant backedUpAt;

        // Legacy field for backward compatibility
        @Deprecated
        private String blockchainHash;

        // Default constructor for Jackson
        public CredentialBackup() {}

        public CredentialBackup(Long credentialId, String currentHash, String officialRegId, CredentialData credentialData,
                               java.time.LocalDate issueDate, com.academic.credentialverification.entity.CredentialStatus status,
                               String blockchainTxHash, String revokedTxHash, Instant createdAt, Instant backedUpAt) {
            this.credentialId = credentialId;
            this.currentHash = currentHash;
            this.officialRegId = officialRegId;
            this.credentialData = credentialData;
            this.issueDate = issueDate;
            this.status = status;
            this.blockchainTxHash = blockchainTxHash;
            this.revokedTxHash = revokedTxHash;
            this.createdAt = createdAt;
            this.backedUpAt = backedUpAt;
        }

        // Legacy constructor for backward compatibility
        @Deprecated
        public CredentialBackup(String blockchainHash, String officialRegId, CredentialData credentialData,
                               java.time.LocalDate issueDate, com.academic.credentialverification.entity.CredentialStatus status,
                               String blockchainTxHash, String revokedTxHash, Instant createdAt, Instant backedUpAt) {
            this.blockchainHash = blockchainHash;
            this.officialRegId = officialRegId;
            this.credentialData = credentialData;
            this.issueDate = issueDate;
            this.status = status;
            this.blockchainTxHash = blockchainTxHash;
            this.revokedTxHash = revokedTxHash;
            this.createdAt = createdAt;
            this.backedUpAt = backedUpAt;
        }

        // Getters and setters
        public Long getCredentialId() { return credentialId; }
        public void setCredentialId(Long credentialId) { this.credentialId = credentialId; }

        public String getCurrentHash() { return currentHash; }
        public void setCurrentHash(String currentHash) { this.currentHash = currentHash; }

        @Deprecated
        public String getBlockchainHash() { return blockchainHash; }
        @Deprecated
        public void setBlockchainHash(String blockchainHash) { this.blockchainHash = blockchainHash; }

        public String getOfficialRegId() { return officialRegId; }
        public void setOfficialRegId(String officialRegId) { this.officialRegId = officialRegId; }

        public CredentialData getCredentialData() { return credentialData; }
        public void setCredentialData(CredentialData credentialData) { this.credentialData = credentialData; }

        public java.time.LocalDate getIssueDate() { return issueDate; }
        public void setIssueDate(java.time.LocalDate issueDate) { this.issueDate = issueDate; }

        public com.academic.credentialverification.entity.CredentialStatus getStatus() { return status; }
        public void setStatus(com.academic.credentialverification.entity.CredentialStatus status) { this.status = status; }

        public String getBlockchainTxHash() { return blockchainTxHash; }
        public void setBlockchainTxHash(String blockchainTxHash) { this.blockchainTxHash = blockchainTxHash; }

        public String getRevokedTxHash() { return revokedTxHash; }
        public void setRevokedTxHash(String revokedTxHash) { this.revokedTxHash = revokedTxHash; }

        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public Instant getBackedUpAt() { return backedUpAt; }
        public void setBackedUpAt(Instant backedUpAt) { this.backedUpAt = backedUpAt; }
    }
}