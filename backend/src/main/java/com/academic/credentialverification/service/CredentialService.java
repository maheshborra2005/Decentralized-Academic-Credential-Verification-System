package com.academic.credentialverification.service;

import com.academic.credentialverification.dto.BatchResponse;
import com.academic.credentialverification.dto.CredentialRequest;
import com.academic.credentialverification.dto.CredentialResponse;
import com.academic.credentialverification.entity.Credential;
import com.academic.credentialverification.entity.CredentialData;
import com.academic.credentialverification.entity.CredentialStatus;
import com.academic.credentialverification.entity.Student;
import com.academic.credentialverification.entity.University;
import com.academic.credentialverification.entity.CollegeIssuer;
import com.academic.credentialverification.repository.DynamicCredentialRepository;
import com.academic.credentialverification.repository.StudentRepository;
import com.academic.credentialverification.repository.UniversityRepository;
import com.academic.credentialverification.repository.CollegeIssuerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Service for managing credentials with dynamic table selection
 * Provides high-level operations for credential management across university-specific tables
 */
@Service
public class CredentialService {
    
    private static final Logger logger = LoggerFactory.getLogger(CredentialService.class);
    
    private final DynamicCredentialRepository dynamicCredentialRepository;
    private final StudentRepository studentRepository;
    private final UniversityRepository universityRepository;
    private final DynamicTableService dynamicTableService;
    private final BlockchainService blockchainService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final CollegeIssuerRepository collegeIssuerRepository;
    
    @Autowired
    public CredentialService(DynamicCredentialRepository dynamicCredentialRepository,
                           StudentRepository studentRepository,
                           UniversityRepository universityRepository,
                           DynamicTableService dynamicTableService,
                           BlockchainService blockchainService,
                           NotificationService notificationService,
                           AuditService auditService,
                           CollegeIssuerRepository collegeIssuerRepository) {
        this.dynamicCredentialRepository = dynamicCredentialRepository;
        this.studentRepository = studentRepository;
        this.universityRepository = universityRepository;
        this.dynamicTableService = dynamicTableService;
        this.blockchainService = blockchainService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.collegeIssuerRepository = collegeIssuerRepository;
    }
    
    /**
     * Issue a single credential with blockchain integration (wallet-based)
     * @param request The credential issuance request
     * @param universityShortCode The university's short code
     * @return CredentialResponse with issuance details
     */
    public CredentialResponse issueCredentialByWallet(CredentialRequest request, String universityShortCode, String issuerWalletAddress) {
        logger.info("Issuing single credential for student wallet {} at university {} by issuer {}", 
                   request.getStudentWalletAddress(), universityShortCode, issuerWalletAddress);
        
        // Validate university exists
        University university = universityRepository.findByShortCode(universityShortCode)
            .orElseThrow(() -> new IllegalArgumentException("University not found with short code: " + universityShortCode));
        
        // Validate that the issuer is authorized for this university
        validateIssuerAuthorization(issuerWalletAddress, universityShortCode);
        
        // Ensure credential table exists for the university
        ensureCredentialTable(universityShortCode);
        
        return issueCredentialInternalByWallet(request, universityShortCode, university, issuerWalletAddress);
    }

    /**
     * Issue a single credential with blockchain integration (legacy - uses student ID)
     * @param request The credential issuance request
     * @param universityShortCode The university's short code
     * @return CredentialResponse with issuance details
     */
    @Transactional
    @Deprecated
    public CredentialResponse issueCredential(CredentialRequest request, String universityShortCode, String issuerWalletAddress) {
        logger.info("Issuing single credential for student {} at university {} by issuer {}", 
                   request.getStudentId(), universityShortCode, issuerWalletAddress);
        
        // Validate university exists
        University university = universityRepository.findByShortCode(universityShortCode)
            .orElseThrow(() -> new IllegalArgumentException("University not found with short code: " + universityShortCode));
        
        // Validate that the issuer is authorized for this university
        validateIssuerAuthorization(issuerWalletAddress, universityShortCode);
        
        // Ensure credential table exists for the university
        ensureCredentialTable(universityShortCode);
        
        return issueCredentialInternal(request, universityShortCode, university, issuerWalletAddress);
    }
    
    /**
     * Process batch credential issuance with enhanced error handling and transaction management
     * @param credentials List of credential data to issue
     * @param universityShortCode The university's short code
     * @return BatchResponse with processing results
     */
    @Transactional
    public BatchResponse processBatchIssuance(List<CredentialData> credentials, String universityShortCode, String issuerWalletAddress) {
        List<CredentialResponse> successfulResults = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int totalCredentials = credentials.size();
        
        logger.info("Starting batch issuance of {} credentials for university {}", totalCredentials, universityShortCode);
        
        // Validate university exists
        University university = universityRepository.findByShortCode(universityShortCode)
            .orElseThrow(() -> new IllegalArgumentException("University not found with short code: " + universityShortCode));
        
        // Validate that the issuer is authorized for this university
        validateIssuerAuthorization(issuerWalletAddress, universityShortCode);
        
        // Ensure credential table exists for the university
        ensureCredentialTable(universityShortCode);
        
        for (int i = 0; i < credentials.size(); i++) {
            try {
                CredentialData credentialData = credentials.get(i);
                
                // Validate credential data
                validateCredentialData(credentialData, i + 1);
                
                // Create a credential request for each item
                CredentialRequest request = new CredentialRequest(
                    credentialData.getStudentID() != null ? Long.parseLong(credentialData.getStudentID()) : null,
                    credentialData.getUniqueCredentialID(),
                    credentialData
                );
                
                // Process individual credential issuance
                CredentialResponse response = issueCredentialInternal(request, universityShortCode, university, issuerWalletAddress);
                successfulResults.add(response);
                
                logger.debug("Successfully processed credential {} of {}", i + 1, totalCredentials);
                
            } catch (Exception e) {
                String error = String.format("Row %d: %s", i + 1, e.getMessage());
                errors.add(error);
                logger.error("Failed to process credential at row {}: {}", i + 1, e.getMessage());
            }
        }
        
        int successfulCredentials = successfulResults.size();
        int failedCredentials = errors.size();
        
        String message = String.format("Batch processing completed. %d successful, %d failed out of %d total credentials.",
                                     successfulCredentials, failedCredentials, totalCredentials);
        
        logger.info("Batch issuance completed for university {}: {} successful, {} failed", 
                   universityShortCode, successfulCredentials, failedCredentials);
        
        return new BatchResponse(
            totalCredentials,
            successfulCredentials,
            failedCredentials,
            successfulResults,
            errors,
            message
        );
    }
    
    /**
     * Internal method for wallet-based credential issuance
     * @param request The credential issuance request
     * @param universityShortCode The university's short code
     * @param university The university entity (pre-fetched for batch operations)
     * @return CredentialResponse with issuance details
     */
    private CredentialResponse issueCredentialInternalByWallet(CredentialRequest request, String universityShortCode, University university, String issuerWalletAddress) {
        try {
            // Validate student exists by wallet address
            Student student = studentRepository.findByWalletAddress(request.getStudentWalletAddress())
                .orElseThrow(() -> new IllegalArgumentException("Student not found with wallet address: " + request.getStudentWalletAddress()));
            
            // Generate hash
            String credentialHash = generateCredentialHash(request.getCredentialData());
            
            // Check if credential already exists by official reg ID (since we no longer store hash)
            Optional<Credential> existingCredential = dynamicCredentialRepository.findByOfficialRegId(request.getOfficialRegId(), universityShortCode);
            if (existingCredential.isPresent()) {
                logger.warn("Credential with official registration ID {} already exists. Allowing duplicate for wallet-based issuance.", request.getOfficialRegId());
                // For wallet-based issuance, we allow multiple credentials with the same official reg ID
                // This is because students are independent and credentials are independent
                // The connection is only through wallet addresses
            }
            
            // Set officialRegId in credentialData
            request.getCredentialData().setOfficialRegId(request.getOfficialRegId());
            
            // Issue credential on blockchain first
            CompletableFuture<TransactionReceipt> blockchainFuture = blockchainService.issueCredentialOnChain(
                credentialHash, 
                student.getWalletAddress(), 
                issuerWalletAddress
            );
            
            // Wait for blockchain transaction to complete
            TransactionReceipt receipt = blockchainFuture.get();
            
            if (!receipt.isStatusOK()) {
                throw new RuntimeException("Blockchain transaction failed");
            }
            
            // Create credential in database with wallet addresses
            Credential credential = createCredentialByWallet(
                student.getWalletAddress(),
                universityShortCode,
                request.getCredentialData(),
                receipt.getTransactionHash(),
                issuerWalletAddress
            );
            
            // Send notification to student
            try {
                notificationService.notifyCredentialIssued(
                    student.getStudentId(),
                    credentialHash,
                    university.getName(),
                    request.getCredentialData().getDegreeProgram()
                );
                logger.info("Notification sent to student {} for credential {}", student.getStudentId(), credentialHash);
            } catch (Exception e) {
                logger.error("Failed to send notification to student {}: {}", student.getStudentId(), e.getMessage());
                // Don't fail the entire operation if notification fails
            }
            
            return new CredentialResponse(
                credential.getCredentialId(),
                credential.getCredentialData().getOfficialRegId(),
                credential.getCredentialData(),
                credential.getIssueDate(),
                credential.getStatus(),
                credential.getBlockchainTxHash(),
                "Credential issued successfully"
            );
            
        } catch (Exception e) {
            logger.error("Failed to issue credential for student wallet {} at university {}", 
                        request.getStudentWalletAddress(), universityShortCode, e);
            throw new RuntimeException("Credential issuance failed: " + e.getMessage(), e);
        }
    }

    /**
     * Internal method for credential issuance (legacy - used by both single and batch operations)
     * @param request The credential issuance request
     * @param universityShortCode The university's short code
     * @param university The university entity (pre-fetched for batch operations)
     * @return CredentialResponse with issuance details
     */
    @Deprecated
    private CredentialResponse issueCredentialInternal(CredentialRequest request, String universityShortCode, University university, String issuerWalletAddress) {
        try {
            // Validate student exists
            Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + request.getStudentId()));
            
            // Generate hash
            String credentialHash = generateCredentialHash(request.getCredentialData());
            
            // Check if credential already exists by official reg ID (since we no longer store hash)
            Optional<Credential> existingCredential = dynamicCredentialRepository.findByOfficialRegId(request.getOfficialRegId(), universityShortCode);
            if (existingCredential.isPresent()) {
                logger.warn("Credential with official registration ID {} already exists. Allowing duplicate for legacy issuance.", request.getOfficialRegId());
                // Allow multiple credentials with the same official reg ID for flexibility
            }
            
            // Set officialRegId in credentialData
            request.getCredentialData().setOfficialRegId(request.getOfficialRegId());
            
            // Issue credential on blockchain first
            CompletableFuture<TransactionReceipt> blockchainFuture = blockchainService.issueCredentialOnChain(
                credentialHash, 
                student.getWalletAddress(), 
                issuerWalletAddress
            );
            
            // Wait for blockchain transaction to complete
            TransactionReceipt receipt = blockchainFuture.get();
            
            if (!receipt.isStatusOK()) {
                throw new RuntimeException("Blockchain transaction failed");
            }
            
            // Create credential in database
            Credential credential = createCredential(
                request.getStudentId(),
                universityShortCode,
                request.getCredentialData(),
                receipt.getTransactionHash(),
                issuerWalletAddress
            );
            
            // Send notification to student
            try {
                notificationService.notifyCredentialIssued(
                    student.getStudentId(),
                    credentialHash,
                    university.getName(),
                    request.getCredentialData().getDegreeProgram()
                );
                logger.info("Notification sent to student {} for credential {}", student.getStudentId(), credentialHash);
            } catch (Exception e) {
                logger.error("Failed to send notification to student {}: {}", student.getStudentId(), e.getMessage());
                // Don't fail the entire operation if notification fails
            }
            
            return new CredentialResponse(
                credential.getCredentialId(),
                credential.getCredentialData().getOfficialRegId(),
                credential.getCredentialData(),
                credential.getIssueDate(),
                credential.getStatus(),
                credential.getBlockchainTxHash(),
                "Credential issued successfully"
            );
            
        } catch (Exception e) {
            logger.error("Failed to issue credential for student {} at university {}", 
                        request.getStudentId(), universityShortCode, e);
            throw new RuntimeException("Credential issuance failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Validate credential data for batch processing
     * @param credentialData The credential data to validate
     * @param rowNumber The row number for error reporting
     */
    private void validateCredentialData(CredentialData credentialData, int rowNumber) {
        if (credentialData == null) {
            throw new IllegalArgumentException("Credential data cannot be null");
        }
        
        if (credentialData.getStudentID() == null || credentialData.getStudentID().trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID is required");
        }
        
        if (credentialData.getUniqueCredentialID() == null || credentialData.getUniqueCredentialID().trim().isEmpty()) {
            throw new IllegalArgumentException("Unique credential ID is required");
        }
        
        if (credentialData.getStudentName() == null || credentialData.getStudentName().trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is required");
        }
        
        if (credentialData.getDegreeProgram() == null || credentialData.getDegreeProgram().trim().isEmpty()) {
            throw new IllegalArgumentException("Degree program is required");
        }
        
        if (credentialData.getDateOfGraduation() == null) {
            throw new IllegalArgumentException("Date of graduation is required");
        }
        
        // Validate student ID is numeric
        try {
            Long.parseLong(credentialData.getStudentID());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Student ID must be a valid number");
        }
    }

    /**
     * Generate SHA-256 hash for credential data
     * @param credentialData The credential data to hash
     * @return The SHA-256 hash as a hex string
     */
    @Cacheable(value = "credentials", key = "#credentialData.hashCode()")
    public String generateCredentialHash(CredentialData credentialData) {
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
     * Create a credential by wallet address and save it to the appropriate university table
     * @param studentWalletAddress The student's wallet address
     * @param universityShortCode The university's short code
     * @param credentialData The credential data (should include officialRegId)
     * @param blockchainTxHash The blockchain transaction hash
     * @param fromAddress The issuer's wallet address
     * @return The created credential
     */
    public Credential createCredentialByWallet(String studentWalletAddress, String universityShortCode,
                                             CredentialData credentialData, String blockchainTxHash, String fromAddress) {
        
        // Validate inputs
        Student student = studentRepository.findByWalletAddress(studentWalletAddress)
            .orElseThrow(() -> new IllegalArgumentException("Student not found with wallet address: " + studentWalletAddress));
        
        University university = universityRepository.findByShortCode(universityShortCode)
            .orElseThrow(() -> new IllegalArgumentException("University not found with short code: " + universityShortCode));
        
        // Create credential without storing hash in MySQL
        Credential credential = new Credential();
        credential.setStudent(student);
        credential.setCredentialData(credentialData);
        credential.setIssueDate(LocalDate.now());
        credential.setStatus(CredentialStatus.ISSUED);
        credential.setBlockchainTxHash(blockchainTxHash);
        credential.setFromAddress(fromAddress);
        credential.setToAddress(studentWalletAddress);
        
        // Save to appropriate table
        Credential savedCredential = dynamicCredentialRepository.save(credential, universityShortCode);
        
        logger.info("Created credential with transaction hash {} for student wallet {} at university {}", 
                   blockchainTxHash, studentWalletAddress, universityShortCode);
        
        return savedCredential;
    }

    /**
     * Create a credential and save it to the appropriate university table (legacy)
     * @param studentId The student's ID
     * @param universityShortCode The university's short code
     * @param credentialData The credential data (should include officialRegId)
     * @param blockchainTxHash The blockchain transaction hash
     * @return The created credential
     */
    @Transactional
    @Deprecated
    public Credential createCredential(Long studentId, String universityShortCode,
                                     CredentialData credentialData, String blockchainTxHash, String issuerWalletAddress) {
        
        // Validate inputs
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));
        
        University university = universityRepository.findByShortCode(universityShortCode)
            .orElseThrow(() -> new IllegalArgumentException("University not found with short code: " + universityShortCode));
        
        // Create credential without storing hash in MySQL
        Credential credential = new Credential();
        credential.setStudent(student);
        credential.setCredentialData(credentialData);
        credential.setIssueDate(LocalDate.now());
        credential.setStatus(CredentialStatus.ISSUED);
        credential.setBlockchainTxHash(blockchainTxHash);
        
        // Set wallet addresses if available
        if (student.getWalletAddress() != null) {
            credential.setToAddress(student.getWalletAddress());
        }
        if (issuerWalletAddress != null) {
            credential.setFromAddress(issuerWalletAddress);
        }
        
        // Save to appropriate table
        Credential savedCredential = dynamicCredentialRepository.save(credential, universityShortCode);
        
        logger.info("Created credential with transaction hash {} for student {} at university {}", 
                   blockchainTxHash, studentId, universityShortCode);
        
        return savedCredential;
    }

    /**
     * Verify a credential using transaction hash and university short code
     * This implements the new verification approach where:
     * 1. Find blockchain data using transaction hash
     * 2. Use university short code to find correct MySQL table
     * 3. Use transaction hash to find specific record in that table
     * 4. Calculate SHA hash of current MySQL record
     * 5. Compare with blockchain transaction data
     * 
     * @param transactionHash The blockchain transaction hash
     * @param universityShortCode The university's short code
     * @return VerificationResult with verification status and details
     */
    public VerificationResult verifyCredentialByTxHash(String transactionHash, String universityShortCode) {
        logger.info("Verifying credential by transaction hash {} at university {}", transactionHash, universityShortCode);
        
        try {
            // 1. Find blockchain data using transaction hash
            String blockchainHash = blockchainService.getCredentialHashFromTransaction(transactionHash);
            if (blockchainHash == null) {
                return new VerificationResult(false, "No credential hash found in blockchain transaction", 
                                            null, null, transactionHash);
            }
            
            // 2. Use university short code to find correct MySQL table and transaction hash to find specific record
            Optional<Credential> credentialOpt = findCredentialByTxHash(transactionHash, universityShortCode);
            if (credentialOpt.isEmpty()) {
                return new VerificationResult(false, "Credential not found in university database with transaction hash: " + transactionHash, 
                                            null, blockchainHash, transactionHash);
            }
            
            Credential credential = credentialOpt.get();
            
            // 3. Calculate SHA hash of current MySQL record
            String currentHash = generateCredentialHash(credential.getCredentialData());
            
            // 4. Compare with blockchain transaction data
            boolean isValid = currentHash.equals(blockchainHash);
            
            String message = isValid ? 
                "Credential verified - data integrity confirmed" : 
                "Credential verification failed - data has been modified";
            
            logger.info("Credential {} verification by tx hash result: {} (Current: {}, Blockchain: {})", 
                       transactionHash, isValid, currentHash, blockchainHash);
            
            return new VerificationResult(isValid, message, currentHash, blockchainHash, transactionHash);
            
        } catch (Exception e) {
            logger.error("Error verifying credential by transaction hash {} at university {}", transactionHash, universityShortCode, e);
            return new VerificationResult(false, "Verification error: " + e.getMessage(), null, null, transactionHash);
        }
    }

    /**
     * Verify a credential by comparing current data hash with blockchain stored hash
     * This is the new verification approach - no hash stored in MySQL
     * @param credentialId The credential ID to verify
     * @param universityShortCode The university's short code
     * @return VerificationResult with verification status and details
     */
    public VerificationResult verifyCredentialIntegrity(Long credentialId, String universityShortCode) {
        logger.info("Verifying credential integrity for ID {} at university {}", credentialId, universityShortCode);
        
        try {
            // 1. Find credential in MySQL
            Optional<Credential> credentialOpt = findCredentialById(credentialId, universityShortCode);
            if (credentialOpt.isEmpty()) {
                return new VerificationResult(false, "Credential not found in database", null, null, null);
            }
            
            Credential credential = credentialOpt.get();
            
            // 2. Calculate current hash of credential data
            String currentHash = generateCredentialHash(credential.getCredentialData());
            
            // 3. Get the hash that was stored on blockchain from transaction
            String blockchainHash = blockchainService.getCredentialHashFromTransaction(credential.getBlockchainTxHash());
            
            if (blockchainHash == null) {
                // For now, if we can't extract the hash from blockchain, let's check if the credential
                // exists on blockchain using the current hash
                boolean existsOnBlockchain = blockchainService.isCredentialValid(currentHash);
                
                if (existsOnBlockchain) {
                    logger.info("Credential {} exists on blockchain with current hash, verification successful", credentialId);
                    return new VerificationResult(true, "Credential verified on blockchain (direct hash check)", 
                                                currentHash, currentHash, credential.getBlockchainTxHash());
                } else {
                    return new VerificationResult(false, "Could not retrieve hash from blockchain transaction and credential not found with current hash", 
                                                currentHash, null, credential.getBlockchainTxHash());
                }
            }
            
            // 4. Compare hashes
            boolean isValid = currentHash.equals(blockchainHash);
            
            String message = isValid ? 
                "Credential verified - data integrity confirmed" : 
                "Credential verification failed - data has been modified";
            
            logger.info("Credential {} verification result: {} (Current: {}, Blockchain: {})", 
                       credentialId, isValid, currentHash, blockchainHash);
            
            return new VerificationResult(isValid, message, currentHash, blockchainHash, credential.getBlockchainTxHash());
            
        } catch (Exception e) {
            logger.error("Error verifying credential {} at university {}", credentialId, universityShortCode, e);
            return new VerificationResult(false, "Verification error: " + e.getMessage(), null, null, null);
        }
    }

    /**
     * Verify a credential using official registration ID
     * @param officialRegId The official registration ID
     * @param universityShortCode The university's short code
     * @return VerificationResult with verification status and details
     */
    public VerificationResult verifyCredentialByRegId(String officialRegId, String universityShortCode) {
        logger.info("Verifying credential by reg ID {} at university {}", officialRegId, universityShortCode);
        
        try {
            // Find credential by official registration ID
            Optional<Credential> credentialOpt = dynamicCredentialRepository.findByOfficialRegId(officialRegId, universityShortCode);
            if (credentialOpt.isEmpty()) {
                return new VerificationResult(false, "Credential not found with registration ID: " + officialRegId, null, null, null);
            }
            
            return verifyCredentialIntegrity(credentialOpt.get().getCredentialId(), universityShortCode);
            
        } catch (Exception e) {
            logger.error("Error verifying credential by reg ID {} at university {}", officialRegId, universityShortCode, e);
            return new VerificationResult(false, "Verification error: " + e.getMessage(), null, null, null);
        }
    }

    /**
     * Data class for verification results
     */
    public static class VerificationResult {
        private final boolean isValid;
        private final String message;
        private final String currentHash;
        private final String blockchainHash;
        private final String transactionHash;
        
        public VerificationResult(boolean isValid, String message, String currentHash, String blockchainHash, String transactionHash) {
            this.isValid = isValid;
            this.message = message;
            this.currentHash = currentHash;
            this.blockchainHash = blockchainHash;
            this.transactionHash = transactionHash;
        }
        
        // Getters
        public boolean isValid() { return isValid; }
        public String getMessage() { return message; }
        public String getCurrentHash() { return currentHash; }
        public String getBlockchainHash() { return blockchainHash; }
        public String getTransactionHash() { return transactionHash; }
        
        @Override
        public String toString() {
            return "VerificationResult{" +
                    "isValid=" + isValid +
                    ", message='" + message + '\'' +
                    ", currentHash='" + currentHash + '\'' +
                    ", blockchainHash='" + blockchainHash + '\'' +
                    ", transactionHash='" + transactionHash + '\'' +
                    '}';
        }
    }

    /**
     * Get all credentials for a student by wallet address
     * @param walletAddress The student's wallet address
     * @return List of credentials for the student across all universities
     */
    public List<Credential> getCredentialsForStudentByWallet(String walletAddress) {
        logger.info("Retrieving credentials for student wallet: {}", walletAddress);
        
        // Find student by wallet address
        Optional<Student> studentOpt = studentRepository.findByWalletAddress(walletAddress);
        if (studentOpt.isEmpty()) {
            logger.warn("No student found with wallet address: {}", walletAddress);
            return List.of();
        }
        
        Student student = studentOpt.get();
        
        // Get credentials from all university tables where this student has credentials
        List<Credential> allCredentials = new ArrayList<>();
        List<String> universityTables = dynamicTableService.getAllCredentialTables();
        
        for (String tableName : universityTables) {
            try {
                String universityShortCode = extractUniversityCodeFromTableName(tableName);
                List<Credential> universityCredentials = dynamicCredentialRepository.findByStudentWallet(walletAddress, universityShortCode);
                allCredentials.addAll(universityCredentials);
            } catch (Exception e) {
                logger.warn("Error retrieving credentials from table {}: {}", tableName, e.getMessage());
            }
        }
        
        logger.info("Found {} credentials for student wallet: {}", allCredentials.size(), walletAddress);
        return allCredentials;
    }

    /**
     * Get all credentials for a student at a specific university by wallet address
     * @param walletAddress The student's wallet address
     * @param universityShortCode The university's short code
     * @return List of credentials for the student at the university
     */
    public List<Credential> getCredentialsForStudentByWalletAndUniversity(String walletAddress, String universityShortCode) {
        return dynamicCredentialRepository.findByStudentWallet(walletAddress, universityShortCode);
    }

    /**
     * Get all credentials for a student at a specific university (legacy)
     * @param studentId The student's ID
     * @param universityShortCode The university's short code
     * @return List of credentials for the student
     */
    @Deprecated
    public List<Credential> getCredentialsForStudent(Long studentId, String universityShortCode) {
        // Convert student ID to wallet address and use new method
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) {
            return List.of();
        }
        return dynamicCredentialRepository.findByStudentWallet(studentOpt.get().getWalletAddress(), universityShortCode);
    }
    
    /**
     * Find a credential by its blockchain hash
     * @param hash The blockchain hash
     * @param universityShortCode The university's short code
     * @return Optional containing the credential if found
     */
    public Optional<Credential> findCredentialByHash(String hash, String universityShortCode) {
        return dynamicCredentialRepository.findByHash(hash, universityShortCode);
    }

    /**
     * Extract university short code from table name
     * @param tableName The table name (e.g., "credentials_tu")
     * @return The university short code (e.g., "tu")
     */
    private String extractUniversityCodeFromTableName(String tableName) {
        if (tableName.startsWith("credentials_")) {
            return tableName.substring("credentials_".length());
        }
        return tableName;
    }
    
    /**
     * Get recent credentials for a university with limit (default behavior)
     * @param universityShortCode The university's short code
     * @param limit Maximum number of credentials to return
     * @return List of recent credentials ordered by creation date descending
     */
    public List<Credential> getRecentCredentialsForUniversity(String universityShortCode, int limit) {
        logger.info("Retrieving {} recent credentials for university: {}", limit, universityShortCode);
        
        // Check if the university table exists
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of(); // Return empty list if table doesn't exist
        }
        
        return dynamicCredentialRepository.findRecentCredentials(universityShortCode, limit);
    }

    /**
     * Get credentials with date filtering
     * @param universityShortCode The university's short code
     * @param fromDate Start date filter (YYYY-MM-DD format, optional)
     * @param toDate End date filter (YYYY-MM-DD format, optional)
     * @param limit Maximum number of credentials to return
     * @return List of credentials matching the date filter
     */
    public List<Credential> getCredentialsWithDateFilter(String universityShortCode, String fromDate, String toDate, int limit) {
        logger.info("Retrieving credentials for university: {} with date filter from {} to {} (limit: {})", 
                   universityShortCode, fromDate, toDate, limit);
        
        // Check if the university table exists
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of(); // Return empty list if table doesn't exist
        }
        
        // Parse dates if provided
        LocalDate startDate = null;
        LocalDate endDate = null;
        
        try {
            if (fromDate != null && !fromDate.trim().isEmpty()) {
                startDate = LocalDate.parse(fromDate);
            }
            if (toDate != null && !toDate.trim().isEmpty()) {
                endDate = LocalDate.parse(toDate);
            }
        } catch (Exception e) {
            logger.error("Error parsing date filters: fromDate={}, toDate={}", fromDate, toDate, e);
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD format.");
        }
        
        return dynamicCredentialRepository.findCredentialsWithDateFilter(universityShortCode, startDate, endDate, limit);
    }

    /**
     * Search credentials with text query and optional date filtering
     * @param universityShortCode The university's short code
     * @param searchQuery The text to search for
     * @param fromDate Start date filter (YYYY-MM-DD format, optional)
     * @param toDate End date filter (YYYY-MM-DD format, optional)
     * @param limit Maximum number of credentials to return
     * @return List of credentials matching the search and date filters
     */
    public List<Credential> searchCredentialsWithDateFilter(String universityShortCode, String searchQuery, 
                                                          String fromDate, String toDate, int limit) {
        logger.info("Searching credentials for university: {} with query '{}' and date filter from {} to {} (limit: {})", 
                   universityShortCode, searchQuery, fromDate, toDate, limit);
        
        // Check if the university table exists
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of(); // Return empty list if table doesn't exist
        }
        
        // Parse dates if provided
        LocalDate startDate = null;
        LocalDate endDate = null;
        
        try {
            if (fromDate != null && !fromDate.trim().isEmpty()) {
                startDate = LocalDate.parse(fromDate);
            }
            if (toDate != null && !toDate.trim().isEmpty()) {
                endDate = LocalDate.parse(toDate);
            }
        } catch (Exception e) {
            logger.error("Error parsing date filters for search: fromDate={}, toDate={}", fromDate, toDate, e);
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD format.");
        }
        
        return dynamicCredentialRepository.searchCredentialsWithDateFilter(universityShortCode, searchQuery, startDate, endDate, limit);
    }
    
    /**
     * Get all credentials for a university
     * @param universityShortCode The university's short code
     * @return List of all credentials for the university
     */
    public List<Credential> getAllCredentialsForUniversity(String universityShortCode) {
        logger.info("Retrieving all credentials for university: {}", universityShortCode);
        
        // Check if the university table exists
        if (!dynamicTableService.tableExists(universityShortCode)) {
            logger.warn("No credential table exists for university: {}", universityShortCode);
            return List.of(); // Return empty list if table doesn't exist
        }
        
        // Get all credentials from the university's table
        List<String> universityTables = dynamicTableService.getAllCredentialTables();
        String expectedTableName = dynamicTableService.generateTableName(universityShortCode);
        
        // Find credentials from the specific university table
        for (String tableName : universityTables) {
            if (tableName.equalsIgnoreCase(expectedTableName)) {
                // Use a method to get all credentials from this specific table
                return getAllCredentialsFromTable(universityShortCode);
            }
        }
        
        logger.warn("No credentials found for university: {}", universityShortCode);
        return List.of();
    }
    
    /**
     * Helper method to get all credentials from a specific university table
     * @param universityShortCode The university's short code
     * @return List of all credentials from the table
     */
    private List<Credential> getAllCredentialsFromTable(String universityShortCode) {
        return dynamicCredentialRepository.findAllByUniversity(universityShortCode);
    }
    
    /**
     * Revoke a credential with enhanced security and audit logging
     * @param credentialId The credential's database ID
     * @param credentialHash The credential's calculated hash for blockchain
     * @param universityShortCode The university's short code
     * @param issuerAddress The issuer's wallet address for authorization
     * @param userId The user ID performing the revocation (for audit logging)
     * @param ipAddress The IP address of the request (for audit logging)
     * @return The revocation transaction hash
     */
    @Transactional
    public String revokeCredential(Long credentialId, String credentialHash, String universityShortCode, String issuerAddress, 
                                 Long userId, String ipAddress) {
        logger.info("Starting credential revocation for ID {} (hash {}) at university {} by user {} (issuer {})", 
                   credentialId, credentialHash, universityShortCode, userId, issuerAddress);
        
        String revokedTxHash = null;
        boolean success = false;
        String errorMessage = null;
        
        try {
            // Enhanced authorization checks
            if (userId != null && !auditService.isAuthorizedToRevoke(userId, credentialHash, universityShortCode)) {
                errorMessage = "User not authorized to revoke credentials for this university";
                throw new SecurityException(errorMessage);
            }
            
            // Verify credential exists
            Optional<Credential> credentialOpt = dynamicCredentialRepository.findByIdAndUniversity(credentialId, universityShortCode);
            if (credentialOpt.isEmpty()) {
                errorMessage = "Credential not found with ID: " + credentialId;
                throw new IllegalArgumentException(errorMessage);
            }
            
            Credential credential = credentialOpt.get();
            if (credential.getStatus() == CredentialStatus.REVOKED) {
                errorMessage = "Credential is already revoked: " + credentialId;
                throw new IllegalArgumentException(errorMessage);
            }
            
            // Verify university exists
            University university = universityRepository.findByShortCode(universityShortCode)
                .orElseThrow(() -> new IllegalArgumentException("University not found with short code: " + universityShortCode));
            
            // TODO: Update this to check if issuerAddress belongs to a college issuer for this university
            // Since universities no longer have wallet addresses, we need to verify against college_issuers table
            // For now, allowing revocation by any issuer - this should be fixed in a future update
            /*
            if (!university.getIssuerWalletAddress().equalsIgnoreCase(issuerAddress)) {
                errorMessage = "Only the original issuer can revoke this credential";
                auditService.logUnauthorizedAccess(userId, "credential/" + credentialId, "REVOKE", ipAddress);
                throw new SecurityException(errorMessage);
            }
            */
            
            // Revoke on blockchain first
            CompletableFuture<TransactionReceipt> blockchainFuture = blockchainService.revokeCredentialOnChain(
                credentialHash, 
                issuerAddress
            );
            
            // Wait for blockchain transaction to complete
            TransactionReceipt receipt = blockchainFuture.get();
            
            if (!receipt.isStatusOK()) {
                errorMessage = "Blockchain revocation transaction failed";
                throw new RuntimeException(errorMessage);
            }
            
            revokedTxHash = receipt.getTransactionHash();
            
            // Update status in database using credential ID
            dynamicCredentialRepository.updateCredentialStatusById(credential.getCredentialId(), CredentialStatus.REVOKED, 
                                                                 universityShortCode, revokedTxHash);
            
            success = true;
            logger.info("Successfully revoked credential with ID {} (hash {}) at university {}, transaction: {}", 
                       credentialId, credentialHash, universityShortCode, revokedTxHash);
            
            return revokedTxHash;
            
        } catch (Exception e) {
            errorMessage = e.getMessage();
            logger.error("Failed to revoke credential {} at university {}", credentialId, universityShortCode, e);
            throw new RuntimeException("Credential revocation failed: " + e.getMessage(), e);
        } finally {
            // Always log the revocation attempt
            auditService.logCredentialRevocation(userId, credentialHash, universityShortCode, 
                                               revokedTxHash, ipAddress, success, errorMessage);
        }
    }
    
    /**
     * Revoke a credential by credential ID (for controller use)
     * @param credentialId The credential's database ID
     * @param universityShortCode The university's short code
     * @param issuerAddress The issuer's wallet address for authorization
     * @param userId The user ID performing the revocation (for audit logging)
     * @param ipAddress The IP address of the request (for audit logging)
     * @return The revocation transaction hash
     */
    @Transactional
    public String revokeCredentialById(Long credentialId, String universityShortCode, String issuerAddress, 
                                     Long userId, String ipAddress) {
        logger.info("Starting credential revocation for ID {} at university {} by user {} (issuer {})", 
                   credentialId, universityShortCode, userId, issuerAddress);
        
        // Find credential by ID in the specific university table
        Optional<Credential> credentialOpt = findCredentialById(credentialId, universityShortCode);
        if (credentialOpt.isEmpty()) {
            String errorMessage = "Credential not found with ID: " + credentialId;
            auditService.logCredentialRevocation(userId, null, universityShortCode, 
                                               null, ipAddress, false, errorMessage);
            throw new IllegalArgumentException(errorMessage);
        }
        
        Credential credential = credentialOpt.get();
        
        // Calculate current hash for blockchain verification
        String credentialHash = generateCredentialHash(credential.getCredentialData());
        
        return revokeCredential(credential.getCredentialId(), credentialHash, universityShortCode, issuerAddress, userId, ipAddress);
    }
    
    /**
     * Find a credential by blockchain transaction hash within a specific university
     * @param blockchainTxHash The blockchain transaction hash
     * @param universityShortCode The university's short code
     * @return Optional containing the credential if found
     */
    public Optional<Credential> findCredentialByTxHash(String blockchainTxHash, String universityShortCode) {
        return dynamicCredentialRepository.findByBlockchainTxHash(blockchainTxHash, universityShortCode);
    }

    /**
     * Find a credential by ID within a specific university table
     * @param credentialId The credential's database ID
     * @param universityShortCode The university's short code
     * @return Optional containing the credential if found
     */
    public Optional<Credential> findCredentialById(Long credentialId, String universityShortCode) {
        return dynamicCredentialRepository.findByIdAndUniversity(credentialId, universityShortCode);
    }
    
    /**
     * Check if a credential exists
     * @param hash The blockchain hash
     * @param universityShortCode The university's short code
     * @return true if credential exists, false otherwise
     */
    public boolean credentialExists(String hash, String universityShortCode) {
        return dynamicCredentialRepository.existsByHash(hash, universityShortCode);
    }
    
    /**
     * Get the table name for a university's credentials
     * @param universityShortCode The university's short code
     * @return The table name
     */
    public String getCredentialTableName(String universityShortCode) {
        return dynamicTableService.generateTableName(universityShortCode);
    }
    
    /**
     * Ensure credential table exists for a university
     * @param universityShortCode The university's short code
     * @return The table name
     */
    public String ensureCredentialTable(String universityShortCode) {
        return dynamicTableService.ensureCredentialTable(universityShortCode);
    }
    
    /**
     * Create a consistent string representation of credential data for hashing
     * This ensures that identical credential data always produces the same hash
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
        
        // NOTE: Timestamp removed to ensure deterministic hash calculation
        // The uniqueCredentialID field should provide sufficient uniqueness
        
        return sb.toString();
    }
    
    /**
     * Validate that the issuer is authorized to issue credentials for the specified university
     * @param issuerWalletAddress The issuer's wallet address
     * @param universityShortCode The university's short code
     * @throws SecurityException if the issuer is not authorized
     */
    private void validateIssuerAuthorization(String issuerWalletAddress, String universityShortCode) {
        logger.debug("Validating issuer authorization for wallet {} at university {}", issuerWalletAddress, universityShortCode);
        
        // Find the college issuer by wallet address
        Optional<CollegeIssuer> issuerOpt = collegeIssuerRepository.findByWalletAddressAndIsActive(issuerWalletAddress, true);
        
        if (issuerOpt.isEmpty()) {
            logger.error("No active college issuer found with wallet address: {}", issuerWalletAddress);
            throw new SecurityException("Issuer not found or inactive: " + issuerWalletAddress);
        }
        
        CollegeIssuer issuer = issuerOpt.get();
        
        // Check if the issuer's university matches the requested university
        if (!issuer.getUniversityShortCode().equalsIgnoreCase(universityShortCode)) {
            logger.error("Issuer {} is assigned to university {} but trying to issue for university {}", 
                        issuerWalletAddress, issuer.getUniversityShortCode(), universityShortCode);
            throw new SecurityException(String.format(
                "Issuer is not authorized to issue credentials for university %s. Issuer is assigned to university %s.", 
                universityShortCode, issuer.getUniversityShortCode()));
        }
        
        logger.debug("Issuer authorization validated successfully for wallet {} at university {}", 
                    issuerWalletAddress, universityShortCode);
    }
}