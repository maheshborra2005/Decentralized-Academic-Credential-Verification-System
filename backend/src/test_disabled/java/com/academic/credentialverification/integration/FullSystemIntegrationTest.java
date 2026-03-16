package com.academic.credentialverification.integration;

import com.academic.credentialverification.dto.*;
import com.academic.credentialverification.entity.*;
import com.academic.credentialverification.repository.*;
import com.academic.credentialverification.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive integration tests covering complete user journeys
 * Tests the entire system from API endpoints through to database
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class FullSystemIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private OperationalUserRepository operationalUserRepository;

    @Autowired
    private DynamicCredentialRepository dynamicCredentialRepository;

    @Autowired
    private VerificationRepository verificationRepository;

    @Autowired
    private ShareLinkRepository shareLinkRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private CredentialService credentialService;

    @Autowired
    private VerificationService verificationService;

    @Autowired
    private DynamicTableService dynamicTableService;

    private University testUniversity;
    private Student testStudent;
    private OperationalUser testIssuer;
    private String issuerToken;
    private String studentToken;

    @BeforeEach
    void setUp() {
        // Create test university
        testUniversity = new University();
        testUniversity.setShortCode("TEST");
        testUniversity.setName("Test University");
        testUniversity.setCountry("USA");
        testUniversity.setIssuerWalletAddress("0x1234567890123456789012345678901234567890");
        testUniversity = universityRepository.save(testUniversity);

        // Create credential table for test university
        dynamicTableService.createCredentialTableForUniversity("TEST");

        // Create test student
        testStudent = new Student();
        testStudent.setWalletAddress("0x0987654321098765432109876543210987654321");
        testStudent.setDisplayName("John Doe");
        testStudent.setPrimaryEmail("john.doe@test.com");
        testStudent = studentRepository.save(testStudent);

        // Create student credentials for login
        StudentCredential studentCred = new StudentCredential();
        studentCred.setStudentId(testStudent.getStudentId());
        studentCred.setStudent(testStudent);
        studentCred.setLoginEmail("student@test.com");
        studentCred.setPasswordHash("$2a$12$hashedpassword"); // BCrypt hash for "password123"
        studentCred.setIsActive(true);

        // Create test issuer
        testIssuer = new OperationalUser();
        testIssuer.setEmail("issuer@test.com");
        testIssuer.setPasswordHash("$2a$12$hashedpassword"); // BCrypt hash for "password123"
        testIssuer.setRole(UserRole.ISSUER);
        testIssuer.setUniversity(testUniversity);
        testIssuer.setIsActive(true);
        testIssuer = operationalUserRepository.save(testIssuer);

        // Generate tokens for testing (simplified - in real tests you'd authenticate properly)
        issuerToken = "Bearer test-issuer-token";
        studentToken = "Bearer test-student-token";
    }

    @Test
    void testCompleteCredentialIssuanceWorkflow() throws Exception {
        // Test complete workflow: Issue credential -> Verify -> Generate share link -> Verify via link

        // Step 1: Issue a credential
        CredentialData credentialData = createTestCredentialData();
        CredentialRequest request = new CredentialRequest(
            testStudent.getStudentId(),
            "REG-001",
            credentialData
        );

        String requestJson = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/credentials/issue")
                .header("Authorization", issuerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.credentialId").exists())
                .andExpect(jsonPath("$.blockchainHash").exists())
                .andExpect(jsonPath("$.message").value("Credential issued successfully"));

        // Step 2: Verify the credential exists in database
        String hash = credentialService.generateCredentialHash(credentialData);
        assertTrue(credentialService.credentialExists(hash, "TEST"));

        // Step 3: Verify credential via API
        mockMvc.perform(get("/api/verify/credential/" + hash))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.status").value("VERIFIED"))
                .andExpect(jsonPath("$.credentialData.studentName").value("John Doe"));

        // Step 4: Generate share link
        mockMvc.perform(post("/api/student/credentials/" + hash + "/share-link")
                .header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shareUrl").exists())
                .andExpect(jsonPath("$.token").exists());

        // Step 5: Verify via share link
        // Get the share link token from database
        var shareLink = shareLinkRepository.findByBlockchainHash(hash);
        assertTrue(shareLink.isPresent());

        mockMvc.perform(get("/api/verify/link/" + shareLink.get().getUniqueToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.credentialData.studentName").value("John Doe"));

        // Step 6: Verify audit logs were created
        List<AuditLog> auditLogs = auditLogRepository.findAll();
        assertTrue(auditLogs.size() > 0);
        assertTrue(auditLogs.stream().anyMatch(log -> 
            log.getActionType().equals("CREDENTIAL_ISSUED")));
    }

    @Test
    void testBatchCredentialIssuanceWorkflow() throws Exception {
        // Test batch issuance workflow

        // Create test CSV content
        String csvContent = """
            studentName,studentID,degreeProgram,specialization,dateOfGraduation,cumulativeGPA,uniqueCredentialID
            Alice Smith,STU001,Computer Science,AI,2024-05-15,3.8,CRED-001
            Bob Johnson,STU002,Engineering,Mechanical,2024-05-15,3.6,CRED-002
            Carol Davis,STU003,Mathematics,Statistics,2024-05-15,3.9,CRED-003
            """;

        mockMvc.perform(multipart("/api/credentials/issue-batch")
                .file("file", csvContent.getBytes())
                .header("Authorization", issuerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCredentials").value(3))
                .andExpect(jsonPath("$.successfulCredentials").value(greaterThan(0)));

        // Verify credentials were created
        // Note: This would require proper CSV parsing implementation
    }

    @Test
    void testCredentialRevocationWorkflow() throws Exception {
        // Issue a credential first
        CredentialData credentialData = createTestCredentialData();
        CredentialRequest request = new CredentialRequest(
            testStudent.getStudentId(),
            "REG-002",
            credentialData
        );

        String hash = credentialService.generateCredentialHash(credentialData);
        
        // Issue credential
        credentialService.issueCredential(request, "TEST");

        // Verify it's valid
        mockMvc.perform(get("/api/verify/credential/" + hash))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true));

        // Revoke the credential
        mockMvc.perform(post("/api/credentials/" + hash + "/revoke")
                .header("Authorization", issuerToken))
                .andExpect(status().isOk());

        // Verify it's now revoked
        mockMvc.perform(get("/api/verify/credential/" + hash))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REVOKED"));

        // Verify audit log
        List<AuditLog> auditLogs = auditLogRepository.findAll();
        assertTrue(auditLogs.stream().anyMatch(log -> 
            log.getActionType().equals("CREDENTIAL_REVOKED")));
    }

    @Test
    void testStudentDashboardWorkflow() throws Exception {
        // Issue multiple credentials for the student
        for (int i = 1; i <= 3; i++) {
            CredentialData credentialData = createTestCredentialData();
            credentialData.setUniqueCredentialID("CRED-00" + i);
            
            CredentialRequest request = new CredentialRequest(
                testStudent.getStudentId(),
                "REG-00" + i,
                credentialData
            );
            
            credentialService.issueCredential(request, "TEST");
        }

        // Test student can view their credentials
        mockMvc.perform(get("/api/student/credentials")
                .header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].credentialData.studentName").value("John Doe"));

        // Test student profile
        mockMvc.perform(get("/api/student/profile")
                .header("Authorization", studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("John Doe"))
                .andExpect(jsonPath("$.walletAddress").value(testStudent.getWalletAddress()));
    }

    @Test
    void testMultiTenancyIsolation() throws Exception {
        // Create second university
        University university2 = new University();
        university2.setShortCode("TEST2");
        university2.setName("Test University 2");
        university2.setCountry("USA");
        university2.setIssuerWalletAddress("0x2234567890123456789012345678901234567890");
        university2 = universityRepository.save(university2);

        dynamicTableService.createCredentialTableForUniversity("TEST2");

        // Create issuer for second university
        OperationalUser issuer2 = new OperationalUser();
        issuer2.setEmail("issuer2@test.com");
        issuer2.setPasswordHash("$2a$12$hashedpassword");
        issuer2.setRole(UserRole.ISSUER);
        issuer2.setUniversity(university2);
        issuer2.setIsActive(true);
        issuer2 = operationalUserRepository.save(issuer2);

        // Issue credential from first university
        CredentialData credentialData1 = createTestCredentialData();
        credentialData1.setUniqueCredentialID("CRED-UNI1");
        CredentialRequest request1 = new CredentialRequest(
            testStudent.getStudentId(),
            "REG-UNI1",
            credentialData1
        );
        credentialService.issueCredential(request1, "TEST");

        // Issue credential from second university
        CredentialData credentialData2 = createTestCredentialData();
        credentialData2.setUniqueCredentialID("CRED-UNI2");
        CredentialRequest request2 = new CredentialRequest(
            testStudent.getStudentId(),
            "REG-UNI2",
            credentialData2
        );
        credentialService.issueCredential(request2, "TEST2");

        // Verify isolation: each university can only see their own credentials
        List<Credential> uni1Credentials = credentialService.getCredentialsForStudent(
            testStudent.getStudentId(), "TEST");
        List<Credential> uni2Credentials = credentialService.getCredentialsForStudent(
            testStudent.getStudentId(), "TEST2");

        assertEquals(1, uni1Credentials.size());
        assertEquals(1, uni2Credentials.size());
        assertEquals("CRED-UNI1", uni1Credentials.get(0).getCredentialData().getUniqueCredentialID());
        assertEquals("CRED-UNI2", uni2Credentials.get(0).getCredentialData().getUniqueCredentialID());
    }

    @Test
    void testErrorHandlingWorkflows() throws Exception {
        // Test invalid credential hash
        mockMvc.perform(get("/api/verify/credential/invalid-hash"))
                .andExpect(status().isBadRequest());

        // Test unauthorized access
        mockMvc.perform(post("/api/credentials/issue")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnauthorized());

        // Test invalid credential data
        CredentialRequest invalidRequest = new CredentialRequest();
        invalidRequest.setStudentId(null); // Invalid student ID
        invalidRequest.setOfficialRegId("REG-INVALID");
        invalidRequest.setCredentialData(null); // Invalid credential data

        mockMvc.perform(post("/api/credentials/issue")
                .header("Authorization", issuerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSystemHealthAndPerformance() throws Exception {
        // Test health endpoint
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").exists())
                .andExpect(jsonPath("$.blockchain").exists());

        // Test performance metrics endpoint
        mockMvc.perform(get("/api/performance/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.memory").exists())
                .andExpect(jsonPath("$.threads").exists())
                .andExpect(jsonPath("$.database").exists());
    }

    @Test
    void testAuditLoggingComprehensive() throws Exception {
        // Perform various operations and verify audit logging
        
        // Issue credential
        CredentialData credentialData = createTestCredentialData();
        CredentialRequest request = new CredentialRequest(
            testStudent.getStudentId(),
            "REG-AUDIT",
            credentialData
        );
        credentialService.issueCredential(request, "TEST");

        // Verify credential
        String hash = credentialService.generateCredentialHash(credentialData);
        verificationService.verifyCredential(hash, testIssuer.getUserId(), "127.0.0.1");

        // Check audit logs
        List<AuditLog> auditLogs = auditLogRepository.findAll();
        
        // Should have logs for credential issuance and verification
        assertTrue(auditLogs.stream().anyMatch(log -> 
            log.getActionType().equals("CREDENTIAL_ISSUED")));
        assertTrue(auditLogs.stream().anyMatch(log -> 
            log.getActionType().equals("CREDENTIAL_VERIFIED")));

        // Verify audit log structure
        AuditLog issuanceLog = auditLogs.stream()
            .filter(log -> log.getActionType().equals("CREDENTIAL_ISSUED"))
            .findFirst()
            .orElseThrow();

        assertNotNull(issuanceLog.getTimestamp());
        assertNotNull(issuanceLog.getDetails());
        assertEquals(testIssuer.getUserId(), issuanceLog.getUser().getUserId());
    }

    private CredentialData createTestCredentialData() {
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName("John Doe");
        credentialData.setStudentID("STU001");
        credentialData.setDegreeProgram("Computer Science");
        credentialData.setSpecialization("Artificial Intelligence");
        credentialData.setDateOfGraduation(LocalDate.of(2024, 5, 15));
        credentialData.setCumulativeGPA(new BigDecimal("3.85"));
        credentialData.setUniqueCredentialID("CRED-001");

        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName("Test University");
        universityInfo.setShortCode("TEST");
        universityInfo.setCountry("USA");
        credentialData.setIssuingUniversity(universityInfo);

        credentialData.setMajorCourses(Arrays.asList(
            "Data Structures", "Algorithms", "Machine Learning", "Database Systems"
        ));

        return credentialData;
    }
}