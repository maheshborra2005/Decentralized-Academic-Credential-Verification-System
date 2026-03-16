package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.Credential;
import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.entity.CredentialStatus;
import com.academic.credentialverification.entity.Student;
import com.academic.credentialverification.entity.UniversityInfo;
import com.academic.credentialverification.repository.DynamicCredentialRepository;
import com.academic.credentialverification.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Test class for the new verification approach without blockchain hash storage in MySQL
 */
@ExtendWith(MockitoExtension.class)
public class NewVerificationApproachTest {

    @Mock
    private DynamicCredentialRepository dynamicCredentialRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private BlockchainService blockchainService;

    @InjectMocks
    private CredentialService credentialService;

    @Test
    public void testVerifyCredentialIntegrity_Success() {
        // Arrange
        Long credentialId = 1L;
        String universityShortCode = "TU";
        
        // Create test credential data
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName("John Doe");
        credentialData.setStudentID("12345");
        credentialData.setDegreeProgram("Computer Science");
        credentialData.setUniqueCredentialID("CRED-001");
        
        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName("Tech University");
        universityInfo.setShortCode("TU");
        credentialData.setIssuingUniversity(universityInfo);
        
        // Create test credential
        Credential credential = new Credential();
        credential.setCredentialId(credentialId);
        credential.setOfficialRegId("REG-001");
        credential.setCredentialData(credentialData);
        credential.setIssueDate(LocalDate.now());
        credential.setStatus(CredentialStatus.ISSUED);
        credential.setBlockchainTxHash("0x123abc");
        
        // Mock repository response
        when(dynamicCredentialRepository.findByIdAndUniversity(credentialId, universityShortCode))
            .thenReturn(Optional.of(credential));
        
        // Calculate expected hash
        String expectedHash = credentialService.generateCredentialHash(credentialData);
        
        // Mock blockchain service response
        when(blockchainService.getCredentialHashFromTransaction("0x123abc"))
            .thenReturn(expectedHash);
        
        // Act
        CredentialService.VerificationResult result = credentialService.verifyCredentialIntegrity(credentialId, universityShortCode);
        
        // Assert
        assertTrue(result.isValid());
        assertEquals("Credential verified - data integrity confirmed", result.getMessage());
        assertEquals(expectedHash, result.getCurrentHash());
        assertEquals(expectedHash, result.getBlockchainHash());
        assertEquals("0x123abc", result.getTransactionHash());
    }

    @Test
    public void testVerifyCredentialIntegrity_DataModified() {
        // Arrange
        Long credentialId = 1L;
        String universityShortCode = "TU";
        
        // Create test credential data
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName("John Doe");
        credentialData.setStudentID("12345");
        credentialData.setDegreeProgram("Computer Science");
        credentialData.setUniqueCredentialID("CRED-001");
        
        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName("Tech University");
        universityInfo.setShortCode("TU");
        credentialData.setIssuingUniversity(universityInfo);
        
        // Create test credential
        Credential credential = new Credential();
        credential.setCredentialId(credentialId);
        credential.setOfficialRegId("REG-001");
        credential.setCredentialData(credentialData);
        credential.setIssueDate(LocalDate.now());
        credential.setStatus(CredentialStatus.ISSUED);
        credential.setBlockchainTxHash("0x123abc");
        
        // Mock repository response
        when(dynamicCredentialRepository.findByIdAndUniversity(credentialId, universityShortCode))
            .thenReturn(Optional.of(credential));
        
        // Calculate current hash
        String currentHash = credentialService.generateCredentialHash(credentialData);
        
        // Mock blockchain service to return different hash (simulating data modification)
        String blockchainHash = "different_hash_indicating_modification";
        when(blockchainService.getCredentialHashFromTransaction("0x123abc"))
            .thenReturn(blockchainHash);
        
        // Act
        CredentialService.VerificationResult result = credentialService.verifyCredentialIntegrity(credentialId, universityShortCode);
        
        // Assert
        assertFalse(result.isValid());
        assertEquals("Credential verification failed - data has been modified", result.getMessage());
        assertEquals(currentHash, result.getCurrentHash());
        assertEquals(blockchainHash, result.getBlockchainHash());
        assertEquals("0x123abc", result.getTransactionHash());
    }

    @Test
    public void testVerifyCredentialIntegrity_CredentialNotFound() {
        // Arrange
        Long credentialId = 999L;
        String universityShortCode = "TU";
        
        // Mock repository to return empty
        when(dynamicCredentialRepository.findByIdAndUniversity(credentialId, universityShortCode))
            .thenReturn(Optional.empty());
        
        // Act
        CredentialService.VerificationResult result = credentialService.verifyCredentialIntegrity(credentialId, universityShortCode);
        
        // Assert
        assertFalse(result.isValid());
        assertEquals("Credential not found in database", result.getMessage());
        assertNull(result.getCurrentHash());
        assertNull(result.getBlockchainHash());
        assertNull(result.getTransactionHash());
    }

    @Test
    public void testVerifyCredentialByRegId_Success() {
        // Arrange
        String officialRegId = "REG-001";
        String universityShortCode = "TU";
        
        // Create test credential data
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName("John Doe");
        credentialData.setStudentID("12345");
        credentialData.setDegreeProgram("Computer Science");
        credentialData.setUniqueCredentialID("CRED-001");
        
        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName("Tech University");
        universityInfo.setShortCode("TU");
        credentialData.setIssuingUniversity(universityInfo);
        
        // Create test credential
        Credential credential = new Credential();
        credential.setCredentialId(1L);
        credential.setOfficialRegId(officialRegId);
        credential.setCredentialData(credentialData);
        credential.setIssueDate(LocalDate.now());
        credential.setStatus(CredentialStatus.ISSUED);
        credential.setBlockchainTxHash("0x123abc");
        
        // Mock repository responses
        when(dynamicCredentialRepository.findByOfficialRegId(officialRegId, universityShortCode))
            .thenReturn(Optional.of(credential));
        when(dynamicCredentialRepository.findByIdAndUniversity(1L, universityShortCode))
            .thenReturn(Optional.of(credential));
        
        // Calculate expected hash
        String expectedHash = credentialService.generateCredentialHash(credentialData);
        
        // Mock blockchain service response
        when(blockchainService.getCredentialHashFromTransaction("0x123abc"))
            .thenReturn(expectedHash);
        
        // Act
        CredentialService.VerificationResult result = credentialService.verifyCredentialByRegId(officialRegId, universityShortCode);
        
        // Assert
        assertTrue(result.isValid());
        assertEquals("Credential verified - data integrity confirmed", result.getMessage());
        assertEquals(expectedHash, result.getCurrentHash());
        assertEquals(expectedHash, result.getBlockchainHash());
        assertEquals("0x123abc", result.getTransactionHash());
    }

    @Test
    public void testGenerateCredentialHash_Consistency() {
        // Arrange
        CredentialData credentialData1 = new CredentialData();
        credentialData1.setStudentName("John Doe");
        credentialData1.setStudentID("12345");
        credentialData1.setDegreeProgram("Computer Science");
        credentialData1.setUniqueCredentialID("CRED-001");
        
        CredentialData credentialData2 = new CredentialData();
        credentialData2.setStudentName("John Doe");
        credentialData2.setStudentID("12345");
        credentialData2.setDegreeProgram("Computer Science");
        credentialData2.setUniqueCredentialID("CRED-001");
        
        // Act
        String hash1 = credentialService.generateCredentialHash(credentialData1);
        String hash2 = credentialService.generateCredentialHash(credentialData2);
        
        // Assert
        assertEquals(hash1, hash2, "Identical credential data should produce identical hashes");
        assertNotNull(hash1);
        assertTrue(hash1.length() > 0);
    }

    @Test
    public void testGenerateCredentialHash_Different() {
        // Arrange
        CredentialData credentialData1 = new CredentialData();
        credentialData1.setStudentName("John Doe");
        credentialData1.setStudentID("12345");
        credentialData1.setDegreeProgram("Computer Science");
        credentialData1.setUniqueCredentialID("CRED-001");
        
        CredentialData credentialData2 = new CredentialData();
        credentialData2.setStudentName("Jane Smith");
        credentialData2.setStudentID("67890");
        credentialData2.setDegreeProgram("Mathematics");
        credentialData2.setUniqueCredentialID("CRED-002");
        
        // Act
        String hash1 = credentialService.generateCredentialHash(credentialData1);
        String hash2 = credentialService.generateCredentialHash(credentialData2);
        
        // Assert
        assertNotEquals(hash1, hash2, "Different credential data should produce different hashes");
    }
}