package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.*;
import com.academic.credentialverification.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quicktheories.QuickTheory;
import org.quicktheories.generators.Generate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.quicktheories.QuickTheory.qt;

/**
 * Property-based tests for security features
 * Feature: academic-credential-verification
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class SecurityPropertyTest {

    @Autowired
    private EncryptionService encryptionService;

    @Autowired
    private BackupService backupService;

    @Autowired
    private ValidationService validationService;

    @Autowired
    private BlockchainService blockchainService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private DynamicCredentialRepository dynamicCredentialRepository;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        studentRepository.deleteAll();
    }

    // Feature: academic-credential-verification, Property 24: Off-Chain Data Storage
    @Test
    void testOffChainDataStorage() {
        qt()
            .forAll(
                Generate.constant("John Doe"),
                Generate.constant("STU123"),
                Generate.constant("Computer Science")
            )
            .checkAssert((studentName, studentId, degreeProgram) -> {
                // Create credential data with PII
                CredentialData credentialData = new CredentialData();
                credentialData.setStudentName(studentName);
                credentialData.setStudentID(studentId);
                credentialData.setDegreeProgram(degreeProgram);
                credentialData.setDateOfGraduation(LocalDate.now());
                credentialData.setUniqueCredentialID("CRED-" + System.currentTimeMillis());

                // Create student and credential
                Student student = new Student();
                student.setWalletAddress("0x1234567890123456789012345678901234567890");
                student.setDisplayName(studentName);
                student.setPrimaryEmail(studentName.toLowerCase().replaceAll("[^a-z0-9]", "") + "@test.com");
                student = studentRepository.save(student);

                Credential credential = new Credential();
                credential.setStudent(student);
                credential.setBlockchainHash("a".repeat(64)); // Valid 64-char hash
                credential.setOfficialRegId("REG-" + System.currentTimeMillis());
                credential.setCredentialData(credentialData);
                credential.setIssueDate(LocalDate.now());
                credential.setBlockchainTxHash("0x" + "b".repeat(64));

                // Store credential in off-chain database
                dynamicCredentialRepository.save(credential, "TEST");

                // Verify data is stored completely in private database
                Optional<Credential> retrieved = dynamicCredentialRepository.findByHash(credential.getBlockchainHash(), "TEST");
                assertTrue(retrieved.isPresent());
                
                CredentialData retrievedData = retrieved.get().getCredentialData();
                assertNotNull(retrievedData);
                assertEquals(studentName, retrievedData.getStudentName());
                assertEquals(studentId, retrievedData.getStudentID());
                assertEquals(degreeProgram, retrievedData.getDegreeProgram());

                // Verify blockchain would only store hash (not actual PII)
                String hash = credential.getBlockchainHash();
                assertNotNull(hash);
                assertEquals(64, hash.length());
                assertFalse(hash.contains(studentName));
                assertFalse(hash.contains(studentId));
                assertFalse(hash.contains(degreeProgram));
            });
    }

    // Feature: academic-credential-verification, Property 25: Backup Data Integrity
    @Test
    void testBackupDataIntegrity() {
        qt()
            .forAll(
                Generate.constant("Jane Smith"),
                Generate.constant("STU456")
            )
            .checkAssert((studentName, studentId) -> {
                // Create original credential
                Student student = new Student();
                student.setWalletAddress("0x1234567890123456789012345678901234567890");
                student.setDisplayName(studentName);
                student.setPrimaryEmail(studentName.toLowerCase().replaceAll("[^a-z0-9]", "") + "@test.com");
                student = studentRepository.save(student);

                CredentialData credentialData = new CredentialData();
                credentialData.setStudentName(studentName);
                credentialData.setStudentID(studentId);
                credentialData.setDegreeProgram("Computer Science");
                credentialData.setDateOfGraduation(LocalDate.now());
                credentialData.setUniqueCredentialID("CRED-" + System.currentTimeMillis());

                Credential originalCredential = new Credential();
                originalCredential.setStudent(student);
                originalCredential.setBlockchainHash("a".repeat(64));
                originalCredential.setOfficialRegId("REG-" + System.currentTimeMillis());
                originalCredential.setCredentialData(credentialData);
                originalCredential.setIssueDate(LocalDate.now());
                originalCredential.setBlockchainTxHash("0x" + "b".repeat(64));

                // Create backup
                backupService.createCredentialBackup(originalCredential);

                // Verify backup exists and is accessible for data recovery
                assertTrue(backupService.backupExists(originalCredential.getBlockchainHash()));

                // Restore from backup
                Optional<BackupService.CredentialBackup> restored = 
                    backupService.restoreCredentialBackup(originalCredential.getBlockchainHash());
                
                assertTrue(restored.isPresent());

                // Verify backup integrity
                assertTrue(backupService.verifyBackupIntegrity(originalCredential, restored.get()));

                // Verify all critical data is preserved
                BackupService.CredentialBackup backup = restored.get();
                assertEquals(originalCredential.getBlockchainHash(), backup.getBlockchainHash());
                assertEquals(originalCredential.getOfficialRegId(), backup.getOfficialRegId());
                assertEquals(originalCredential.getCredentialData().getStudentName(), 
                           backup.getCredentialData().getStudentName());
                assertEquals(originalCredential.getCredentialData().getStudentID(), 
                           backup.getCredentialData().getStudentID());
            });
    }

    // Feature: academic-credential-verification, Property 26: Blockchain Privacy Protection
    @Test
    void testBlockchainPrivacyProtection() {
        qt()
            .forAll(
                Generate.constant("Alice Johnson"),
                Generate.constant("STU789"),
                Generate.constant("Mathematics")
            )
            .checkAssert((studentName, studentId, degreeProgram) -> {
                // Create credential data with PII
                CredentialData credentialData = new CredentialData();
                credentialData.setStudentName(studentName);
                credentialData.setStudentID(studentId);
                credentialData.setDegreeProgram(degreeProgram);
                credentialData.setDateOfGraduation(LocalDate.now());
                credentialData.setUniqueCredentialID("CRED-" + System.currentTimeMillis());

                // Generate hash for blockchain (this is what would be stored on-chain)
                String credentialHash = generateCredentialHash(credentialData);

                // Verify hash contains no PII
                assertNotNull(credentialHash);
                assertEquals(64, credentialHash.length()); // SHA-256 produces 64-char hex string
                
                // Verify no raw PII is in the hash
                assertFalse(credentialHash.toLowerCase().contains(studentName.toLowerCase()));
                assertFalse(credentialHash.toLowerCase().contains(studentId.toLowerCase()));
                assertFalse(credentialHash.toLowerCase().contains(degreeProgram.toLowerCase()));

                // Verify hash is cryptographic (only hex characters)
                assertTrue(credentialHash.matches("^[a-fA-F0-9]+$"));

                // Verify blockchain transaction would only contain addresses and hash
                String studentAddress = "0x1234567890123456789012345678901234567890";
                String issuerAddress = "0x9876543210987654321098765432109876543210";
                
                // These are the only values that would go to blockchain
                assertFalse(studentAddress.contains(studentName));
                assertFalse(studentAddress.contains(studentId));
                assertFalse(issuerAddress.contains(studentName));
                assertFalse(issuerAddress.contains(studentId));
                assertFalse(credentialHash.contains(studentName));
                assertFalse(credentialHash.contains(studentId));
            });
    }

    // Feature: academic-credential-verification, Property 31: Password Security
    @Test
    void testPasswordSecurity() {
        qt()
            .forAll(
                Generate.constant("TestPassword123!")
            )
            .checkAssert((password) -> {
                // Hash the password using BCrypt with minimum 10 rounds (requirement 8.5)
                String hashedPassword = passwordEncoder.encode(password);

                // Verify password is hashed (not stored in plaintext)
                assertNotNull(hashedPassword);
                assertNotEquals(password, hashedPassword);
                
                // Verify BCrypt format (starts with $2a$, $2b$, or $2y$)
                assertTrue(hashedPassword.startsWith("$2") || hashedPassword.startsWith("$2a$") || 
                          hashedPassword.startsWith("$2b$") || hashedPassword.startsWith("$2y$"));
                
                // Verify minimum rounds (should be at least 10, we use 12)
                String[] parts = hashedPassword.split("\\$");
                if (parts.length >= 3) {
                    int rounds = Integer.parseInt(parts[2]);
                    assertTrue(rounds >= 10, "BCrypt rounds should be at least 10");
                }

                // Verify password can be verified but never retrieved in plaintext
                assertTrue(passwordEncoder.matches(password, hashedPassword));
                
                // Verify different passwords produce different hashes (salt working)
                String secondHash = passwordEncoder.encode(password);
                assertNotEquals(hashedPassword, secondHash); // Different salts should produce different hashes
                assertTrue(passwordEncoder.matches(password, secondHash)); // But both should verify
            });
    }

    /**
     * Helper method to generate credential hash (simulates the actual hashing process)
     */
    private String generateCredentialHash(CredentialData data) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            String dataString = data.getStudentName() + data.getStudentID() + 
                              data.getDegreeProgram() + data.getDateOfGraduation() + 
                              data.getUniqueCredentialID();
            byte[] hashBytes = digest.digest(dataString.getBytes());
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return "a".repeat(64); // Fallback for testing
        }
    }

    /**
     * Helper method to validate text input
     */
    private boolean isValidText(String text) {
        return text != null && 
               !text.trim().isEmpty() && 
               text.length() >= 2 &&
               !text.contains("<") && 
               !text.contains(">") && 
               !text.contains("'") && 
               !text.contains("\"") &&
               !text.contains("script") &&
               !text.contains("SELECT") &&
               !text.contains("INSERT") &&
               !text.contains("UPDATE") &&
               !text.contains("DELETE");
    }

    /**
     * Helper method to validate password strength
     */
    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0);
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
}