package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for TransactionRecord entity
 * Provides database operations for blockchain transaction records
 */
@Repository
public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {

    /**
     * Find transaction record by transaction hash
     * @param transactionHash The blockchain transaction hash
     * @return Optional containing the transaction record if found
     */
    Optional<TransactionRecord> findByTransactionHash(String transactionHash);

    /**
     * Find all transaction records by transaction type
     * @param transactionType The type of transaction (e.g., "CREDENTIAL_ISSUE")
     * @return List of transaction records
     */
    List<TransactionRecord> findByTransactionType(String transactionType);

    /**
     * Find all transaction records by status
     * @param status The transaction status (e.g., "SUCCESS", "FAILED", "PENDING")
     * @return List of transaction records
     */
    List<TransactionRecord> findByStatus(String status);

    /**
     * Find all transaction records by network ID
     * @param networkId The blockchain network ID
     * @return List of transaction records
     */
    List<TransactionRecord> findByNetworkId(Long networkId);

    /**
     * Find transaction records created within a date range
     * @param startDate Start date
     * @param endDate End date
     * @return List of transaction records
     */
    @Query("SELECT tr FROM TransactionRecord tr WHERE tr.createdAt BETWEEN :startDate AND :endDate ORDER BY tr.createdAt DESC")
    List<TransactionRecord> findByCreatedAtBetween(@Param("startDate") OffsetDateTime startDate, 
                                                   @Param("endDate") OffsetDateTime endDate);

    /**
     * Find recent transaction records (last N records)
     * @param limit Number of records to return
     * @return List of recent transaction records
     */
    @Query("SELECT tr FROM TransactionRecord tr ORDER BY tr.createdAt DESC LIMIT :limit")
    List<TransactionRecord> findRecentTransactions(@Param("limit") int limit);

    /**
     * Count transactions by type and status
     * @param transactionType The transaction type
     * @param status The transaction status
     * @return Count of matching transactions
     */
    @Query("SELECT COUNT(tr) FROM TransactionRecord tr WHERE tr.transactionType = :transactionType AND tr.status = :status")
    Long countByTransactionTypeAndStatus(@Param("transactionType") String transactionType, 
                                        @Param("status") String status);

    /**
     * Check if a transaction hash already exists
     * @param transactionHash The transaction hash to check
     * @return true if exists, false otherwise
     */
    boolean existsByTransactionHash(String transactionHash);
}