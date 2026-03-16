package com.academic.credentialverification.controller;

import com.academic.credentialverification.dto.*;
import com.academic.credentialverification.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for authentication endpoints - now supports wallet-based auth
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ========== WALLET-BASED AUTHENTICATION (NEW PRIMARY METHODS) ==========

    @PostMapping("/wallet/nonce")
    public ResponseEntity<WalletNonceResponse> generateWalletNonce(@RequestParam String walletAddress) {
        try {
            String message = authService.getWalletAuthMessage(walletAddress);
            String nonce = authService.generateWalletNonce(walletAddress);
            
            WalletNonceResponse response = new WalletNonceResponse(walletAddress, nonce, message);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new WalletNonceResponse("Failed to generate nonce: " + e.getMessage()));
        }
    }

    @PostMapping("/wallet/register")
    public ResponseEntity<AuthResponse> registerStudentWithWallet(@Valid @RequestBody WalletRegisterRequest request) {
        try {
            AuthResponse response = authService.registerStudentWithWallet(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Wallet registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/wallet/authenticate")
    public ResponseEntity<AuthResponse> authenticateWithWallet(@Valid @RequestBody WalletAuthRequest request) {
        try {
            AuthResponse response = authService.authenticateStudentWithWallet(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Wallet authentication failed: " + e.getMessage()));
        }
    }

    // ========== SIMPLIFIED STUDENT AUTHENTICATION (NEW) ==========

    @PostMapping("/student/register-simple")
    public ResponseEntity<AuthResponse> registerStudentSimple(@Valid @RequestBody StudentRegisterRequest request) {
        try {
            AuthResponse response = authService.registerStudentSimple(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/student/login-simple")
    public ResponseEntity<AuthResponse> loginStudentSimple(@Valid @RequestBody StudentLoginRequest request) {
        try {
            AuthResponse response = authService.authenticateStudentSimple(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Login failed: " + e.getMessage()));
        }
    }

    // ========== LEGACY AUTHENTICATION (DEPRECATED) ==========

    @PostMapping("/student/register")
    @Deprecated
    public ResponseEntity<AuthResponse> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        try {
            AuthResponse response = authService.registerStudent(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/student/login")
    @Deprecated
    public ResponseEntity<AuthResponse> loginStudent(@Valid @RequestBody StudentLoginRequest request) {
        try {
            AuthResponse response = authService.authenticateStudent(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Login failed: " + e.getMessage()));
        }
    }

    // ========== OPERATIONAL USER AUTHENTICATION ==========

    @PostMapping("/operational/register")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<AuthResponse> registerOperationalUser(@Valid @RequestBody OperationalUserRegisterRequest request) {
        try {
            AuthResponse response = authService.registerOperationalUser(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/operational/login")
    public ResponseEntity<AuthResponse> loginOperationalUser(@Valid @RequestBody OperationalUserLoginRequest request) {
        try {
            AuthResponse response = authService.authenticateOperationalUser(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else if (response.isRequiresMfa()) {
                return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("Login failed: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // Since we're using stateless JWT tokens, logout is handled client-side
        // by removing the token from storage
        return ResponseEntity.ok().build();
    }

    @PostMapping("/mfa/generate")
    public ResponseEntity<AuthResponse> generateMfaOtp(@Valid @RequestBody MfaGenerateRequest request) {
        try {
            String otp = authService.generateOtp(request.getEmail());
            
            // In production, the OTP would be sent via email/SMS
            // For testing purposes, we return it in the response
            return ResponseEntity.ok(new AuthResponse("OTP generated successfully. OTP: " + otp));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new AuthResponse("Failed to generate OTP: " + e.getMessage()));
        }
    }

    @PostMapping("/mfa/verify")
    public ResponseEntity<AuthResponse> verifyMfa(@Valid @RequestBody MfaVerificationRequest request) {
        try {
            AuthResponse response = authService.verifyMfa(request);
            
            if (response.getToken() != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse("MFA verification failed: " + e.getMessage()));
        }
    }
}