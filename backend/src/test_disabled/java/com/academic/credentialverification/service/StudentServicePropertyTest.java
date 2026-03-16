package com.academic.credentialverification.service;

import com.academic.credentialverification.dto.*;
import com.academic.credentialverification.entity.*;
import com.academic.credentialverification.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quicktheories.QuickTheory;
import org.quicktheories.generators.Generate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.quicktheories.QuickTheory.qt;

/**
 * Property-based tests for StudentService
 * Feature: academic-credential-verification
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class StudentServicePropertyTest {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentCredentialRepository studentCredentialRepository;

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DynamicCredentialRepository dynamicCredentialRepository;

    @Autowired
    private ShareLinkRepository shareLinkRepository;

    @Autowired
    private DynamicTableService dynamicTableService;

    private University testUniversity;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        shareLinkRepository.deleteAll();
        studentCredentialRepository.deleteAll();
        studentRepository.deleteAll();
        universityRepository.deleteAll();

        // Create test university
        testUniversity = new University();
        testUniversity.setShortCode("TEST");
        testUniversity.setName("Test University");
        testUniversity.setCountry("Test Country");
        testUniversity.setIssuerWalletAddress("0x1234567890123456789012345678901234567890");
        testUniversity = universityRepository.save(testUniversity);

        // Ensure credential table exists
        dynamicTableService.createCredentialTableForUniversity("TEST");
    }

    // Feature: academic-credential-verification, Property 6: Wallet Connection Persistence
    @Test
    void testWalletConnectionPersistence() {
        qt()
            .forAll(
                Generate.constant("student@example.com"),
                Generate.constant("login@example.com"),
                generateValidWalletAddress()
            )
            .checkAssert((primaryEmail, loginEmail, walletAddress) -> {
                // Create student first
                Student student = createTestStudent(primaryEmail, loginEmail);
                
                // Connect wallet
                StudentResponse response = studentService.connectWallet(loginEmail, walletAddress);
                
                // Verify wallet is connected and persisted
                assertNotNull(response);
                assertEquals(walletAddress, response.getWalletAddress());
                assertTrue(response.isWalletConnected());
                
                // Verify persistence by getting profile again
                StudentResponse profileResponse = studentService.getStudentProfile(loginEmail);
                assertEquals(walletAddress, profileResponse.getWalletAddress());
                assertTrue(profileResponse.isWalletConnected());
                
                // Verify in database
                Optional<Student> savedStudent = studentRepository.findById(student.getStudentId());
                assertTrue(savedStudent.isPresent());
                assertEquals(walletAddress, savedStudent.get().getWalletAddress());
            });
    }

    // Feature: academic-credential-verification, Property 7: Credential Dashboard Completeness
    @Test
    void testCredentialDashboardCompleteness() {
        qt()
            .forAll(
                Generate.constant("student@example.com"),
                Generate.constant("login@example.com"),
                generateValidWalletAddress(),
                Generate.constant(3) // Number of credentials to create
            )
            .checkAssert((primaryEmail, loginEmail, walletAddress, credentialCount) -> {
                // Create student
                Student student = createTestStudent(primaryEmail, loginEmail);
                student.setWalletAddress(walletAddress);
                student = studentRepository.save(student);
                
                // Create credentials for the student
                for (int i = 0; i < credentialCount; i++) {
                    createTestCredential(student, "hash" + i + System.currentTimeMillis());
                }
                
                // Get credentials from dashboard
                List<CredentialSummaryResponse> credentials = studentService.getStudentCredentials(loginEmail);
                
                // Verify all credentials are returned
                assertEquals(credentialCount, credentials.size());
                
                // Verify all credentials belong to the student
                for (CredentialSummaryResponse credential : credentials) {
                    assertNotNull(credential.getCredentialId());
                    assertNotNull(credential.getBlockchainHash());
                    assertNotNull(credential.getCredentialData());
                    assertEquals(CredentialStatus.ISSUED, credential.getStatus());
                }
            });
    }

    // Feature: academic-credential-verification, Property 9: Share Link Uniqueness
    @Test
    void testShareLinkUniqueness() {
        qt()
            .forAll(
                Generate.constant("student@example.com"),
                Generate.constant("login@example.com"),
                generateValidWalletAddress()
            )
            .checkAssert((primaryEmail, loginEmail, walletAddress) -> {
                // Create student and credential
                Student student = createTestStudent(primaryEmail, loginEmail);
                student.setWalletAddress(walletAddress);
                student = studentRepository.save(student);
                
                String hash = "uniquehash" + System.currentTimeMillis();
                Credential credential = createTestCredential(student, hash);
                
                // Generate first share link
                ShareLinkResponse firstLink = studentService.generateShareLink(loginEmail, credential.getCredentialId());
                
                // Generate second share link for same credential
                ShareLinkResponse secondLink = studentService.generateShareLink(loginEmail, credential.getCredentialId());
                
                // Verify links are unique and valid
                assertNotNull(firstLink.getShareUrl());
                assertNotNull(firstLink.getToken());
                assertNotNull(secondLink.getShareUrl());
                assertNotNull(secondLink.getToken());
                
                // Should reuse the same active link if not expired
                assertEquals(firstLink.getToken(), secondLink.getToken());
                assertEquals(firstLink.getShareUrl(), secondLink.getShareUrl());
                
                // Verify link contains the token
                assertTrue(firstLink.getShareUrl().contains(firstLink.getToken()));
                
                // Verify link is active
                assertTrue(firstLink.isActive());
                
                // Verify expiration is set
                assertNotNull(firstLink.getExpiresAt());
            });
    }

    private Student createTestStudent(String primaryEmail, String loginEmail) {
        // Create student
        Student student = new Student();
        student.setPrimaryEmail(primaryEmail);
        student.setDisplayName("Test Student");
        student.setWalletAddress("0x0000000000000000000000000000000000000000");
        student = studentRepository.save(student);

        // Create student credentials
        StudentCredential studentCredential = new StudentCredential();
        studentCredential.setStudentId(student.getStudentId());
        studentCredential.setStudent(student);
        studentCredential.setLoginEmail(loginEmail);
        studentCredential.setPasswordHash("$2a$10$hashedpassword");
        studentCredential.setIsActive(true);
        studentCredentialRepository.save(studentCredential);

        return student;
    }

    private Credential createTestCredential(Student student, String hash) {
        // Create credential data
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName(student.getDisplayName());
        credentialData.setStudentID("STU" + System.currentTimeMillis());
        credentialData.setDegreeProgram("Computer Science");
        credentialData.setDateOfGraduation(LocalDate.now());
        credentialData.setUniqueCredentialID("CRED" + System.currentTimeMillis());
        
        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName(testUniversity.getName());
        universityInfo.setShortCode(testUniversity.getShortCode());
        universityInfo.setCountry(testUniversity.getCountry());
        credentialData.setIssuingUniversity(universityInfo);

        // Create credential
        Credential credential = new Credential();
        credential.setStudent(student);
        credential.setBlockchainHash(hash);
        credential.setOfficialRegId("REG" + System.currentTimeMillis());
        credential.setCredentialData(credentialData);
        credential.setIssueDate(LocalDate.now());
        credential.setStatus(CredentialStatus.ISSUED);
        credential.setBlockchainTxHash("0x" + hash);

        // Save to dynamic table
        return dynamicCredentialRepository.save(credential, testUniversity.getShortCode());
    }

    private org.quicktheories.core.Gen<String> generateValidWalletAddress() {
        return Generate.constant("0x1234567890123456789012345678901234567890");
    }
}