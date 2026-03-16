package com.academic.credentialverification.controller;

import com.academic.credentialverification.dto.AdminLoginRequest;
import com.academic.credentialverification.entity.MasterAdmin;
import com.academic.credentialverification.repository.MasterAdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin-test")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, maxAge = 3600)
public class AdminTestController {
    
    @Autowired
    private MasterAdminRepository masterAdminRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping("/master-admin")
    public ResponseEntity<?> getMasterAdmin() {
        List<MasterAdmin> admins = masterAdminRepository.findAll();
        
        Map<String, Object> response = new HashMap<>();
        response.put("count", admins.size());
        
        if (!admins.isEmpty()) {
            MasterAdmin admin = admins.get(0);
            response.put("admin", Map.of(
                "id", admin.getId(),
                "username", admin.getUsername(),
                "walletAddress", admin.getWalletAddress(),
                "email", admin.getEmail(),
                "isActive", admin.getIsActive()
            ));
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/create-master-admin")
    public ResponseEntity<?> createMasterAdmin() {
        try {
            // Check if master admin already exists
            List<MasterAdmin> existing = masterAdminRepository.findAll();
            if (!existing.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "Master admin already exists", "count", existing.size()));
            }
            
            // Create master admin manually
            MasterAdmin masterAdmin = new MasterAdmin();
            masterAdmin.setUsername("master_admin");
            masterAdmin.setPasswordHash("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6hsxq5S/kS"); // admin123
            masterAdmin.setFullName("Master Administrator");
            masterAdmin.setEmail("master@academic-verification.com");
            masterAdmin.setWalletAddress("0x90F79bf6EB2c4f870365E785982E1f101E93b906");
            masterAdmin.setPrivateKey("0x7c852118294e51e653712a81e05800f419141751be58f605c371e15141b007a6");
            masterAdmin.setIsActive(true);
            
            MasterAdmin saved = masterAdminRepository.save(masterAdmin);
            
            return ResponseEntity.ok(Map.of(
                "message", "Master admin created successfully",
                "admin", Map.of(
                    "id", saved.getId(),
                    "username", saved.getUsername(),
                    "walletAddress", saved.getWalletAddress()
                )
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/update-master-admin")
    public ResponseEntity<?> updateMasterAdmin() {
        try {
            List<MasterAdmin> admins = masterAdminRepository.findAll();
            if (admins.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No master admin found"));
            }
            
            MasterAdmin admin = admins.get(0);
            
            // Update with new credentials
            admin.setWalletAddress("0x000352af44dea06F01a5c5419429bEe972a68779");
            admin.setPrivateKey("0xfb403f8dd4421bf48f6b39a66b628f39f0e2aa02743f2a360206c88666c7f1e4");
            admin.setPasswordHash(passwordEncoder.encode("pass123"));
            
            masterAdminRepository.save(admin);
            
            return ResponseEntity.ok(Map.of(
                "message", "Master admin updated successfully",
                "walletAddress", admin.getWalletAddress(),
                "password", "pass123"
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/generate-hash")
    public ResponseEntity<?> generateHash(@RequestParam String password) {
        try {
            String hash = passwordEncoder.encode(password);
            return ResponseEntity.ok(Map.of(
                "password", password,
                "hash", hash,
                "length", hash.length()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/test-bcrypt")
    public ResponseEntity<?> testBcrypt(@RequestParam String password) {
        try {
            // Generate hash using the same encoder as the authentication service
            String hash = passwordEncoder.encode(password);
            
            // Test if the hash matches the password
            boolean matches = passwordEncoder.matches(password, hash);
            
            // Test with the current master admin hash
            Optional<MasterAdmin> adminOpt = masterAdminRepository.findByWalletAddress("0x3EDc1b5175d10dFE978a98F9becC4701a2Ef76a7");
            boolean matchesExisting = false;
            String existingHash = "";
            
            if (adminOpt.isPresent()) {
                existingHash = adminOpt.get().getPasswordHash();
                matchesExisting = passwordEncoder.matches(password, existingHash);
            }
            
            return ResponseEntity.ok(Map.of(
                "password", password,
                "newHash", hash,
                "newHashLength", hash.length(),
                "newHashMatches", matches,
                "existingHash", existingHash,
                "existingHashLength", existingHash.length(),
                "matchesExisting", matchesExisting,
                "adminFound", adminOpt.isPresent()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}