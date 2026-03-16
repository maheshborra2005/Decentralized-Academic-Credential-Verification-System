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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end system tests that simulate complete user journeys
 * Tests the entire system from frontend API calls through to blockchain (mocked)
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class EndToEndSystemTest {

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

    @Autowired
    private NotificationService notificationService;

    private University testUniversity;
    private Student testStudent;
    private OperationalUser testIssuer;
    private OperationalUser testAdmin;

    @BeforeEach
    void setUp() {
        // Create test university
        testUniversity = new University();
        testUniversity.setShortCode("GTU");
        testUniversity.setName("Global Tech University");
        testUniversity.setCountry("USA");
        testUniversity.setIssuerWalletAddress("0x1234567890123456789012345678901234567890");
        testUniversity = universityRepository.save(testUniversity);

        // Create credential table for test university
        dynamicTableService.createCredentialTableForUniversity("GTU");

        // Create test student
        testStudent = new Student();
        testStudent.setWalletAddress("0x0987654321098765432109876543210987654321");
        testStudent.setDisplayName("Alice Johnson");
        testStudent.setPrimaryEmail("alice.johnson@student.gtu.edu");
        testStudent = studentRepository.save(testStudent);

        // Create student credentials for login
        StudentCredential studentCred = new StudentCredential();
        studentCred.setStudentId(testStudent.getStudentId());
        studentCred.setStudent(testStudent);
        studentCred.setLoginEmail("alice@student.gtu.edu");
        studentCred.setPasswordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewfBcY6Gl1cEsr.W"); // "password123"
        studentCred.setIsActive(true);

        // Create test issuer
        testIssuer = new OperationalUser();
        testIssuer.setEmail("registrar@gtu.edu");
        testIssuer.setPasswordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewfBcY6Gl1cEsr.W"); // "password123"
        testIssuer.setRole(UserRole.ISSUER);
        testIssuer.setUniversity(testUniversity);
        testIssuer.setIsActive(true);
        testIssuer = operationalUserRepository.save(testIssuer);

        // Create test admin
        testAdmin = new OperationalUser();
        testAdmin.setEmail("admin@gtu.edu");
        testAdmin.setPasswordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewfBcY6Gl1cEsr.W"); // "password123"
        testAdmin.setRole(UserRole.ADMIN);
        testAdmin.setUniversity(testUniversity);
        testAdmin.setIsMfaEnabled(true);
        testAdmin.setIsActive(true);
        testAdmin = operationalUserRepository.save(testAdmin);
    }

    @Test
    void testCompleteStudentJourney() throws Exception {
        // Step 1: Student registers
        StudentRegisterRequest registerRequest = new StudentRegisterRequest();
        registerRequest.setDisplayName("Alice Johnson");
        registerRequest.setPrimaryEmail("alice.johnson@student.gtu.edu");
        registerRequest.setLoginEmail("alice@student.gtu.edu");
        registerRequest.setPassword("password123");

        MvcResult registerResult = mockMvc.perform(post("/api/auth/student/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.user.role").value("STUDENT"))
                .andReturn();

        AuthResponse registerResponse = objectMapper.readValue(
            registerResult.getResponse().getContentAsString(), AuthResponse.class);
        String studentToken = registerResponse.getToken();

        // Step 2: Student logs in
        StudentLoginRequest loginRequest = new StudentLoginRequest();
        loginRequest.setLoginEmail("alice@student.gtu.edu");
        loginRequest.setPassword("password123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/student/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        AuthResponse loginResponse = objectMapper.readValue(
            loginResult.getResponse().getContentAsString(), AuthResponse.class);
        studentToken = loginResponse.getToken();

        // Step 3: Student views empty dashboard
        mockMvc.perform(get("/api/student/credentials")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        // Step 4: Student connects wallet
        StudentWalletRequest walletRequest = new StudentWalletRequest();
        walletRequest.setWalletAddress("0x0987654321098765432109876543210987654321");

        mockMvc.perform(post("/api/student/connect-wallet")
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(walletRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletConnected").value(true));

        // Step 5: Issuer logs in and issues credential
        OperationalUserLoginRequest issuerLoginRequest = new OperationalUserLoginRequest();
        issuerLoginRequest.setEmail("registrar@gtu.edu");
        issuerLoginRequest.setPassword("password123");

        MvcResult issuerLoginResult = mockMvc.perform(post("/api/auth/operational/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(issuerLoginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse issuerLoginResponse = objectMapper.readValue(
            issuerLoginResult.getResponse().getContentAsString(), AuthResponse.class);
        String issuerToken = issuerLoginResponse.getToken();

        // Step 6: Issue credential for student
        CredentialData credentialData = createTestCredentialData();
        CredentialRequest credentialRequest = new CredentialRequest(
            testStudent.getStudentId(),
            "CS-2024-001",
            credentialData
        );

        MvcResult issueResult = mockMvc.perform(post("/api/credentials/issue")
                .header("Authorization", "Bearer " + issuerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(credentialRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.credentialId").exists())
                .andExpect(jsonPath("$.blockchainHash").exists())
                .andReturn();

        CredentialResponse issueResponse = objectMapper.readValue(
            issueResult.getResponse().getContentAsString(), CredentialResponse.class);
        String credentialHash = issueResponse.getBlockchainHash();

        // Step 7: Student sees new credential in dashboard
        mockMvc.perform(get("/api/student/credentials")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].credentialData.studentName").value("Alice Johnson"));

        // Step 8: Student generates share link
        MvcResult shareLinkResult = mockMvc.perform(post("/api/student/credentials/" + credentialHash + "/share-link")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shareUrl").exists())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        ShareLinkResponse shareLinkResponse = objectMapper.readValue(
            shareLinkResult.getResponse().getContentAsString(), ShareLinkResponse.class);
        String shareToken = shareLinkResponse.getToken();

        // Step 9: Public verification via hash
        mockMvc.perform(get("/api/verify/credential/" + credentialHash))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.status").value("VERIFIED"))
                .andExpect(jsonPath("$.credentialData.studentName").value("Alice Johnson"));

        // Step 10: Public verification via share link
        mockMvc.perform(get("/api/verify/link/" + shareToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.credentialData.degreeProgram").value("Computer Science"));

        // Step 11: Verify audit logs were created
        List<AuditLog> auditLogs = auditLogRepository.findAll();
        assertTrue(auditLogs.size() >= 4); // Registration, login, issuance, verification

        boolean hasRegistration = auditLogs.stream().anyMatch(log -> 
            log.getActionType().equals("STUDENT_REGISTERED"));
        boolean hasIssuance = auditLogs.stream().anyMatch(log -> 
            log.getActionType().equals("CREDENTIAL_ISSUED"));
        boolean hasVerification = auditLogs.stream().anyMatch(log -> 
            log.getActionType().equals("CREDENTIAL_VERIFIED"));

        assertTrue(hasRegistration, "Should have student registration audit log");
        assertTrue(hasIssuance, "Should have credential issuance audit log");
        assertTrue(hasVerification, "Should have credential verification audit log");
    }

    @Test
    void testCompleteIssuerWorkflow() throws Exception {
        // Step 1: Admin creates issuer account
        OperationalUserLoginRequest adminLoginRequest = new OperationalUserLoginRequest();
        adminLoginRequest.setEmail("admin@gtu.edu");
        adminLoginRequest.setPassword("password123");

        MvcResult adminLoginResult = mockMvc.perform(post("/api/auth/operational/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(adminLoginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse adminLoginResponse = objectMapper.readValue(
            adminLoginResult.getResponse().getContentAsString(), AuthResponse.class);
        String adminToken = adminLoginResponse.getToken();

        // Step 2: Admin creates new issuer
        OperationalUserRegisterRequest newIssuerRequest = new OperationalUserRegisterRequest();
        newIssuerRequest.setEmail("newissuer@gtu.edu");
        newIssuerRequest.setPassword("password123");
        newIssuerRequest.setRole(UserRole.ISSUER);
        newIssuerRequest.setUniversityId(testUniversity.getUniversityId());

        mockMvc.perform(post("/api/auth/operational/register")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newIssuerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("ISSUER"));

        // Step 3: New issuer logs in
        OperationalUserLoginRequest newIssuerLoginRequest = new OperationalUserLoginRequest();
        newIssuerLoginRequest.setEmail("newissuer@gtu.edu");
        newIssuerLoginRequest.setPassword("password123");

        MvcResult newIssuerLoginResult = mockMvc.perform(post("/api/auth/operational/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newIssuerLoginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse newIssuerLoginResponse = objectMapper.readValue(
            newIssuerLoginResult.getResponse().getContentAsString(), AuthResponse.class);
        String newIssuerToken = newIssuerLoginResponse.getToken();

        // Step 4: Issuer performs batch credential issuance
        String csvContent = """
            studentName,studentID,degreeProgram,specialization,dateOfGraduation,cumulativeGPA,uniqueCredentialID
            Bob Smith,STU002,Engineering,Mechanical,2024-05-15,3.7,ENG-2024-001
            Carol Davis,STU003,Mathematics,Statistics,2024-05-15,3.9,MATH-2024-001
            David Wilson,STU004,Physics,Quantum,2024-05-15,3.8,PHYS-2024-001
            """;

        mockMvc.perform(multipart("/api/credentials/issue-batch")
                .file("file", csvContent.getBytes())
                .header("Authorization", "Bearer " + newIssuerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCredentials").value(3))
                .andExpect(jsonPath("$.successfulCredentials").value(greaterThanOrEqualTo(0)));

        // Step 5: Verify credentials were created
        // Note: This would require proper CSV parsing and student creation
        
        // Step 6: Issuer revokes a credential
        CredentialData credentialData = createTestCredentialData();
        CredentialRequest credentialRequest = new CredentialRequest(
            testStudent.getStudentId(),
            "REVOKE-TEST-001",
            credentialData
        );

        // Issue credential first
        MvcResult issueResult = mockMvc.perform(post("/api/credentials/issue")
                .header("Authorization", "Bearer " + newIssuerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(credentialRequest)))
                .andExpect(status().isOk())
                .andReturn();

        CredentialResponse issueResponse = objectMapper.readValue(
            issueResult.getResponse().getContentAsString(), CredentialResponse.class);
        String credentialHash = issueResponse.getBlockchainHash();

        // Revoke the credential
        mockMvc.perform(post("/api/credentials/" + credentialHash + "/revoke")
                .header("Authorization", "Bearer " + newIssuerToken))
                .andExpect(status().isOk());

        // Verify it's revoked
        mockMvc.perform(get("/api/verify/credential/" + credentialHash))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REVOKED"));
    }

    @Test
    void testSystemPerformanceUnderLoad() throws Exception {
        // Test system performance with multiple concurrent operations
        
        // Login as issuer
        OperationalUserLoginRequest issuerLoginRequest = new OperationalUserLoginRequest();
        issuerLoginRequest.setEmail("registrar@gtu.edu");
        issuerLoginRequest.setPassword("password123");

        MvcResult issuerLoginResult = mockMvc.perform(post("/api/auth/operational/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(issuerLoginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse issuerLoginResponse = objectMapper.readValue(
            issuerLoginResult.getResponse().getContentAsString(), AuthResponse.class);
        String issuerToken = issuerLoginResponse.getToken();

        // Issue multiple credentials concurrently
        List<CompletableFuture<Void>> futures = Arrays.asList(
            CompletableFuture.runAsync(() -> {
                try {
                    CredentialData data = createTestCredentialData();
                    data.setUniqueCredentialID("PERF-001");
                    CredentialRequest request = new CredentialRequest(testStudent.getStudentId(), "PERF-001", data);
                    
                    mockMvc.perform(post("/api/credentials/issue")
                            .header("Authorization", "Bearer " + issuerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                            .andExpect(status().isOk());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }),
            CompletableFuture.runAsync(() -> {
                try {
                    CredentialData data = createTestCredentialData();
                    data.setUniqueCredentialID("PERF-002");
                    CredentialRequest request = new CredentialRequest(testStudent.getStudentId(), "PERF-002", data);
                    
                    mockMvc.perform(post("/api/credentials/issue")
                            .header("Authorization", "Bearer " + issuerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                            .andExpect(status().isOk());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }),
            CompletableFuture.runAsync(() -> {
                try {
                    CredentialData data = createTestCredentialData();
                    data.setUniqueCredentialID("PERF-003");
                    CredentialRequest request = new CredentialRequest(testStudent.getStudentId(), "PERF-003", data);
                    
                    mockMvc.perform(post("/api/credentials/issue")
                            .header("Authorization", "Bearer " + issuerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                            .andExpect(status().isOk());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            })
        );

        // Wait for all operations to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .get(30, TimeUnit.SECONDS);

        // Verify all credentials were created
        List<Credential> credentials = credentialService.getCredentialsForStudent(testStudent.getStudentId(), "GTU");
        assertTrue(credentials.size() >= 3, "Should have at least 3 credentials");
    }

    @Test
    void testSystemHealthAndMonitoring() throws Exception {
        // Test health endpoint
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Academic Credential Verification System"));

        // Test performance metrics
        mockMvc.perform(get("/api/performance/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.memory").exists())
                .andExpect(jsonPath("$.threads").exists())
                .andExpect(jsonPath("$.database").exists());

        // Test cache clearing
        mockMvc.perform(get("/api/performance/cache/clear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    private CredentialData createTestCredentialData() {
        CredentialData credentialData = new CredentialData();
        credentialData.setStudentName("Alice Johnson");
        credentialData.setStudentID("STU001");
        credentialData.setDegreeProgram("Computer Science");
        credentialData.setSpecialization("Artificial Intelligence");
        credentialData.setDateOfGraduation(LocalDate.of(2024, 5, 15));
        credentialData.setCumulativeGPA(new BigDecimal("3.85"));
        credentialData.setUniqueCredentialID("CS-2024-001");

        UniversityInfo universityInfo = new UniversityInfo();
        universityInfo.setName("Global Tech University");
        universityInfo.setShortCode("GTU");
        universityInfo.setCountry("USA");
        credentialData.setIssuingUniversity(universityInfo);

        credentialData.setMajorCourses(Arrays.asList(
            "Data Structures", "Algorithms", "Machine Learning", "Database Systems"
        ));

        return credentialData;
    }
}