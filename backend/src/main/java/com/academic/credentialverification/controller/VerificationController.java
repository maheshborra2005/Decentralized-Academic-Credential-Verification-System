package com.academic.credentialverification.controller;

import com.academic.credentialverification.dto.VerificationResponse;
import com.academic.credentialverification.entity.ShareLink;
import com.academic.credentialverification.entity.Verification;
import com.academic.credentialverification.service.VerificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * Controller for credential verification operations
 * Provides public endpoints for credential verification and share link management
 */
@RestController
@RequestMapping("/api/verify")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, maxAge = 3600)
public class VerificationController {
    
    private static final Logger logger = LoggerFactory.getLogger(VerificationController.class);
    
    private final VerificationService verificationService;
    
    @Autowired
    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }
    
    /**
     * Debug endpoint to show detailed verification information
     * Public endpoint - no authentication required
     */
    @GetMapping("/debug-verification")
    public ResponseEntity<?> debugVerification(
            @RequestParam String txHash,
            @RequestParam String university) {
        
        logger.info("Debug verification - Transaction: {}, University: {}", txHash, university);
        
        try {
            VerificationResponse response = verificationService.verifyCredentialByTxHash(
                txHash, university, null, "127.0.0.1");
            
            Map<String, Object> debugInfo = new java.util.HashMap<>();
            debugInfo.put("transactionHash", txHash);
            debugInfo.put("university", university);
            debugInfo.put("status", response.getStatus().toString());
            debugInfo.put("message", response.getMessage());
            debugInfo.put("currentHash", response.getCurrentHash());
            debugInfo.put("blockchainHash", response.getBlockchainHash());
            debugInfo.put("credentialFound", response.getCredentialData() != null);
            
            if (response.getCredentialData() != null) {
                debugInfo.put("studentName", response.getCredentialData().getStudentName());
                debugInfo.put("degreeProgram", response.getCredentialData().getDegreeProgram());
                debugInfo.put("issueDate", response.getIssueDate());
            }
            
            return ResponseEntity.ok(debugInfo);
            
        } catch (Exception e) {
            logger.error("Debug verification failed", e);
            Map<String, Object> errorInfo = new java.util.HashMap<>();
            errorInfo.put("error", e.getMessage());
            errorInfo.put("stackTrace", java.util.Arrays.toString(e.getStackTrace()));
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorInfo);
        }
    }

    /**
     * Simple verification endpoint using query parameters instead of path variables
     * This avoids URL encoding issues with transaction hashes
     * @param txHash The transaction hash
     * @param university The university short code
     * @return VerificationResponse with verification results
     */
    @GetMapping("/verify-by-params")
    public ResponseEntity<VerificationResponse> verifyByParams(
            @RequestParam String txHash,
            @RequestParam String university,
            HttpServletRequest request) {
        
        logger.info("Verification by params - Transaction: {}, University: {}", txHash, university);
        
        try {
            String ipAddress = getClientIpAddress(request);
            VerificationResponse response = verificationService.verifyCredentialByTxHash(
                txHash, university, null, ipAddress);
            
            // Always return 200 OK for successful verification attempts
            // The actual verification result is in the response body
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Verification by params failed - Transaction: {}, University: {}", 
                        txHash, university, e);
            VerificationResponse errorResponse = new VerificationResponse(
                null, VerificationResponse.VerificationStatus.ERROR, 
                "Verification failed: " + e.getMessage()
            );
            return ResponseEntity.ok(errorResponse); // Return 200 OK even for errors
        }
    }

    /**
     * Verify a credential using transaction hash and university short code
     * This implements the new verification approach where verifier provides:
     * - Transaction hash
     * - College ID (university short code)
     * 
     * Backend then:
     * 1. Finds blockchain data using transaction hash
     * 2. Uses college ID to find correct MySQL table
     * 3. Uses transaction hash to find specific record
     * 4. Calculates SHA hash of current MySQL record
     * 5. Compares with blockchain transaction data
     * 
     * Public endpoint - no authentication required
     * 
     * @param transactionHash The blockchain transaction hash
     * @param universityShortCode The university's short code (college ID)
     * @param request HTTP request for IP address extraction
     * @return VerificationResponse with verification results
     */
    @GetMapping("/transaction/{transactionHash}/university/{universityShortCode}")
    public ResponseEntity<VerificationResponse> verifyCredentialByTxHash(
            @PathVariable String transactionHash,
            @PathVariable String universityShortCode,
            HttpServletRequest request) {
        
        logger.info("New verification request - Transaction: {}, University: {}", transactionHash, universityShortCode);
        
        try {
            // Validate inputs first
            if (transactionHash == null || transactionHash.trim().isEmpty()) {
                logger.warn("Empty transaction hash provided");
                VerificationResponse errorResponse = new VerificationResponse(
                    null, VerificationResponse.VerificationStatus.INVALID, 
                    "Transaction hash cannot be empty"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            if (universityShortCode == null || universityShortCode.trim().isEmpty()) {
                logger.warn("Empty university short code provided");
                VerificationResponse errorResponse = new VerificationResponse(
                    null, VerificationResponse.VerificationStatus.INVALID, 
                    "University short code cannot be empty"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Validate transaction hash format
            if (!transactionHash.startsWith("0x") || transactionHash.length() < 10) {
                logger.warn("Invalid transaction hash format: {}", transactionHash);
                VerificationResponse errorResponse = new VerificationResponse(
                    null, VerificationResponse.VerificationStatus.INVALID, 
                    "Invalid transaction hash format. Expected 0x followed by hex characters"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            String ipAddress = getClientIpAddress(request);
            VerificationResponse response = verificationService.verifyCredentialByTxHash(
                transactionHash, universityShortCode, null, ipAddress);
            
            // Return appropriate HTTP status based on verification result
            // Note: INVALID status should return 200 OK, not 400 Bad Request
            // because the verification process completed successfully, even if the credential is invalid
            HttpStatus status = switch (response.getStatus()) {
                case VERIFIED -> HttpStatus.OK;
                case INVALID -> HttpStatus.OK;  // Changed from BAD_REQUEST to OK
                case NOT_FOUND -> HttpStatus.NOT_FOUND;
                case REVOKED -> HttpStatus.GONE;
                case ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            };
            
            return ResponseEntity.status(status).body(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid verification request - Transaction: {}, University: {}, Error: {}", 
                       transactionHash, universityShortCode, e.getMessage());
            VerificationResponse errorResponse = new VerificationResponse(
                null, VerificationResponse.VerificationStatus.INVALID, 
                "Invalid request: " + e.getMessage()
            );
            return ResponseEntity.badRequest().body(errorResponse);
            
        } catch (Exception e) {
            logger.error("Credential verification failed - Transaction: {}, University: {}", 
                        transactionHash, universityShortCode, e);
            VerificationResponse errorResponse = new VerificationResponse(
                null, VerificationResponse.VerificationStatus.ERROR, 
                "Verification service temporarily unavailable: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Verify a credential by its blockchain hash or transaction hash
     * Public endpoint - no authentication required
     * 
     * @param hash The credential's blockchain hash (64 chars) or transaction hash (with 0x prefix)
     * @param request HTTP request for IP address extraction
     * @return VerificationResponse with verification results
     */
    @GetMapping("/credential/{hash}")
    public ResponseEntity<VerificationResponse> verifyCredential(
            @PathVariable String hash,
            HttpServletRequest request) {
        
        logger.info("Public credential verification request for hash: {}", hash);
        
        try {
            String ipAddress = getClientIpAddress(request);
            
            // Check if this is a transaction hash (starts with 0x) or credential hash (64 hex chars)
            if (hash.startsWith("0x") && hash.length() > 10) {
                // This is a transaction hash - we need university code for this type of verification
                logger.warn("Transaction hash provided without university code: {}", hash);
                VerificationResponse errorResponse = new VerificationResponse(
                    hash, VerificationResponse.VerificationStatus.INVALID, 
                    "Transaction hash verification requires university code. Use /api/verify/verify-by-params?txHash=" + hash + "&university=<UNIVERSITY_CODE> or /api/verify/transaction/" + hash + "/university/<UNIVERSITY_CODE>"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            } else if (hash.length() == 64 && hash.matches("^[a-fA-F0-9]+$")) {
                // This is a credential hash - but this method is deprecated in the new architecture
                logger.warn("Direct credential hash verification is deprecated: {}", hash);
                VerificationResponse errorResponse = new VerificationResponse(
                    hash, VerificationResponse.VerificationStatus.INVALID, 
                    "Direct credential hash verification is no longer supported. Please use transaction hash with university code: /api/verify/verify-by-params?txHash=<TRANSACTION_HASH>&university=<UNIVERSITY_CODE>"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            } else {
                // Invalid hash format
                logger.warn("Invalid hash format: {}", hash);
                VerificationResponse errorResponse = new VerificationResponse(
                    hash, VerificationResponse.VerificationStatus.INVALID, 
                    "Invalid hash format. Please use transaction hash with university code: /api/verify/verify-by-params?txHash=<TRANSACTION_HASH>&university=<UNIVERSITY_CODE>"
                );
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
        } catch (Exception e) {
            logger.error("Credential verification failed for hash: {}", hash, e);
            VerificationResponse errorResponse = new VerificationResponse(
                hash, VerificationResponse.VerificationStatus.ERROR, 
                "Verification service temporarily unavailable"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Verify a credential using a shareable link token
     * Public endpoint - no authentication required
     * 
     * @param token The unique share link token
     * @param request HTTP request for IP address extraction
     * @return VerificationResponse with verification results
     */
    @GetMapping("/link/{token}")
    public ResponseEntity<VerificationResponse> verifyByShareLink(
            @PathVariable String token,
            HttpServletRequest request) {
        
        logger.info("Share link verification request for token: {}", token);
        
        try {
            String ipAddress = getClientIpAddress(request);
            VerificationResponse response = verificationService.verifyByShareLink(token, null, ipAddress);
            
            // Return appropriate HTTP status based on verification result
            HttpStatus status = switch (response.getStatus()) {
                case VERIFIED -> HttpStatus.OK;
                case NOT_FOUND -> HttpStatus.NOT_FOUND;
                case REVOKED -> HttpStatus.GONE;
                case INVALID -> HttpStatus.BAD_REQUEST;
                case ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            };
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            logger.error("Share link verification failed for token: {}", token, e);
            VerificationResponse errorResponse = new VerificationResponse(
                null, VerificationResponse.VerificationStatus.ERROR, 
                "Share link verification service temporarily unavailable"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * Generate a shareable verification link for a credential
     * Requires authentication - students can create links for their credentials
     * 
     * @param hash The credential's blockchain hash
     * @param requestBody Request body containing optional expiration hours
     * @return ShareLink information including the generated token
     */
    @PostMapping("/share-link/{hash}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<?> generateShareLink(
            @PathVariable String hash,
            @RequestBody(required = false) Map<String, Object> requestBody) {
        
        logger.info("Share link generation request for credential: {}", hash);
        
        try {
            Integer expirationHours = null;
            if (requestBody != null && requestBody.containsKey("expirationHours")) {
                Object expiration = requestBody.get("expirationHours");
                if (expiration instanceof Number) {
                    expirationHours = ((Number) expiration).intValue();
                }
            }
            
            ShareLink shareLink = verificationService.generateShareLink(hash, expirationHours);
            
            // Return share link information
            Map<String, Object> response = Map.of(
                "token", shareLink.getUniqueToken(),
                "credentialHash", shareLink.getBlockchainHash(),
                "shareUrl", "/api/verify/link/" + shareLink.getUniqueToken(),
                "expiresAt", shareLink.getExpiresAt(),
                "createdAt", shareLink.getCreatedAt()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid request for share link generation: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
            
        } catch (Exception e) {
            logger.error("Share link generation failed for credential: {}", hash, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Share link generation failed"));
        }
    }
    
    /**
     * Deactivate a share link
     * Requires authentication
     * 
     * @param token The share link token to deactivate
     * @return Success or error message
     */
    @DeleteMapping("/share-link/{token}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<?> deactivateShareLink(@PathVariable String token) {
        
        logger.info("Share link deactivation request for token: {}", token);
        
        try {
            boolean deactivated = verificationService.deactivateShareLink(token);
            
            if (deactivated) {
                return ResponseEntity.ok(Map.of("message", "Share link deactivated successfully"));
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            logger.error("Share link deactivation failed for token: {}", token, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Share link deactivation failed"));
        }
    }
    
    /**
     * Get verification history for a credential
     * Requires admin or issuer role
     * 
     * @param hash The credential's blockchain hash
     * @return List of verification attempts
     */
    @GetMapping("/history/{hash}")
    @PreAuthorize("hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<List<Verification>> getVerificationHistory(@PathVariable String hash) {
        
        logger.info("Verification history request for credential: {}", hash);
        
        try {
            List<Verification> history = verificationService.getVerificationHistory(hash);
            return ResponseEntity.ok(history);
            
        } catch (Exception e) {
            logger.error("Failed to retrieve verification history for credential: {}", hash, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get verification statistics for a credential
     * Requires admin or issuer role
     * 
     * @param hash The credential's blockchain hash
     * @return Verification statistics
     */
    @GetMapping("/statistics/{hash}")
    @PreAuthorize("hasRole('ISSUER') or hasRole('COLLEGE_ISSUER') or hasRole('ADMIN') or hasRole('MASTER_ADMIN') or hasRole('COLLEGE_ADMIN')")
    public ResponseEntity<?> getVerificationStatistics(@PathVariable String hash) {
        
        logger.info("Verification statistics request for credential: {}", hash);
        
        try {
            long[] stats = verificationService.getVerificationStatistics(hash);
            
            Map<String, Object> response = Map.of(
                "credentialHash", hash,
                "totalAttempts", stats[0],
                "successfulAttempts", stats[1],
                "failedAttempts", stats[0] - stats[1]
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Failed to retrieve verification statistics for credential: {}", hash, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to retrieve statistics"));
        }
    }
    
    /**
     * Health check endpoint for verification service
     * Public endpoint
     * 
     * @return Service health status
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        try {
            // Perform a basic service health check
            // In a real implementation, you might check blockchain connectivity, database status, etc.
            
            Map<String, Object> health = Map.of(
                "status", "UP",
                "service", "verification-service",
                "timestamp", System.currentTimeMillis()
            );
            
            return ResponseEntity.ok(health);
            
        } catch (Exception e) {
            logger.error("Health check failed", e);
            Map<String, Object> health = Map.of(
                "status", "DOWN",
                "service", "verification-service",
                "error", e.getMessage(),
                "timestamp", System.currentTimeMillis()
            );
            
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(health);
        }
    }
    
    /**
     * Generate QR code data for a credential or share link
     * Public endpoint
     * 
     * @param hash The credential hash
     * @param token Optional share link token
     * @return QR code data
     */
    @GetMapping("/qr-code")
    public ResponseEntity<?> generateQRCodeData(
            @RequestParam(required = false) String hash,
            @RequestParam(required = false) String token,
            HttpServletRequest request) {
        
        try {
            String baseUrl = getBaseUrl(request);
            String qrData;
            
            if (token != null && !token.trim().isEmpty()) {
                // Generate QR code for share link
                qrData = baseUrl + "/api/verify/link/" + token;
            } else if (hash != null && !hash.trim().isEmpty()) {
                // Generate QR code for direct credential verification
                qrData = baseUrl + "/api/verify/credential/" + hash;
            } else {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Either hash or token parameter is required"));
            }
            
            Map<String, Object> response = Map.of(
                "qrData", qrData,
                "format", "URL",
                "type", token != null ? "share-link" : "direct-verification"
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("QR code generation failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "QR code generation failed"));
        }
    }
    
    // Helper methods
    
    /**
     * Extract client IP address from HTTP request
     */
    private String getClientIpAddress(HttpServletRequest request) {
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
     * Get base URL from HTTP request
     */
    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        
        StringBuilder baseUrl = new StringBuilder();
        baseUrl.append(scheme).append("://").append(serverName);
        
        if ((scheme.equals("http") && serverPort != 80) || 
            (scheme.equals("https") && serverPort != 443)) {
            baseUrl.append(":").append(serverPort);
        }
        
        return baseUrl.toString();
    }
}