package com.academic.credentialverification.controller;

import com.academic.credentialverification.service.BlockchainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
public class HealthController {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private BlockchainService blockchainService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", Instant.now());
        response.put("service", "Academic Credential Verification System");
        response.put("version", "0.0.1-SNAPSHOT");
        
        // Check database connectivity
        response.put("database", checkDatabaseHealth());
        
        // Check blockchain connectivity
        response.put("blockchain", checkBlockchainHealth());
        
        // Check smart contract
        response.put("smartContract", checkSmartContractHealth());
        
        return ResponseEntity.ok(response);
    }

    private String checkDatabaseHealth() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(5) ? "UP" : "DOWN";
        } catch (Exception e) {
            return "DOWN";
        }
    }

    private String checkBlockchainHealth() {
        try {
            return blockchainService.isConnected() ? "UP" : "DOWN";
        } catch (Exception e) {
            return "DOWN";
        }
    }

    private String checkSmartContractHealth() {
        try {
            return blockchainService.isContractDeployed() ? "UP" : "DOWN";
        } catch (Exception e) {
            return "DOWN";
        }
    }
}