package com.academic.credentialverification.controller;

import com.academic.credentialverification.dto.BatchResponse;
import com.academic.credentialverification.dto.CredentialRequest;
import com.academic.credentialverification.dto.CredentialResponse;
import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.service.CredentialService;
import com.academic.credentialverification.service.BlockchainService;
import com.academic.credentialverification.service.JwtService;
import com.academic.credentialverification.entity.UniversityInfo;
import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.repository.StudentRepository;
import com.academic.credentialverification.repository.UniversityRepository;
import com.academic.credentialverification.repository.CollegeIssuerRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for credential management operations
 * Handles credential issuance, batch processing, and related operations
 */
@RestController
@RequestMapping("/api/credentials")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, maxAge = 3600)
public class CredentialController {
    
    private static final Logger logger = LoggerFactory.getLogger(CredentialController.class);
    
    private final CredentialService credentialService;
    private final ObjectMapper objectMapper;
    private final StudentRepository studentRepository;
    private final UniversityRepository universityRepository;
    private final BlockchainService blockchainService;
    private final JwtService jwtService;
    private final CollegeIssuerRepository collegeIssuerRepository;
    
    @Autowired
    public CredentialController(CredentialService credentialService, ObjectMapper objectMapper, StudentRepository studentRepository, UniversityRepository universityRepository, BlockchainService blockchainService, JwtService jwtService, CollegeIssuerRepository collegeIssuerRepository) {
        this.credentialService = credentialService;
        this.objectMapper = objectMapper;
        this.studentRepository = studentRepository;
        this.universityRepository = universityRepository;
        this.blockchainService = blockchainService;
        this.jwtService = jwtService;
        this.collegeIssuerRepository = collegeIssuerRepository;
    }
    
    /**
     * Issue a single credential (supports both wallet-based and legacy student ID)
     * @param request The credential issuance request
     * @param universityShortCode The university's short code
     * @return ResponseEntity with credential response
     */
    @PostMapping("/issue")
    @PreAuthorize("hasRole('ISSUER') or hasRole('COLLEGE_ISSUER')")
    public ResponseEntity<CredentialResponse> issueCredential(
            @Valid @RequestBody CredentialRequest request,
            @RequestParam String universityShortCode,
            @RequestHeader("Authorization") String authHeader) {
        
        try {
            // Extract issuer wallet address from JWT token
            String token = authHeader.replace("Bearer ", "");
            String issuerWalletAddress = jwtService.extractUsername(token);
            
            // Determine if this is a wallet-based or legacy request
            if (request.isWalletBased()) {
                logger.info("Received wallet-based credential issuance request for student wallet {} at university {}", 
                           request.getStudentWalletAddress(), universityShortCode);
                
                CredentialResponse response = credentialService.issueCredentialByWallet(request, universityShortCode, issuerWalletAddress);
                return ResponseEntity.ok(response);
                
            } else {
                logger.info("Received legacy credential issuance request for student {} at university {}", 
                           request.getStudentId(), universityShortCode);
                
                CredentialResponse response = credentialService.issueCredential(request, universityShortCode, issuerWalletAddress);
                return ResponseEntity.ok(response);
            }
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid credential issuance request: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new CredentialResponse(
                null, null, null, null, null, null, null, 
                "Invalid request: " + e.getMessage()
            ));
            
        } catch (Exception e) {
            logger.error("Failed to issue credential", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new CredentialResponse(
                null, null, null, null, null, null, null, 
                "Internal server error: " + e.getMessage()
            ));
        }
    }
    
    /**
     * Issue credentials in batch from uploaded file
     * @param file The uploaded file containing credential data (JSON format)
     * @param universityShortCode The university's short code
     * @return ResponseEntity with batch processing results
     */
    @PostMapping("/issue-batch")
    @PreAuthorize("hasRole('ISSUER') or hasRole('COLLEGE_ISSUER')")
    public ResponseEntity<BatchResponse> issueBatchCredentials(
            @RequestParam("file") MultipartFile file,
            @RequestParam String universityShortCode,
            @RequestHeader("Authorization") String authHeader) {
        
        try {
            // Extract issuer wallet address from JWT token
            String token = authHeader.replace("Bearer ", "");
            String issuerWalletAddress = jwtService.extractUsername(token);
            
            logger.info("Received batch credential issuance request for university {} with file: {} by issuer {}", 
                       universityShortCode, file.getOriginalFilename(), issuerWalletAddress);
            
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(new BatchResponse(
                    0, 0, 0, null, List.of("File is empty"), "File validation failed"
                ));
            }
            
            // Check file type
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.equals("application/json") && !contentType.equals("text/plain"))) {
                return ResponseEntity.badRequest().body(new BatchResponse(
                    0, 0, 0, null, List.of("Invalid file type. Only JSON files are supported"), "File validation failed"
                ));
            }
            
            // Parse JSON file
            List<CredentialData> credentials;
            try {
                credentials = objectMapper.readValue(file.getInputStream(), new TypeReference<List<CredentialData>>() {});
            } catch (IOException e) {
                logger.error("Failed to parse JSON file", e);
                return ResponseEntity.badRequest().body(new BatchResponse(
                    0, 0, 0, null, List.of("Invalid JSON format: " + e.getMessage()), "File parsing failed"
                ));
            }
            
            if (credentials.isEmpty()) {
                return ResponseEntity.badRequest().body(new BatchResponse(
                    0, 0, 0, null, List.of("No credentials found in file"), "File validation failed"
                ));
            }
            
            // Process batch
            BatchResponse response = credentialService.processBatchIssuance(credentials, universityShortCode, issuerWalletAddress);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Failed to process batch credential issuance", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BatchResponse(
                0, 0, 0, null, List.of("Internal server error: " + e.getMessage()), "Batch processing failed"
            ));
        }
    }
    
    /**
     * Get credentials for a specific student by wallet address
     * @param walletAddress The student's wallet address
     * @param universityShortCode The university's short code (optional - if not provided, returns from all universities)
     * @return ResponseEntity with list of credentials
     */
    @GetMapping("/wallet/{walletAddress}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<List<CredentialResponse>> getStudentCredentialsByWallet(
            @PathVariable String walletAddress,
            @RequestParam(required = false) String universityShortCode) {
        
        try {
            logger.info("Retrieving credentials for student wallet {} at university {}", walletAddress, universityShortCode);
            
            List<com.academic.credentialverification.entity.Credential> credentials;
            
            if (universityShortCode != null && !universityShortCode.trim().isEmpty()) {
                // Get credentials from specific university
                credentials = credentialService.getCredentialsForStudentByWalletAndUniversity(walletAddress, universityShortCode);
            } else {
                // Get credentials from all universities
                credentials = credentialService.getCredentialsForStudentByWallet(walletAddress);
            }
            
            List<CredentialResponse> responses = credentials.stream()
                .map(credential -> new CredentialResponse(
                    credential.getCredentialId(),
                    credential.getCredentialData().getOfficialRegId(),
                    credential.getCredentialData(),
                    credential.getIssueDate(),
                    credential.getStatus(),
                    credential.getBlockchainTxHash(),
                    "Credential retrieved successfully"
                ))
                .toList();
            
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            logger.error("Failed to retrieve student credentials by wallet", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get credentials for a specific student (legacy - uses student ID)
     * @param studentId The student's ID
     * @param universityShortCode The university's short code
     * @return ResponseEntity with list of credentials
     */
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<List<CredentialResponse>> getStudentCredentials(
            @PathVariable Long studentId,
            @RequestParam String universityShortCode) {
        
        try {
            logger.info("Retrieving credentials for student {} at university {}", studentId, universityShortCode);
            
            List<com.academic.credentialverification.entity.Credential> credentials = 
                credentialService.getCredentialsForStudent(studentId, universityShortCode);
            
            List<CredentialResponse> responses = credentials.stream()
                .map(credential -> new CredentialResponse(
                    credential.getCredentialId(),
                    credential.getCredentialData().getOfficialRegId(),
                    credential.getCredentialData(),
                    credential.getIssueDate(),
                    credential.getStatus(),
                    credential.getBlockchainTxHash(),
                    "Credential retrieved successfully"
                ))
                .toList();
            
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            logger.error("Failed to retrieve student credentials", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Revoke a credential
     * @param credentialId The credential's ID
     * @param universityShortCode The university's short code
     * @param issuerAddress The issuer's wallet address for authorization
     * @param request The HTTP request for extracting IP address
     * @return ResponseEntity with revocation status
     */
    @PostMapping("/{credentialId}/revoke")
    @PreAuthorize("hasRole('ISSUER') or hasRole('COLLEGE_ISSUER')")
    public ResponseEntity<String> revokeCredential(
            @PathVariable Long credentialId,
            @RequestParam String universityShortCode,
            @RequestParam String issuerAddress,
            jakarta.servlet.http.HttpServletRequest request) {
        
        try {
            // Extract user ID from security context (this would be set by JWT authentication)
            // For now, we'll use a placeholder - in real implementation, get from SecurityContextHolder
            Long userId = getCurrentUserId(); // This method would extract from JWT token
            String ipAddress = getClientIpAddress(request);
            
            logger.info("Received credential revocation request for credential {} at university {} by user {} (issuer {})", 
                       credentialId, universityShortCode, userId, issuerAddress);
            
            String revokedTxHash = credentialService.revokeCredentialById(credentialId, universityShortCode, 
                                                                        issuerAddress, userId, ipAddress);
            
            return ResponseEntity.ok("Credential revoked successfully. Transaction hash: " + revokedTxHash);
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid credential revocation request: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Invalid request: " + e.getMessage());
            
        } catch (SecurityException e) {
            logger.error("Unauthorized credential revocation attempt: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Unauthorized: " + e.getMessage());
            
        } catch (Exception e) {
            logger.error("Failed to revoke credential", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Internal server error: " + e.getMessage());
        }
    }
    
    /**
     * Extract the current user ID from the security context
     * In a real implementation, this would extract the user ID from the JWT token
     * @return The current user ID
     */
    private Long getCurrentUserId() {
        // TODO: Implement proper JWT token parsing to extract user ID
        // For now, return a placeholder value
        // In real implementation:
        // Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // return extractUserIdFromJwt(auth);
        return 1L; // Placeholder
    }
    
    /**
     * Get the current user's university short code from JWT token and database lookup
     * @return The university short code for the current issuer
     */
    private String getCurrentUserUniversityShortCode() {
        try {
            // Get the current authentication from security context
            org.springframework.security.core.Authentication auth = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            
            if (auth == null || !auth.isAuthenticated()) {
                logger.warn("No authenticated user found, defaulting to TU");
                return "TU"; // Fallback
            }
            
            // The username in JWT is the wallet address for college issuers
            String walletAddress = auth.getName();
            logger.debug("Current authenticated user wallet address: {}", walletAddress);
            
            // Look up the college issuer by wallet address to get their university
            Optional<com.academic.credentialverification.entity.CollegeIssuer> issuerOpt = 
                collegeIssuerRepository.findByWalletAddressAndIsActive(walletAddress, true);
            
            if (issuerOpt.isPresent()) {
                String universityShortCode = issuerOpt.get().getUniversityShortCode();
                logger.debug("Found university short code for issuer {}: {}", walletAddress, universityShortCode);
                return universityShortCode;
            } else {
                logger.warn("No college issuer found for wallet address: {}, defaulting to TU", walletAddress);
                return "TU"; // Fallback
            }
            
        } catch (Exception e) {
            logger.error("Error getting current user's university short code", e);
            return "TU"; // Fallback
        }
    }
    
    /**
     * Extract the client IP address from the HTTP request
     * @param request The HTTP request
     * @return The client IP address
     */
    private String getClientIpAddress(jakarta.servlet.http.HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
    
    /**
     * Get all credentials issued by the current issuer's university with optional date filtering
     * @param universityShortCode The university's short code (optional, will be extracted from JWT if not provided)
     * @param fromDate Optional start date filter (YYYY-MM-DD format)
     * @param toDate Optional end date filter (YYYY-MM-DD format)
     * @param limit Optional limit for number of credentials (default 50 for recent credentials)
     * @return ResponseEntity with list of issued credentials
     */
    @GetMapping("/issued")
    @PreAuthorize("hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<List<com.academic.credentialverification.dto.CredentialSummaryResponse>> getIssuedCredentials(
            @RequestParam(required = false) String universityShortCode,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "50") int limit) {
        
        try {
            // If universityShortCode is not provided, extract it from the current user's context
            if (universityShortCode == null || universityShortCode.isEmpty()) {
                universityShortCode = getCurrentUserUniversityShortCode();
            }
            
            logger.info("Retrieving issued credentials for university: {} with date filter from {} to {} (limit: {})", 
                       universityShortCode, fromDate, toDate, limit);
            
            // Get credentials with optional date filtering
            List<com.academic.credentialverification.entity.Credential> credentials;
            
            if (fromDate != null || toDate != null) {
                // Use date filtering
                credentials = credentialService.getCredentialsWithDateFilter(universityShortCode, fromDate, toDate, limit);
            } else {
                // Get recent credentials with limit
                credentials = credentialService.getRecentCredentialsForUniversity(universityShortCode, limit);
            }
            
            List<com.academic.credentialverification.dto.CredentialSummaryResponse> responses = credentials.stream()
                .map(credential -> new com.academic.credentialverification.dto.CredentialSummaryResponse(
                    credential.getCredentialId(),
                    credential.getCredentialData().getOfficialRegId(),
                    credential.getCredentialData(),
                    credential.getIssueDate(),
                    credential.getStatus(),
                    credential.getBlockchainTxHash(),
                    credential.getRevokedTxHash(),
                    credential.getCreatedAt()
                ))
                .toList();
            
            logger.info("Retrieved {} credentials for university {} with filters", responses.size(), universityShortCode);
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            logger.error("Failed to retrieve issued credentials with date filter", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Search credentials with text query and optional date filtering
     * @param search The search query text
     * @param universityShortCode The university's short code (optional, will be extracted from JWT if not provided)
     * @param fromDate Optional start date filter (YYYY-MM-DD format)
     * @param toDate Optional end date filter (YYYY-MM-DD format)
     * @param limit Optional limit for number of credentials (default 100)
     * @return ResponseEntity with list of matching credentials
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<List<com.academic.credentialverification.dto.CredentialSummaryResponse>> searchCredentials(
            @RequestParam String search,
            @RequestParam(required = false) String universityShortCode,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "100") int limit) {
        
        try {
            // If universityShortCode is not provided, extract it from the current user's context
            if (universityShortCode == null || universityShortCode.isEmpty()) {
                universityShortCode = getCurrentUserUniversityShortCode();
            }
            
            logger.info("Searching credentials for university: {} with query '{}' and date filter from {} to {} (limit: {})", 
                       universityShortCode, search, fromDate, toDate, limit);
            
            // Search credentials with optional date filtering
            List<com.academic.credentialverification.entity.Credential> credentials = 
                credentialService.searchCredentialsWithDateFilter(universityShortCode, search, fromDate, toDate, limit);
            
            List<com.academic.credentialverification.dto.CredentialSummaryResponse> responses = credentials.stream()
                .map(credential -> new com.academic.credentialverification.dto.CredentialSummaryResponse(
                    credential.getCredentialId(),
                    credential.getCredentialData().getOfficialRegId(),
                    credential.getCredentialData(),
                    credential.getIssueDate(),
                    credential.getStatus(),
                    credential.getBlockchainTxHash(),
                    credential.getRevokedTxHash(),
                    credential.getCreatedAt()
                ))
                .toList();
            
            logger.info("Found {} matching credentials for university {} with search and filters", responses.size(), universityShortCode);
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            logger.error("Failed to search credentials with date filter", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Test the new verification approach using transaction hash and university code
     * Public endpoint for testing
     * 
     * @param transactionHash Optional transaction hash parameter
     * @param universityShortCode Optional university short code parameter
     * @return ResponseEntity with verification test results
     */
    @GetMapping("/test-verify-by-tx")
    public ResponseEntity<String> testVerifyByTransactionHash(
            @RequestParam(required = false) String transactionHash,
            @RequestParam(required = false) String universityShortCode) {
        try {
            StringBuilder result = new StringBuilder("Test New Verification Approach:\n");
            
            // Use default values if not provided
            if (transactionHash == null || transactionHash.trim().isEmpty()) {
                transactionHash = "0x667889463bca2c3ad3d272b0974e02209795f87aa8f1c1adc3cf1994d8e5139b";
            }
            if (universityShortCode == null || universityShortCode.trim().isEmpty()) {
                universityShortCode = "TU";
            }
            
            result.append("Transaction Hash: ").append(transactionHash).append("\n");
            result.append("University: ").append(universityShortCode).append("\n\n");
            
            // Test the new verification approach
            CredentialService.VerificationResult verificationResult = 
                credentialService.verifyCredentialByTxHash(transactionHash, universityShortCode);
            
            result.append("Verification Result: ").append(verificationResult.isValid()).append("\n");
            result.append("Message: ").append(verificationResult.getMessage()).append("\n");
            result.append("Current Hash: ").append(verificationResult.getCurrentHash()).append("\n");
            result.append("Blockchain Hash: ").append(verificationResult.getBlockchainHash()).append("\n");
            result.append("Transaction Hash: ").append(verificationResult.getTransactionHash()).append("\n");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            logger.error("Failed to test new verification approach", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
    
    /**
     * Test endpoint to verify credential integrity using new approach
     * @param credentialId The credential ID to verify
     * @param universityShortCode The university short code
     * @return ResponseEntity with verification result
     */
    @GetMapping("/test-verify-credential")
    public ResponseEntity<String> testVerifyCredential(
            @RequestParam Long credentialId,
            @RequestParam String universityShortCode) {
        try {
            StringBuilder result = new StringBuilder("Credential Verification Test:\n");
            
            result.append("Credential ID: ").append(credentialId).append("\n");
            result.append("University: ").append(universityShortCode).append("\n\n");
            
            // Debug: Show credential details first
            Optional<com.academic.credentialverification.entity.Credential> credentialOpt = 
                credentialService.findCredentialById(credentialId, universityShortCode);
            
            if (credentialOpt.isEmpty()) {
                result.append("ERROR: Credential not found in database\n");
                return ResponseEntity.ok(result.toString());
            }
            
            var credential = credentialOpt.get();
            result.append("Database Record:\n");
            result.append("- Transaction Hash: ").append(credential.getBlockchainTxHash()).append("\n");
            result.append("- Official Reg ID: ").append(credential.getCredentialData().getOfficialRegId()).append("\n");
            result.append("- Status: ").append(credential.getStatus()).append("\n\n");
            
            // Calculate current hash
            String currentHash = credentialService.generateCredentialHash(credential.getCredentialData());
            result.append("Current Data Hash: ").append(currentHash).append("\n");
            
            // Try to get hash from blockchain
            String blockchainHash = blockchainService.getCredentialHashFromTransaction(credential.getBlockchainTxHash());
            result.append("Blockchain Hash: ").append(blockchainHash != null ? blockchainHash : "NULL").append("\n\n");
            
            // Verify using new approach
            CredentialService.VerificationResult verificationResult = 
                credentialService.verifyCredentialIntegrity(credentialId, universityShortCode);
            
            result.append("Verification Result: ").append(verificationResult.isValid()).append("\n");
            result.append("Message: ").append(verificationResult.getMessage()).append("\n");
            result.append("Current Hash: ").append(verificationResult.getCurrentHash()).append("\n");
            result.append("Blockchain Hash: ").append(verificationResult.getBlockchainHash()).append("\n");
            result.append("Transaction Hash: ").append(verificationResult.getTransactionHash()).append("\n");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            logger.error("Failed to verify credential", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Test endpoint to issue a test credential and show blockchain details
     * @return ResponseEntity with credential issuance details
     */
    @GetMapping("/test-issue-credential")
    public ResponseEntity<String> testIssueCredential() {
        try {
            StringBuilder result = new StringBuilder("Test Credential Issuance:\n");
            
            // Use a known student wallet address from our Ganache setup
            String studentWallet = "0x70997970C51812dc3A010C7d01b50e0d17dc79C8"; // John Doe
            String universityShortCode = "TU";
            
            // Create test credential data
            CredentialData credentialData = new CredentialData();
            credentialData.setStudentName("Test Student");
            credentialData.setStudentID("TEST001");
            credentialData.setDegreeProgram("Computer Science");
            credentialData.setUniqueCredentialID("TEST-CRED-" + System.currentTimeMillis());
            
            UniversityInfo universityInfo = new UniversityInfo();
            universityInfo.setName("Tech University");
            universityInfo.setShortCode("TU");
            universityInfo.setCountry("Test Country");
            credentialData.setIssuingUniversity(universityInfo);
            
            // Create credential request
            CredentialRequest request = new CredentialRequest();
            request.setStudentWalletAddress(studentWallet);
            request.setOfficialRegId("TEST-REG-001");
            request.setCredentialData(credentialData);
            
            result.append("Student Wallet: ").append(studentWallet).append("\n");
            result.append("University: ").append(universityShortCode).append("\n");
            result.append("Is Wallet Based: ").append(request.isWalletBased()).append("\n");
            
            // Issue the credential (using dummy issuer wallet for test)
            String testIssuerWallet = "0x1234567890123456789012345678901234567890";
            CredentialResponse response = credentialService.issueCredentialByWallet(request, universityShortCode, testIssuerWallet);
            
            result.append("Credential ID: ").append(response.getCredentialId()).append("\n");
            result.append("Transaction Hash: ").append(response.getBlockchainTxHash()).append("\n");
            result.append("Message: ").append(response.getMessage()).append("\n");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            logger.error("Failed to issue test credential", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Test endpoint to check blockchain status and contract deployment
     * @return ResponseEntity with blockchain status
     */
    @GetMapping("/test-blockchain")
    public ResponseEntity<String> testBlockchainStatus() {
        try {
            StringBuilder result = new StringBuilder("Blockchain Status:\n");
            
            // Check if blockchain service is available
            if (blockchainService == null) {
                result.append("Blockchain service is not available\n");
                return ResponseEntity.ok(result.toString());
            }
            
            // Check connection
            boolean isConnected = blockchainService.isConnected();
            result.append("Connected: ").append(isConnected).append("\n");
            
            if (isConnected) {
                // Check contract deployment
                boolean isContractDeployed = blockchainService.isContractDeployed();
                result.append("Contract Deployed: ").append(isContractDeployed).append("\n");
                
                // Check current block number
                var blockNumber = blockchainService.getCurrentBlockNumber();
                result.append("Current Block: ").append(blockNumber).append("\n");
                
                // Check if TU university is authorized issuer
                String tuIssuerAddress = "0x397e8B24C444596Ecf7c289BD4014Dd5c8F1b5EE";
                boolean isAuthorized = blockchainService.isAuthorizedIssuer(tuIssuerAddress);
                result.append("TU Authorized: ").append(isAuthorized).append(" (").append(tuIssuerAddress).append(")\n");
            }
            
            return ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            logger.error("Failed to check blockchain status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Test endpoint to list universities and their issuer addresses (public for testing)
     * @return ResponseEntity with list of universities
     */
    @GetMapping("/test-universities")
    public ResponseEntity<String> testListUniversities() {
        try {
            List<com.academic.credentialverification.entity.University> universities = 
                universityRepository.findAll();
            
            StringBuilder result = new StringBuilder("Universities in database:\n");
            for (var university : universities) {
                result.append(String.format("Short Code: %s, Name: %s, Country: %s\n", 
                    university.getShortCode(), 
                    university.getName(), 
                    university.getCountry() != null ? university.getCountry() : "N/A"));
            }
            
            return ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            logger.error("Failed to list universities", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Test endpoint to list all students with wallet addresses (public for testing)
     * @return ResponseEntity with list of students
     */
    @GetMapping("/test-students")
    public ResponseEntity<String> testListStudents() {
        try {
            List<com.academic.credentialverification.entity.Student> students = 
                studentRepository.findAll();
            
            StringBuilder result = new StringBuilder("Students in database:\n");
            for (var student : students) {
                result.append(String.format("ID: %d, Name: %s, Email: %s, Wallet: %s\n", 
                    student.getStudentId(), 
                    student.getDisplayName(), 
                    student.getPrimaryEmail(), 
                    student.getWalletAddress()));
            }
            
            return ResponseEntity.ok(result.toString());
        } catch (Exception e) {
            logger.error("Failed to list students", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Debug endpoint to show detailed verification information
     * @param credentialId The credential ID to debug
     * @param universityShortCode The university short code
     * @return ResponseEntity with detailed debug information
     */
    @GetMapping("/debug-verification")
    public ResponseEntity<String> debugVerification(
            @RequestParam Long credentialId,
            @RequestParam String universityShortCode) {
        try {
            StringBuilder result = new StringBuilder("Verification Debug Information:\n");
            result.append("Credential ID: ").append(credentialId).append("\n");
            result.append("University: ").append(universityShortCode).append("\n\n");
            
            // 1. Find the credential in database
            Optional<com.academic.credentialverification.entity.Credential> credentialOpt = 
                credentialService.findCredentialById(credentialId, universityShortCode);
            
            if (credentialOpt.isEmpty()) {
                result.append("ERROR: Credential not found in database\n");
                return ResponseEntity.ok(result.toString());
            }
            
            var credential = credentialOpt.get();
            result.append("Database Record Found:\n");
            result.append("- Transaction Hash: ").append(credential.getBlockchainTxHash()).append("\n");
            result.append("- Official Reg ID: ").append(credential.getCredentialData().getOfficialRegId()).append("\n");
            result.append("- Status: ").append(credential.getStatus()).append("\n");
            result.append("- Issue Date: ").append(credential.getIssueDate()).append("\n");
            result.append("- From Address: ").append(credential.getFromAddress()).append("\n");
            result.append("- To Address: ").append(credential.getToAddress()).append("\n\n");
            
            // 2. Calculate current hash
            String currentHash = credentialService.generateCredentialHash(credential.getCredentialData());
            result.append("Current Data Hash: ").append(currentHash).append("\n\n");
            
            // 3. Try to get hash from blockchain
            String blockchainHash = blockchainService.getCredentialHashFromTransaction(credential.getBlockchainTxHash());
            result.append("Blockchain Hash: ").append(blockchainHash != null ? blockchainHash : "NULL (not found)").append("\n\n");
            
            // 4. Compare hashes
            if (blockchainHash != null) {
                boolean matches = currentHash.equals(blockchainHash);
                result.append("Hashes Match: ").append(matches).append("\n");
                if (!matches) {
                    result.append("MISMATCH DETECTED!\n");
                    result.append("Current:    ").append(currentHash).append("\n");
                    result.append("Blockchain: ").append(blockchainHash).append("\n");
                }
            } else {
                result.append("Cannot compare - blockchain hash not found\n");
            }
            
            // 5. Show credential data structure
            result.append("\nCredential Data Structure:\n");
            var credData = credential.getCredentialData();
            if (credData != null) {
                result.append("- Student Name: ").append(credData.getStudentName()).append("\n");
                result.append("- Student ID: ").append(credData.getStudentID()).append("\n");
                result.append("- Degree Program: ").append(credData.getDegreeProgram()).append("\n");
                result.append("- Unique Credential ID: ").append(credData.getUniqueCredentialID()).append("\n");
                if (credData.getIssuingUniversity() != null) {
                    result.append("- University Name: ").append(credData.getIssuingUniversity().getName()).append("\n");
                }
            }
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            logger.error("Failed to debug verification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Test endpoint to check credential retrieval without authentication
     * @param universityShortCode The university's short code
     * @return ResponseEntity with credential count
     */
    @GetMapping("/test-count")
    public ResponseEntity<String> testCredentialCount(@RequestParam String universityShortCode) {
        try {
            List<com.academic.credentialverification.entity.Credential> credentials = 
                credentialService.getAllCredentialsForUniversity(universityShortCode);
            
            return ResponseEntity.ok("Found " + credentials.size() + " credentials for university " + universityShortCode);
        } catch (Exception e) {
            logger.error("Failed to retrieve credential count", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Simple test to verify hash calculation consistency
     * @return ResponseEntity with hash test results
     */
    @GetMapping("/test-hash-consistency")
    public ResponseEntity<String> testHashConsistency() {
        try {
            StringBuilder result = new StringBuilder("Hash Consistency Test:\n");
            
            // Create test credential data
            CredentialData testData = new CredentialData();
            testData.setStudentName("Test Student");
            testData.setStudentID("TEST123");
            testData.setDegreeProgram("Computer Science");
            testData.setUniqueCredentialID("TEST-CRED-123");
            
            UniversityInfo universityInfo = new UniversityInfo();
            universityInfo.setName("Tech University");
            universityInfo.setShortCode("TU");
            universityInfo.setCountry("Test Country");
            testData.setIssuingUniversity(universityInfo);
            
            // Calculate hash multiple times
            String hash1 = credentialService.generateCredentialHash(testData);
            String hash2 = credentialService.generateCredentialHash(testData);
            String hash3 = credentialService.generateCredentialHash(testData);
            
            result.append("Hash 1: ").append(hash1).append("\n");
            result.append("Hash 2: ").append(hash2).append("\n");
            result.append("Hash 3: ").append(hash3).append("\n");
            result.append("All hashes match: ").append(hash1.equals(hash2) && hash2.equals(hash3)).append("\n");
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            logger.error("Failed to test hash consistency", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Test the complete verification flow with a known credential
     * @param credentialId The credential ID to test
     * @param universityShortCode The university short code
     * @return ResponseEntity with complete verification flow details
     */
    @GetMapping("/test-complete-verification")
    public ResponseEntity<String> testCompleteVerification(
            @RequestParam Long credentialId,
            @RequestParam String universityShortCode) {
        try {
            StringBuilder result = new StringBuilder("Complete Verification Flow Test:\n");
            result.append("Credential ID: ").append(credentialId).append("\n");
            result.append("University: ").append(universityShortCode).append("\n\n");
            
            // Step 1: Find credential in database
            Optional<com.academic.credentialverification.entity.Credential> credentialOpt = 
                credentialService.findCredentialById(credentialId, universityShortCode);
            
            if (credentialOpt.isEmpty()) {
                result.append("ERROR: Credential not found in database\n");
                return ResponseEntity.ok(result.toString());
            }
            
            var credential = credentialOpt.get();
            result.append("Step 1 - Database Record Found:\n");
            result.append("- Transaction Hash: ").append(credential.getBlockchainTxHash()).append("\n");
            result.append("- Official Reg ID: ").append(credential.getCredentialData().getOfficialRegId()).append("\n");
            result.append("- Status: ").append(credential.getStatus()).append("\n\n");
            
            // Step 2: Calculate current hash
            String currentHash = credentialService.generateCredentialHash(credential.getCredentialData());
            result.append("Step 2 - Current Hash Calculation:\n");
            result.append("- Current Hash: ").append(currentHash).append("\n\n");
            
            // Step 3: Try to extract hash from blockchain
            String blockchainHash = blockchainService.getCredentialHashFromTransaction(credential.getBlockchainTxHash());
            result.append("Step 3 - Blockchain Hash Extraction:\n");
            result.append("- Blockchain Hash: ").append(blockchainHash != null ? blockchainHash : "NULL").append("\n");
            result.append("- Extraction Success: ").append(blockchainHash != null).append("\n\n");
            
            // Step 4: Compare hashes
            if (blockchainHash != null) {
                boolean matches = currentHash.equals(blockchainHash);
                result.append("Step 4 - Hash Comparison:\n");
                result.append("- Hashes Match: ").append(matches).append("\n");
                result.append("- Current:    ").append(currentHash).append("\n");
                result.append("- Blockchain: ").append(blockchainHash).append("\n\n");
                
                if (!matches) {
                    result.append("MISMATCH ANALYSIS:\n");
                    result.append("- Current length: ").append(currentHash.length()).append("\n");
                    result.append("- Blockchain length: ").append(blockchainHash.length()).append("\n");
                    result.append("- First 10 chars match: ").append(currentHash.substring(0, 10).equals(blockchainHash.substring(0, 10))).append("\n");
                }
            } else {
                result.append("Step 4 - Fallback Verification:\n");
                boolean isValidOnBlockchain = blockchainService.isCredentialValid(currentHash);
                result.append("- Credential valid on blockchain: ").append(isValidOnBlockchain).append("\n");
            }
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            logger.error("Failed to test complete verification", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }

    /**
     * Test endpoint to debug hash calculation
     * @param credentialId The credential ID to debug
     * @param universityShortCode The university short code
     * @return ResponseEntity with hash calculation details
     */
    @GetMapping("/test-hash-calculation")
    public ResponseEntity<String> testHashCalculation(
            @RequestParam Long credentialId,
            @RequestParam String universityShortCode) {
        try {
            StringBuilder result = new StringBuilder("Hash Calculation Debug:\n");
            
            // Find the credential
            Optional<com.academic.credentialverification.entity.Credential> credentialOpt = 
                credentialService.findCredentialById(credentialId, universityShortCode);
            
            if (credentialOpt.isEmpty()) {
                result.append("ERROR: Credential not found\n");
                return ResponseEntity.ok(result.toString());
            }
            
            var credential = credentialOpt.get();
            var credData = credential.getCredentialData();
            
            result.append("Credential Data Fields:\n");
            result.append("- Student Name: ").append(credData.getStudentName()).append("\n");
            result.append("- Student ID: ").append(credData.getStudentID()).append("\n");
            result.append("- Degree Program: ").append(credData.getDegreeProgram()).append("\n");
            result.append("- Specialization: ").append(credData.getSpecialization()).append("\n");
            result.append("- Date of Graduation: ").append(credData.getDateOfGraduation()).append("\n");
            result.append("- CGPA: ").append(credData.getCgpa()).append("\n");
            result.append("- Percentage: ").append(credData.getPercentage()).append("\n");
            result.append("- Grading System: ").append(credData.getGradingSystem()).append("\n");
            result.append("- Unique Credential ID: ").append(credData.getUniqueCredentialID()).append("\n");
            
            if (credData.getIssuingUniversity() != null) {
                result.append("- University Name: ").append(credData.getIssuingUniversity().getName()).append("\n");
                result.append("- University Country: ").append(credData.getIssuingUniversity().getCountry()).append("\n");
            }
            
            if (credData.getMajorCourses() != null) {
                result.append("- Major Courses: ").append(credData.getMajorCourses()).append("\n");
            }
            
            // Calculate hash
            String calculatedHash = credentialService.generateCredentialHash(credData);
            result.append("\nCalculated Hash: ").append(calculatedHash).append("\n");
            
            // Get blockchain transaction hash
            result.append("Blockchain Tx Hash: ").append(credential.getBlockchainTxHash()).append("\n");
            
            // Try to get hash from blockchain
            String blockchainHash = blockchainService.getCredentialHashFromTransaction(credential.getBlockchainTxHash());
            result.append("Blockchain Hash: ").append(blockchainHash != null ? blockchainHash : "NULL").append("\n");
            
            // Check if they match
            if (blockchainHash != null) {
                boolean matches = calculatedHash.equals(blockchainHash);
                result.append("Hashes Match: ").append(matches).append("\n");
            }
            
            return ResponseEntity.ok(result.toString());
            
        } catch (Exception e) {
            logger.error("Failed to debug hash calculation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error: " + e.getMessage());
        }
    }
}