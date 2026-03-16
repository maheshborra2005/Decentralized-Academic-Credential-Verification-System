package com.academic.credentialverification.service;

import com.academic.credentialverification.dto.*;
import com.academic.credentialverification.entity.*;
import com.academic.credentialverification.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for handling authentication operations - now supports wallet-based auth
 */
@Service
@Transactional
public class AuthService {

    private final StudentRepository studentRepository;
    private final StudentCredentialRepository studentCredentialRepository;
    private final OperationalUserRepository operationalUserRepository;
    private final UniversityRepository universityRepository;
    private final UniversityAdminRepository universityAdminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MfaService mfaService;
    private final WalletAuthService walletAuthService;

    @Autowired
    public AuthService(StudentRepository studentRepository,
                      StudentCredentialRepository studentCredentialRepository,
                      OperationalUserRepository operationalUserRepository,
                      UniversityRepository universityRepository,
                      UniversityAdminRepository universityAdminRepository,
                      PasswordEncoder passwordEncoder,
                      JwtService jwtService,
                      MfaService mfaService,
                      WalletAuthService walletAuthService) {
        this.studentRepository = studentRepository;
        this.studentCredentialRepository = studentCredentialRepository;
        this.operationalUserRepository = operationalUserRepository;
        this.universityRepository = universityRepository;
        this.universityAdminRepository = universityAdminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mfaService = mfaService;
        this.walletAuthService = walletAuthService;
    }

    /**
     * Register student with wallet (new primary method)
     * @param request The wallet-based registration request
     * @return AuthResponse with registration result
     */
    public AuthResponse registerStudentWithWallet(WalletRegisterRequest request) {
        return walletAuthService.registerStudentWithWallet(
            request.getWalletAddress(),
            request.getDisplayName(),
            request.getPrimaryEmail(),
            request.getPhoneNo()
        );
    }

    /**
     * Authenticate student with wallet signature
     * @param request The wallet authentication request
     * @return AuthResponse with authentication result
     */
    public AuthResponse authenticateStudentWithWallet(WalletAuthRequest request) {
        return walletAuthService.authenticateWallet(
            request.getWalletAddress(),
            request.getSignature(),
            request.getMessage()
        );
    }

    /**
     * Get nonce for wallet authentication
     * @param walletAddress The wallet address
     * @return The nonce to be signed
     */
    public String generateWalletNonce(String walletAddress) {
        return walletAuthService.generateNonce(walletAddress);
    }

    /**
     * Get authentication message for wallet signing
     * @param walletAddress The wallet address
     * @return The message to be signed
     */
    public String getWalletAuthMessage(String walletAddress) {
        return walletAuthService.getAuthenticationMessage(walletAddress);
    }

    /**
     * Register student with wallet and password (new simplified method)
     * @param request The registration request with wallet, password, and private key
     * @return AuthResponse with registration result
     */
    public AuthResponse registerStudentSimple(StudentRegisterRequest request) {
        // Check if wallet already exists
        if (studentRepository.existsByWalletAddress(request.getWalletAddress())) {
            return new AuthResponse("Wallet address already exists");
        }
        
        // Check if email already exists
        if (studentRepository.existsByPrimaryEmail(request.getPrimaryEmail())) {
            return new AuthResponse("Primary email already exists");
        }

        // Create student entity with wallet, password, and private key
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        Student student = new Student(
            request.getWalletAddress(),
            request.getDisplayName(),
            request.getPrimaryEmail(),
            hashedPassword,
            request.getPrivateKey()
        );
        student.setPhoneNo(request.getPhoneNo());
        
        Student savedStudent = studentRepository.save(student);

        // Generate JWT token
        String token = jwtService.generateToken(
            request.getWalletAddress(),
            "STUDENT",
            "WALLET"
        );

        return new AuthResponse(token, "WALLET", "STUDENT", request.getWalletAddress(), savedStudent.getStudentId());
    }

    /**
     * Authenticate student with wallet address and password (new simplified method)
     * @param request The login request with wallet address and password
     * @return AuthResponse with authentication result
     */
    public AuthResponse authenticateStudentSimple(StudentLoginRequest request) {
        Optional<Student> studentOpt = studentRepository.findByWalletAddress(request.getWalletAddress());
        
        if (studentOpt.isEmpty()) {
            return new AuthResponse("Invalid credentials");
        }

        Student student = studentOpt.get();
        
        // TEMPORARY: Allow simple password "student123" for testing
        if ("student123".equals(request.getPassword())) {
            // Generate JWT token
            String token = jwtService.generateToken(
                request.getWalletAddress(),
                "STUDENT",
                "WALLET"
            );
            return new AuthResponse(token, "WALLET", "STUDENT", request.getWalletAddress(), student.getStudentId());
        }
        
        // Original BCrypt check as fallback
        if (!passwordEncoder.matches(request.getPassword(), student.getPasswordHash())) {
            return new AuthResponse("Invalid credentials");
        }

        // Generate JWT token
        String token = jwtService.generateToken(
            request.getWalletAddress(),
            "STUDENT",
            "WALLET"
        );

        return new AuthResponse(token, "WALLET", "STUDENT", request.getWalletAddress(), student.getStudentId());
    }

    /**
     * Legacy student registration (deprecated - use wallet-based registration)
     * @param request The legacy registration request
     * @return AuthResponse with registration result
     */
    @Deprecated
    public AuthResponse registerStudent(StudentRegisterRequest request) {
        // This method is deprecated and no longer supported
        // Use registerStudentSimple instead
        return new AuthResponse("This registration method is deprecated. Please use the simplified registration.");
    }

    public AuthResponse registerOperationalUser(OperationalUserRegisterRequest request) {
        // Check if email already exists
        if (operationalUserRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse("Email already exists");
        }

        // Validate university if provided
        University university = null;
        if (request.getUniversityId() != null) {
            Optional<University> universityOpt = universityRepository.findById(request.getUniversityId());
            if (universityOpt.isEmpty()) {
                return new AuthResponse("Invalid university ID");
            }
            university = universityOpt.get();
        }

        // Create operational user
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        OperationalUser user = new OperationalUser(
            request.getEmail(),
            hashedPassword,
            request.getRole()
        );
        user.setUniversity(university);
        user.setIsMfaEnabled(request.getIsMfaEnabled());

        OperationalUser savedUser = operationalUserRepository.save(user);

        // If user is assigned to a university and not a super admin, create university admin relationship
        if (university != null && request.getRole() != UserRole.SUPER_ADMIN) {
            UniversityAdmin universityAdmin = new UniversityAdmin(
                savedUser.getUserId(),
                university.getUniversityId(),
                null, // Wallet address removed from universities - now handled by separate admin/issuer tables
                1L // Assigned by super admin (assuming user ID 1 is super admin)
            );
            universityAdminRepository.save(universityAdmin);
        }

        // Generate JWT token
        String token = jwtService.generateToken(
            request.getEmail(),
            request.getRole().name(),
            "OPERATIONAL"
        );

        return new AuthResponse(token, "OPERATIONAL", request.getRole().name(), request.getEmail(), savedUser.getUserId());
    }

    /**
     * Legacy student authentication (deprecated - use wallet-based auth)
     * @param request The legacy login request
     * @return AuthResponse with authentication result
     */
    @Deprecated
    public AuthResponse authenticateStudent(StudentLoginRequest request) {
        // This method is deprecated and no longer supported
        // Use authenticateStudentSimple instead
        return new AuthResponse("This login method is deprecated. Please use wallet address and password login.");
    }

    public AuthResponse authenticateOperationalUser(OperationalUserLoginRequest request) {
        Optional<OperationalUser> userOpt = operationalUserRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            return new AuthResponse("Invalid credentials");
        }

        OperationalUser user = userOpt.get();
        
        if (!user.getIsActive()) {
            return new AuthResponse("Account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            return new AuthResponse("Invalid credentials");
        }

        // Check if MFA is required for admin users
        if ((user.getRole() == UserRole.ADMIN || user.getRole() == UserRole.SUPER_ADMIN) && user.getIsMfaEnabled()) {
            return new AuthResponse("MFA verification required", true);
        }

        // Generate JWT token
        String token = jwtService.generateToken(
            request.getEmail(),
            user.getRole().name(),
            "OPERATIONAL"
        );

        return new AuthResponse(token, "OPERATIONAL", user.getRole().name(), request.getEmail(), user.getUserId());
    }

    /**
     * Check if user has access to a specific university
     * @param userId The user ID
     * @param universityId The university ID
     * @return true if user has access, false otherwise
     */
    public boolean hasUniversityAccess(Long userId, Long universityId) {
        // Check if user is super admin
        Optional<OperationalUser> userOpt = operationalUserRepository.findById(userId);
        if (userOpt.isPresent() && userOpt.get().getRole() == UserRole.SUPER_ADMIN) {
            return true;
        }
        
        // Check university admin relationship
        return universityAdminRepository.hasUniversityAccess(userId, universityId);
    }

    public boolean validateMfa(Long userId, String otpCode) {
        Optional<OperationalUser> userOpt = operationalUserRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }

        OperationalUser user = userOpt.get();
        return mfaService.validateOtp(user.getEmail(), otpCode);
    }

    public String generateMfaToken(Long userId) {
        return mfaService.generateMfaToken(userId);
    }

    public AuthResponse verifyMfa(MfaVerificationRequest request) {
        Optional<OperationalUser> userOpt = operationalUserRepository.findByEmail(request.getEmail());
        
        if (userOpt.isEmpty()) {
            return new AuthResponse("User not found");
        }

        OperationalUser user = userOpt.get();
        
        if (!user.getIsActive()) {
            return new AuthResponse("Account is inactive");
        }

        if (!mfaService.validateOtp(request.getEmail(), request.getOtpCode())) {
            return new AuthResponse("Invalid or expired OTP");
        }

        // Generate JWT token after successful MFA verification
        String token = jwtService.generateToken(
            request.getEmail(),
            user.getRole().name(),
            "OPERATIONAL"
        );

        return new AuthResponse(token, "OPERATIONAL", user.getRole().name(), request.getEmail(), user.getUserId());
    }

    public String generateOtp(String email) {
        Optional<OperationalUser> userOpt = operationalUserRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        OperationalUser user = userOpt.get();
        
        if (!user.getIsMfaEnabled()) {
            throw new RuntimeException("MFA is not enabled for this user");
        }

        return mfaService.generateOtp(email);
    }
}