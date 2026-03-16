package com.academic.credentialverification.service;

import com.academic.credentialverification.dto.StudentResponse;
import com.academic.credentialverification.dto.CredentialSummaryResponse;
import com.academic.credentialverification.dto.ShareLinkResponse;
import com.academic.credentialverification.entity.Student;
import com.academic.credentialverification.entity.StudentCredential;
import com.academic.credentialverification.entity.Credential;
import com.academic.credentialverification.entity.ShareLink;
import com.academic.credentialverification.repository.StudentRepository;
import com.academic.credentialverification.repository.StudentCredentialRepository;
import com.academic.credentialverification.repository.DynamicCredentialRepository;
import com.academic.credentialverification.repository.ShareLinkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for student-specific operations including wallet integration and credential management
 */
@Service
@Transactional
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentCredentialRepository studentCredentialRepository;

    @Autowired
    private DynamicCredentialRepository dynamicCredentialRepository;

    @Autowired
    private ShareLinkRepository shareLinkRepository;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    /**
     * Connect or update wallet address for a student
     */
    public StudentResponse connectWallet(String studentEmail, String walletAddress) {
        // Find student by email through student credentials
        StudentCredential studentCredential = studentCredentialRepository.findByLoginEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Student student = studentCredential.getStudent();
        
        // Check if wallet address is already in use by another student
        if (studentRepository.existsByWalletAddress(walletAddress)) {
            Student existingStudent = studentRepository.findByWalletAddress(walletAddress)
                    .orElseThrow(() -> new RuntimeException("Wallet address validation error"));
            
            if (!existingStudent.getStudentId().equals(student.getStudentId())) {
                throw new RuntimeException("Wallet address is already connected to another account");
            }
        }

        // Update wallet address
        student.setWalletAddress(walletAddress);
        student = studentRepository.save(student);

        return mapToStudentResponse(student);
    }

    /**
     * Get student profile information by email (legacy method)
     */
    public StudentResponse getStudentProfile(String studentEmail) {
        StudentCredential studentCredential = studentCredentialRepository.findByLoginEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return mapToStudentResponse(studentCredential.getStudent());
    }

    /**
     * Get student profile information by wallet address (new method for wallet-based auth)
     */
    public StudentResponse getStudentProfileByWallet(String walletAddress) {
        Student student = studentRepository.findByWalletAddress(walletAddress)
                .orElseThrow(() -> new RuntimeException("Student not found with wallet address: " + walletAddress));

        return mapToStudentResponse(student);
    }

    /**
     * Get student profile by identifier (email or wallet address)
     */
    public StudentResponse getStudentProfileByIdentifier(String identifier) {
        // Check if it's a wallet address (starts with 0x and is 42 characters)
        if (identifier.startsWith("0x") && identifier.length() == 42) {
            return getStudentProfileByWallet(identifier);
        } else {
            return getStudentProfile(identifier);
        }
    }

    /**
     * Get all credentials for a student by email (legacy method)
     */
    public List<CredentialSummaryResponse> getStudentCredentials(String studentEmail) {
        StudentCredential studentCredential = studentCredentialRepository.findByLoginEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Student student = studentCredential.getStudent();
        
        // Get credentials from all university tables
        List<Credential> credentials = dynamicCredentialRepository.findAllCredentialsByStudentId(student.getWalletAddress());
        
        return credentials.stream()
                .map(this::mapToCredentialSummaryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all credentials for a student by wallet address (new method for wallet-based auth)
     */
    public List<CredentialSummaryResponse> getStudentCredentialsByWallet(String walletAddress) {
        Student student = studentRepository.findByWalletAddress(walletAddress)
                .orElseThrow(() -> new RuntimeException("Student not found with wallet address: " + walletAddress));
        
        // Get credentials from all university tables by wallet address
        List<Credential> credentials = dynamicCredentialRepository.findAllCredentialsByWalletAddress(walletAddress);
        
        return credentials.stream()
                .map(this::mapToCredentialSummaryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get credentials by identifier (email or wallet address)
     */
    public List<CredentialSummaryResponse> getStudentCredentialsByIdentifier(String identifier) {
        // Check if it's a wallet address (starts with 0x and is 42 characters)
        if (identifier.startsWith("0x") && identifier.length() == 42) {
            return getStudentCredentialsByWallet(identifier);
        } else {
            return getStudentCredentials(identifier);
        }
    }

    /**
     * Get detailed credential information by credential ID
     */
    public CredentialSummaryResponse getCredentialDetail(String studentEmail, Long credentialId) {
        StudentCredential studentCredential = studentCredentialRepository.findByLoginEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Student student = studentCredential.getStudent();
        
        // Find credential across all university tables
        Credential credential = dynamicCredentialRepository.findCredentialByIdAndStudentWallet(credentialId, student.getWalletAddress())
                .orElseThrow(() -> new RuntimeException("Credential not found or access denied"));

        return mapToCredentialSummaryResponse(credential);
    }

    /**
     * Generate a shareable link for a specific credential
     */
    public ShareLinkResponse generateShareLink(String studentEmail, Long credentialId) {
        StudentCredential studentCredential = studentCredentialRepository.findByLoginEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Student student = studentCredential.getStudent();
        
        // Verify student owns this credential
        Credential credential = dynamicCredentialRepository.findCredentialByIdAndStudentWallet(credentialId, student.getWalletAddress())
                .orElseThrow(() -> new RuntimeException("Credential not found or access denied"));

        // Check if active share link already exists
        List<ShareLink> existingLinks = shareLinkRepository.findByCredentialIdAndIsActiveTrue(credential.getCredentialId());
        ShareLink existingLink = existingLinks.isEmpty() ? null : existingLinks.get(0);

        if (existingLink != null && existingLink.getExpiresAt().isAfter(Instant.now())) {
            // Return existing active link
            String shareUrl = frontendUrl + "/verify/link/" + existingLink.getUniqueToken();
            return new ShareLinkResponse(shareUrl, existingLink.getUniqueToken(), 
                                       existingLink.getExpiresAt(), existingLink.getIsActive());
        }

        // Deactivate existing link if expired
        if (existingLink != null) {
            existingLink.setIsActive(false);
            shareLinkRepository.save(existingLink);
        }

        // Generate new share link
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        Instant expiresAt = Instant.now().plus(30, ChronoUnit.DAYS); // 30 days expiration

        ShareLink shareLink = new ShareLink();
        shareLink.setCredentialId(credential.getCredentialId());
        shareLink.setUniqueToken(token);
        shareLink.setIsActive(true);
        shareLink.setExpiresAt(expiresAt);

        shareLink = shareLinkRepository.save(shareLink);

        String shareUrl = frontendUrl + "/verify/link/" + token;
        return new ShareLinkResponse(shareUrl, token, expiresAt, true);
    }

    /**
     * Get detailed credential information by credential ID using identifier (email or wallet address)
     */
    public CredentialSummaryResponse getCredentialDetailByIdentifier(String identifier, Long credentialId) {
        // Check if it's a wallet address (starts with 0x and is 42 characters)
        if (identifier.startsWith("0x") && identifier.length() == 42) {
            return getCredentialDetailByWallet(identifier, credentialId);
        } else {
            return getCredentialDetail(identifier, credentialId);
        }
    }

    /**
     * Get detailed credential information by credential ID using wallet address
     */
    public CredentialSummaryResponse getCredentialDetailByWallet(String walletAddress, Long credentialId) {
        Student student = studentRepository.findByWalletAddress(walletAddress)
                .orElseThrow(() -> new RuntimeException("Student not found with wallet address: " + walletAddress));
        
        // Find credential across all university tables
        Credential credential = dynamicCredentialRepository.findCredentialByIdAndStudentWallet(credentialId, student.getWalletAddress())
                .orElseThrow(() -> new RuntimeException("Credential not found or access denied"));

        return mapToCredentialSummaryResponse(credential);
    }

    /**
     * Generate a shareable link for a specific credential using identifier (email or wallet address)
     */
    public ShareLinkResponse generateShareLinkByIdentifier(String identifier, Long credentialId) {
        // Check if it's a wallet address (starts with 0x and is 42 characters)
        if (identifier.startsWith("0x") && identifier.length() == 42) {
            return generateShareLinkByWallet(identifier, credentialId);
        } else {
            return generateShareLink(identifier, credentialId);
        }
    }

    /**
     * Generate a shareable link for a specific credential using wallet address
     */
    public ShareLinkResponse generateShareLinkByWallet(String walletAddress, Long credentialId) {
        Student student = studentRepository.findByWalletAddress(walletAddress)
                .orElseThrow(() -> new RuntimeException("Student not found with wallet address: " + walletAddress));
        
        // Verify student owns this credential
        Credential credential = dynamicCredentialRepository.findCredentialByIdAndStudentWallet(credentialId, student.getWalletAddress())
                .orElseThrow(() -> new RuntimeException("Credential not found or access denied"));

        // Check if active share link already exists
        List<ShareLink> existingLinks = shareLinkRepository.findByCredentialIdAndIsActiveTrue(credential.getCredentialId());
        ShareLink existingLink = existingLinks.isEmpty() ? null : existingLinks.get(0);

        if (existingLink != null && existingLink.getExpiresAt().isAfter(Instant.now())) {
            // Return existing active link
            String shareUrl = frontendUrl + "/verify/link/" + existingLink.getUniqueToken();
            return new ShareLinkResponse(shareUrl, existingLink.getUniqueToken(), 
                                       existingLink.getExpiresAt(), existingLink.getIsActive());
        }

        // Deactivate existing link if expired
        if (existingLink != null) {
            existingLink.setIsActive(false);
            shareLinkRepository.save(existingLink);
        }

        // Generate new share link
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        Instant expiresAt = Instant.now().plus(30, ChronoUnit.DAYS); // 30 days expiration

        ShareLink shareLink = new ShareLink();
        shareLink.setCredentialId(credential.getCredentialId());
        shareLink.setUniqueToken(token);
        shareLink.setIsActive(true);
        shareLink.setExpiresAt(expiresAt);

        shareLink = shareLinkRepository.save(shareLink);

        String shareUrl = frontendUrl + "/verify/link/" + token;
        return new ShareLinkResponse(shareUrl, token, expiresAt, true);
    }

    /**
     * Map Student entity to StudentResponse DTO
     */
    private StudentResponse mapToStudentResponse(Student student) {
        return new StudentResponse(
                student.getStudentId(),
                student.getWalletAddress(),
                student.getDisplayName(),
                student.getPrimaryEmail(),
                student.getPhoneNo(),
                student.getCreatedAt()
        );
    }

    /**
     * Map Credential entity to CredentialSummaryResponse DTO
     */
    private CredentialSummaryResponse mapToCredentialSummaryResponse(Credential credential) {
        return new CredentialSummaryResponse(
                credential.getCredentialId(),
                credential.getCredentialData().getOfficialRegId(),
                credential.getCredentialData(),
                credential.getIssueDate(),
                credential.getStatus(),
                credential.getBlockchainTxHash(),
                credential.getRevokedTxHash(),
                credential.getCreatedAt()
        );
    }
}