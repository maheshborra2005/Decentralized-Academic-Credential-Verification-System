package com.academic.credentialverification.controller;

import com.academic.credentialverification.service.BlockchainService;
import com.academic.credentialverification.service.TransactionRecordService;
import com.academic.credentialverification.entity.TransactionRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for testing Ganache blockchain connection and transaction recording
 */
@RestController
@RequestMapping("/api/ganache")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class GanacheTestController {

    private static final Logger logger = LoggerFactory.getLogger(GanacheTestController.class);

    private final BlockchainService blockchainService;
    private final TransactionRecordService transactionRecordService;

    @Autowired
    public GanacheTestController(BlockchainService blockchainService, 
                                TransactionRecordService transactionRecordService) {
        this.blockchainService = blockchainService;
        this.transactionRecordService = transactionRecordService;
    }

    /**
     * Test connection to Ganache blockchain
     * GET /api/ganache/test-connection
     */
    @GetMapping("/test-connection")
    public ResponseEntity<Map<String, Object>> testConnection() {
        logger.info("Testing Ganache connection...");

        Map<String, Object> response = new HashMap<>();
        
        try {
            // Check connection and get client version
            String clientVersion = blockchainService.checkConnection();
            
            if (clientVersion != null) {
                response.put("status", "success");
                response.put("connected", true);
                response.put("clientVersion", clientVersion);
                response.put("message", "Successfully connected to Ganache");
                
                // Get additional blockchain info
                response.put("currentBlockNumber", blockchainService.getCurrentBlockNumber());
                response.put("isContractDeployed", blockchainService.isContractDeployed());
                
                logger.info("Ganache connection test successful");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("connected", false);
                response.put("message", "Failed to connect to Ganache");
                
                logger.error("Ganache connection test failed");
                return ResponseEntity.status(503).body(response);
            }
        } catch (Exception e) {
            logger.error("Error testing Ganache connection", e);
            response.put("status", "error");
            response.put("connected", false);
            response.put("message", "Error testing connection: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Create a sample transaction record
     * POST /api/ganache/sample-transaction
     */
    @PostMapping("/sample-transaction")
    public ResponseEntity<Map<String, Object>> createSampleTransaction(@RequestBody Map<String, String> request) {
        logger.info("Creating sample transaction record...");

        Map<String, Object> response = new HashMap<>();
        
        try {
            String transactionHash = request.getOrDefault("transactionHash", "0x" + System.currentTimeMillis());
            String transactionType = request.getOrDefault("transactionType", "SAMPLE_TRANSACTION");
            
            // Save transaction record to H2 database
            TransactionRecord record = transactionRecordService.saveTransactionRecord(transactionHash, transactionType);
            
            response.put("status", "success");
            response.put("message", "Sample transaction record created");
            response.put("transactionRecord", Map.of(
                "recordId", record.getRecordId(),
                "transactionHash", record.getTransactionHash(),
                "transactionType", record.getTransactionType(),
                "status", record.getStatus(),
                "createdAt", record.getCreatedAt(),
                "networkId", record.getNetworkId()
            ));
            
            logger.info("Sample transaction record created with ID: {}", record.getRecordId());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error creating sample transaction record", e);
            response.put("status", "error");
            response.put("message", "Error creating transaction record: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Get recent transaction records
     * GET /api/ganache/transactions?limit=10
     */
    @GetMapping("/transactions")
    public ResponseEntity<Map<String, Object>> getTransactions(@RequestParam(defaultValue = "10") int limit) {
        logger.info("Fetching recent transaction records (limit: {})", limit);

        Map<String, Object> response = new HashMap<>();
        
        try {
            List<TransactionRecord> transactions = transactionRecordService.getRecentTransactions(limit);
            
            response.put("status", "success");
            response.put("count", transactions.size());
            response.put("transactions", transactions);
            
            logger.info("Retrieved {} transaction records", transactions.size());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error fetching transaction records", e);
            response.put("status", "error");
            response.put("message", "Error fetching transactions: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Get transaction statistics
     * GET /api/ganache/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getTransactionStats() {
        logger.info("Fetching transaction statistics...");

        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get stats for different transaction types
            long[] credentialStats = transactionRecordService.getTransactionStats("CREDENTIAL_ISSUE");
            long[] sampleStats = transactionRecordService.getTransactionStats("SAMPLE_TRANSACTION");
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("credentialIssue", Map.of(
                "successful", credentialStats[0],
                "failed", credentialStats[1],
                "pending", credentialStats[2]
            ));
            stats.put("sampleTransactions", Map.of(
                "successful", sampleStats[0],
                "failed", sampleStats[1],
                "pending", sampleStats[2]
            ));
            
            response.put("status", "success");
            response.put("statistics", stats);
            
            logger.info("Transaction statistics retrieved successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error fetching transaction statistics", e);
            response.put("status", "error");
            response.put("message", "Error fetching statistics: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}