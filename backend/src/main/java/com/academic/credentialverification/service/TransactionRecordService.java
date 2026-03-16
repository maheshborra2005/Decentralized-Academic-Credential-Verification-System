package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.TransactionRecord;
import com.academic.credentialverification.repository.TransactionRecordRepository;
import com.academic.credentialverification.config.BlockchainConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing blockchain transaction records in H2 database
 */
@Service
@Transactional
public class TransactionRecordService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionRecordService.class);

    private final TransactionRecordRepository transactionRecordRepository;
    private final BlockchainConfig blockchainConfig;

    @Autowired
    public TransactionRecordService(TransactionRecordRepository transactionRecordRepository, 
                                   BlockchainConfig blockchainConfig) {
        this.transactionRecordRepository = transactionRecordRepository;
        this.blockchainConfig = blockchainConfig;
    }

    /**
     * Save a transaction record to the database
     * @param transactionHash The blockchain transaction hash
     * @param transactionType The type of transaction
     * @return The saved transaction record
     */
    public TransactionRecord saveTransactionRecord(String transactionHash, String transactionType) {
        logger.info("Saving transaction record: hash={}, type={}", transactionHash, transactionType);

        // Check if transaction already exists
        if (transactionRecordRepository.existsByTransactionHash(transactionHash)) {
            logger.warn("Transaction record already exists for hash: {}", transactionHash);
            return transactionRecordRepository.findByTransactionHash(transactionHash).orElse(null);
        }

        TransactionRecord record = new TransactionRecord(transactionHash, transactionType);
        record.setNetworkId(blockchainConfig.getNetworkId());
        record.setStatus("PENDING");

        TransactionRecord savedRecord = transactionRecordRepository.save(record);
        logger.info("Transaction record saved with ID: {}", savedRecord.getRecordId());

        return savedRecord;
    }

    /**
     * Update transaction record with receipt details
     * @param transactionHash The transaction hash
     * @param receipt The transaction receipt from blockchain
     * @return Updated transaction record
     */
    public TransactionRecord updateTransactionRecord(String transactionHash, TransactionReceipt receipt) {
        logger.info("Updating transaction record for hash: {}", transactionHash);

        Optional<TransactionRecord> optionalRecord = transactionRecordRepository.findByTransactionHash(transactionHash);
        if (optionalRecord.isEmpty()) {
            logger.warn("Transaction record not found for hash: {}", transactionHash);
            return null;
        }

        TransactionRecord record = optionalRecord.get();
        record.setBlockNumber(receipt.getBlockNumber());
        record.setBlockHash(receipt.getBlockHash());
        record.setFromAddress(receipt.getFrom());
        record.setToAddress(receipt.getTo());
        record.setGasUsed(receipt.getGasUsed());
        record.setStatus(receipt.isStatusOK() ? "SUCCESS" : "FAILED");

        TransactionRecord updatedRecord = transactionRecordRepository.save(record);
        logger.info("Transaction record updated: {}", updatedRecord);

        return updatedRecord;
    }

    /**
     * Get transaction record by hash
     * @param transactionHash The transaction hash
     * @return Optional containing the transaction record
     */
    @Transactional(readOnly = true)
    public Optional<TransactionRecord> getTransactionRecord(String transactionHash) {
        return transactionRecordRepository.findByTransactionHash(transactionHash);
    }

    /**
     * Get all transaction records by type
     * @param transactionType The transaction type
     * @return List of transaction records
     */
    @Transactional(readOnly = true)
    public List<TransactionRecord> getTransactionsByType(String transactionType) {
        return transactionRecordRepository.findByTransactionType(transactionType);
    }

    /**
     * Get recent transaction records
     * @param limit Number of records to return
     * @return List of recent transaction records
     */
    @Transactional(readOnly = true)
    public List<TransactionRecord> getRecentTransactions(int limit) {
        return transactionRecordRepository.findRecentTransactions(limit);
    }

    /**
     * Get transaction statistics
     * @param transactionType The transaction type
     * @return Array containing [successful_count, failed_count, pending_count]
     */
    @Transactional(readOnly = true)
    public long[] getTransactionStats(String transactionType) {
        long successCount = transactionRecordRepository.countByTransactionTypeAndStatus(transactionType, "SUCCESS");
        long failedCount = transactionRecordRepository.countByTransactionTypeAndStatus(transactionType, "FAILED");
        long pendingCount = transactionRecordRepository.countByTransactionTypeAndStatus(transactionType, "PENDING");

        return new long[]{successCount, failedCount, pendingCount};
    }

    /**
     * Example method to demonstrate saving a credential issuance transaction
     * @param credentialHash The credential hash
     * @param transactionHash The blockchain transaction hash
     * @return The saved transaction record
     */
    public TransactionRecord recordCredentialIssuance(String credentialHash, String transactionHash) {
        logger.info("Recording credential issuance: credentialHash={}, transactionHash={}", 
                   credentialHash, transactionHash);

        TransactionRecord record = saveTransactionRecord(transactionHash, "CREDENTIAL_ISSUE");
        
        // You could add additional fields or related entities here
        // For example, link to the credential entity
        
        return record;
    }
}