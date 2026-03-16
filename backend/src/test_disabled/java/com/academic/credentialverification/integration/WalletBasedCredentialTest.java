package com.academic.credentialverification.integration;

import com.academic.credentialverification.dto.CredentialRequest;
import com.academic.credentialverification.dto.CredentialResponse;
import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.entity.Student;
import com.academic.credentialverification.entity.University;
import com.academic.credentialverification.entity.UniversityInfo;
import com.academic.credentialverification.repository.StudentRepository;
import com.academic.credentialverification.repository.UniversityRepository;
import com.academic.credentialverification.service.CredentialService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for wallet-based credential issuance functionality
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class WalletBasedCredentialTest {

    @Autowired
    private CredentialService credentialService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UniversityRepository universityRepository;

    private Student testStudent;
    private University testUniversity;
    private final String TEST_WALLET_ADDRESS = "0x742d35Cc6634C0532925a3b8D4C0C8b3C2e1e416";
    private final String TEST_UNIVERSITY_CODE = "WTEST";

    @BeforeEach
    void setUp() {
        // Create test university
        testUniversity = new University();
        testUniversity.setName("Wallet Test University");
        testUniversity.setShortCode(TEST_UNIVERSITY_CODE);
        testUniversity.setCountry("Test Country");
        testUniversity.setIssuerWalletAddress("0x1234567890123456789012345678901234567890");
        testUniversity = universityRepository.save(testUniversity);

        // Create test student with wallet address
        testStudent = new Student();
        testStudent.setDisplayName("Test Student");
        testStudent.setPrimaryEmail("test@example.com");
        testStudent.setWalletAddress(TEST_WALLET_ADDRESS);
        testStudent = studentRepository.save(testStudent);
    }

    @Test
    void testWalletBasedCredentialIssuance() {
        // Create credential data
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName("Test Student");
        credentialData.setStudentID("WS001");
        credentialData.setDegreeProgram("Computer Science");
        credentialData.setSpecialization("Blockchain Technology");
        credentialData.setDateOfGraduation(LocalDate.now());
        credentialData.setCgpa(new BigDecimal("8.5"));
        credentialData.setGradingSystem("CGPA");
        credentialData.setUniqueCredentialID("WALLET-TEST-001");

        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName(testUniversity.getName());
        universityInfo.setShortCode(testUniversity.getShortCode());
        universityInfo.setCountry(testUniversity.getCountry());
        credentialData.setIssuingUniversity(universityInfo);

        // Create wallet-based credential request
        CredentialRequest request = new CredentialRequest();
        request.setStudentWalletAddress(TEST_WALLET_ADDRESS);
        request.setOfficialRegId("REG-WALLET-001");
        request.setCredentialData(credentialData);

        // Verify this is detected as wallet-based
        assertTrue(request.isWalletBased(), "Request should be detected as wallet-based");
        assertEquals(TEST_WALLET_ADDRESS, request.getPrimaryIdentifier(), "Primary identifier should be wallet address");

        // Issue credential using wallet-based method
        CredentialResponse response = credentialService.issueCredentialByWallet(request, TEST_UNIVERSITY_CODE);

        // Verify response
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getCredentialId(), "Credential ID should be generated");
        assertNotNull(response.getBlockchainHash(), "Blockchain hash should be generated");
        assertEquals("Credential issued successfully", response.getMessage(), "Success message should be returned");

        // Verify credential can be retrieved by wallet address
        var credentials = credentialService.getCredentialsForStudentByWalletAndUniversity(
            TEST_WALLET_ADDRESS, TEST_UNIVERSITY_CODE);
        
        assertEquals(1, credentials.size(), "Should have exactly one credential");
        assertEquals(response.getBlockchainHash(), credentials.get(0).getBlockchainHash(), 
                    "Retrieved credential should match issued credential");
        assertEquals(TEST_WALLET_ADDRESS, credentials.get(0).getToAddress(), 
                    "Credential should have correct to address");
        assertEquals(testUniversity.getIssuerWalletAddress(), credentials.get(0).getFromAddress(), 
                    "Credential should have correct from address");
    }

    @Test
    void testLegacyCredentialIssuanceStillWorks() {
        // Create credential data
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName("Test Student Legacy");
        credentialData.setStudentID("LS001");
        credentialData.setDegreeProgram("Mathematics");
        credentialData.setDateOfGraduation(LocalDate.now());
        credentialData.setCgpa(new BigDecimal("9.0"));
        credentialData.setGradingSystem("CGPA");
        credentialData.setUniqueCredentialID("LEGACY-TEST-001");

        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName(testUniversity.getName());
        universityInfo.setShortCode(testUniversity.getShortCode());
        universityInfo.setCountry(testUniversity.getCountry());
        credentialData.setIssuingUniversity(universityInfo);

        // Create legacy credential request (using student ID)
        CredentialRequest request = new CredentialRequest();
        request.setStudentId(testStudent.getStudentId());
        request.setOfficialRegId("REG-LEGACY-001");
        request.setCredentialData(credentialData);

        // Verify this is NOT detected as wallet-based
        assertFalse(request.isWalletBased(), "Request should NOT be detected as wallet-based");
        assertEquals(testStudent.getStudentId().toString(), request.getPrimaryIdentifier(), 
                    "Primary identifier should be student ID");

        // Issue credential using legacy method
        CredentialResponse response = credentialService.issueCredential(request, TEST_UNIVERSITY_CODE);

        // Verify response
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getCredentialId(), "Credential ID should be generated");
        assertNotNull(response.getBlockchainHash(), "Blockchain hash should be generated");
        assertEquals("Credential issued successfully", response.getMessage(), "Success message should be returned");

        // Verify credential can be retrieved by student ID (legacy method)
        var credentials = credentialService.getCredentialsForStudent(testStudent.getStudentId(), TEST_UNIVERSITY_CODE);
        
        assertEquals(1, credentials.size(), "Should have exactly one credential");
        assertEquals(response.getBlockchainHash(), credentials.get(0).getBlockchainHash(), 
                    "Retrieved credential should match issued credential");
    }

    @Test
    void testWalletBasedCredentialValidation() {
        // Test invalid wallet address
        CredentialRequest invalidRequest = new CredentialRequest();
        invalidRequest.setStudentWalletAddress("invalid-wallet-address");
        invalidRequest.setOfficialRegId("REG-INVALID-001");

        // This should fail validation at the DTO level (if validation annotations are processed)
        // or at the service level when trying to find the student
        assertThrows(Exception.class, () -> {
            credentialService.issueCredentialByWallet(invalidRequest, TEST_UNIVERSITY_CODE);
        }, "Should throw exception for invalid wallet address");

        // Test non-existent wallet address
        CredentialRequest nonExistentRequest = new CredentialRequest();
        nonExistentRequest.setStudentWalletAddress("0x9999999999999999999999999999999999999999");
        nonExistentRequest.setOfficialRegId("REG-NONEXISTENT-001");

        assertThrows(IllegalArgumentException.class, () -> {
            credentialService.issueCredentialByWallet(nonExistentRequest, TEST_UNIVERSITY_CODE);
        }, "Should throw exception for non-existent wallet address");
    }
}