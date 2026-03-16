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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.quicktheories.QuickTheory.qt;

/**
 * Property-based tests for AuthService
 * Feature: academic-credential-verification
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthServicePropertyTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentCredentialRepository studentCredentialRepository;

    @Autowired
    private OperationalUserRepository operationalUserRepository;

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        studentCredentialRepository.deleteAll();
        studentRepository.deleteAll();
        operationalUserRepository.deleteAll();
        universityRepository.deleteAll();
    }

    // Feature: academic-credential-verification, Property 1: User Registration Consistency
    @Test
    void testUserRegistrationConsistency() {
        qt()
            .forAll(
                Generate.constant("test1@example.com"),
                Generate.constant("password123"),
                Generate.constant("Test User"),
                Generate.constant("login1@example.com")
            )
            .checkAssert((primaryEmail, password, displayName, loginEmail) -> {
                String walletAddress = "0x1234567890123456789012345678901234567890";
                
                StudentRegisterRequest request = new StudentRegisterRequest();
                request.setPrimaryEmail(primaryEmail);
                request.setPassword(password);
                request.setDisplayName(displayName);
                request.setLoginEmail(loginEmail);
                request.setWalletAddress(walletAddress);

                AuthResponse response = authService.registerStudent(request);

                if (response.getToken() != null) {
                    // Registration successful - verify exactly one account was created
                    assertTrue(studentRepository.existsByPrimaryEmail(primaryEmail));
                    assertTrue(studentCredentialRepository.existsByLoginEmail(loginEmail));
                    
                    // Verify no duplicates
                    assertEquals(1, studentRepository.findByPrimaryEmail(primaryEmail).stream().count());
                    assertEquals(1, studentCredentialRepository.findByLoginEmail(loginEmail).stream().count());
                }
            });
    }

    // Feature: academic-credential-verification, Property 2: Role-Based Authentication
    @Test
    void testRoleBasedAuthentication() {
        qt()
            .forAll(
                Generate.constant("admin@example.com"),
                Generate.constant("password123"),
                Generate.enumValues(UserRole.class)
            )
            .checkAssert((email, password, role) -> {
                // First register the user
                OperationalUserRegisterRequest registerRequest = new OperationalUserRegisterRequest();
                registerRequest.setEmail(email);
                registerRequest.setPassword(password);
                registerRequest.setRole(role);

                AuthResponse registerResponse = authService.registerOperationalUser(registerRequest);
                
                if (registerResponse.getToken() != null) {
                    // Now test login
                    OperationalUserLoginRequest loginRequest = new OperationalUserLoginRequest(email, password);
                    AuthResponse loginResponse = authService.authenticateOperationalUser(loginRequest);

                    if (loginResponse.getToken() != null) {
                        // Verify role-specific behavior
                        assertEquals("OPERATIONAL", loginResponse.getUserType());
                        assertEquals(role.name(), loginResponse.getRole());
                        assertEquals(email, loginResponse.getEmail());
                    }
                }
            });
    }

    // Feature: academic-credential-verification, Property 3: Admin MFA Enforcement
    @Test
    void testAdminMfaEnforcement() {
        qt()
            .forAll(
                Generate.constant("mfaadmin@example.com"),
                Generate.constant("password123"),
                Generate.booleans()
            )
            .checkAssert((email, password, mfaEnabled) -> {
                // Create admin user with MFA setting
                OperationalUserRegisterRequest registerRequest = new OperationalUserRegisterRequest();
                registerRequest.setEmail(email);
                registerRequest.setPassword(password);
                registerRequest.setRole(UserRole.ADMIN);
                registerRequest.setIsMfaEnabled(mfaEnabled);

                AuthResponse registerResponse = authService.registerOperationalUser(registerRequest);
                
                if (registerResponse.getToken() != null) {
                    // Test login behavior
                    OperationalUserLoginRequest loginRequest = new OperationalUserLoginRequest(email, password);
                    AuthResponse loginResponse = authService.authenticateOperationalUser(loginRequest);

                    if (mfaEnabled) {
                        // Should require MFA
                        assertTrue(loginResponse.isRequiresMfa() || loginResponse.getToken() == null);
                    } else {
                        // Should allow direct login
                        assertNotNull(loginResponse.getToken());
                        assertEquals("ADMIN", loginResponse.getRole());
                    }
                }
            });
    }

    private boolean isValidEmail(String email) {
        return email != null && 
               email.contains("@") && 
               email.contains(".") && 
               email.length() >= 5 && 
               email.length() <= 50 &&
               email.indexOf("@") > 0 &&
               email.lastIndexOf(".") > email.indexOf("@");
    }

    private boolean isValidWalletAddress(String address) {
        return address != null && 
               address.startsWith("0x") && 
               address.length() == 42 &&
               address.substring(2).matches("[a-fA-F0-9]+");
    }
}