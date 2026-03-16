package com.academic.credentialverification.controller;

import com.academic.credentialverification.service.BlockchainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for blockchain operations and health checks
 */
@RestController
@RequestMapping("/blockchain")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class BlockchainController {

    private final BlockchainService blockchainService;

    @Autowired
    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    /**
     * Health check endpoint for blockchain connectivity
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getBlockchainHealth() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            boolean isConnected = blockchainService.isConnected();
            BigInteger blockNumber = blockchainService.getCurrentBlockNumber();
            
            health.put("connected", isConnected);
            health.put("currentBlock", blockNumber.toString());
            health.put("status", isConnected ? "UP" : "DOWN");
            
            return ResponseEntity.ok(health);
        } catch (Exception e) {
            health.put("connected", false);
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            
            return ResponseEntity.status(503).body(health);
        }
    }

    /**
     * Check if a credential is valid on the blockchain
     */
    @GetMapping("/credential/{hash}/valid")
    public ResponseEntity<Map<String, Object>> checkCredentialValidity(@PathVariable String hash) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean isValid = blockchainService.isCredentialValid(hash);
            response.put("hash", hash);
            response.put("valid", isValid);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("hash", hash);
            response.put("valid", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get credential record from blockchain (admin only)
     */
    @GetMapping("/credential/{hash}/record")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getCredentialRecord(@PathVariable String hash) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            var record = blockchainService.getCredentialRecord(hash);
            
            if (record.isPresent()) {
                var credentialRecord = record.get();
                response.put("hash", hash);
                response.put("issuer", credentialRecord.getIssuer());
                response.put("owner", credentialRecord.getOwner());
                response.put("isRevoked", credentialRecord.isRevoked());
                response.put("issueDate", credentialRecord.getIssueDate().toString());
                
                return ResponseEntity.ok(response);
            } else {
                response.put("hash", hash);
                response.put("found", false);
                
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("hash", hash);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Check if an address is an authorized issuer (admin only)
     */
    @GetMapping("/issuer/{address}/authorized")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> checkIssuerAuthorization(@PathVariable String address) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean isAuthorized = blockchainService.isAuthorizedIssuer(address);
            response.put("address", address);
            response.put("authorized", isAuthorized);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("address", address);
            response.put("authorized", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
}