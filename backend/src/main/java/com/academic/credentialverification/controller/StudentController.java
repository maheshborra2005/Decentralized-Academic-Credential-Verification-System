package com.academic.credentialverification.controller;

import com.academic.credentialverification.dto.StudentWalletRequest;
import com.academic.credentialverification.dto.StudentResponse;
import com.academic.credentialverification.dto.CredentialSummaryResponse;
import com.academic.credentialverification.dto.ShareLinkResponse;
import com.academic.credentialverification.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Controller for student-specific operations including wallet integration and credential management
 */
@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class StudentController {

    @Autowired
    private StudentService studentService;

    /**
     * Connect or update wallet address for the authenticated student
     */
    @PostMapping("/wallet/connect")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentResponse> connectWallet(
            @Valid @RequestBody StudentWalletRequest request,
            Authentication authentication) {
        
        String studentEmail = authentication.getName();
        StudentResponse response = studentService.connectWallet(studentEmail, request.getWalletAddress());
        return ResponseEntity.ok(response);
    }

    /**
     * Get current student profile information
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentResponse> getProfile(Authentication authentication) {
        String identifier = authentication.getName(); // Could be email or wallet address
        StudentResponse response = studentService.getStudentProfileByIdentifier(identifier);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all credentials for the authenticated student
     */
    @GetMapping("/credentials")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<CredentialSummaryResponse>> getCredentials(Authentication authentication) {
        String identifier = authentication.getName(); // Could be email or wallet address
        List<CredentialSummaryResponse> credentials = studentService.getStudentCredentialsByIdentifier(identifier);
        return ResponseEntity.ok(credentials);
    }

    /**
     * Get detailed credential information by credential ID
     */
    @GetMapping("/credentials/{credentialId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CredentialSummaryResponse> getCredentialDetail(
            @PathVariable Long credentialId,
            Authentication authentication) {
        
        String identifier = authentication.getName(); // Could be email or wallet address
        CredentialSummaryResponse credential = studentService.getCredentialDetailByIdentifier(identifier, credentialId);
        return ResponseEntity.ok(credential);
    }

    /**
     * Generate a shareable link for a specific credential
     */
    @PostMapping("/credentials/{credentialId}/share")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ShareLinkResponse> generateShareLink(
            @PathVariable Long credentialId,
            Authentication authentication) {
        
        String identifier = authentication.getName(); // Could be email or wallet address
        ShareLinkResponse response = studentService.generateShareLinkByIdentifier(identifier, credentialId);
        return ResponseEntity.ok(response);
    }
}