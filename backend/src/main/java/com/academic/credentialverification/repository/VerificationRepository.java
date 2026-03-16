package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.Verification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository for managing verification audit records
 */
@Repository
public interface VerificationRepository extends JpaRepository<Verification, Long> {
    
    /**
     * Find all verifications for a specific credential hash
     * @param blockchainHash The credential hash
     * @return List of verification attempts for the credential
     */
    List<Verification> findByBlockchainHashOrderByVerificationDateDesc(String blockchainHash);
    
    /**
     * Find verifications by a specific verifier user
     * @param verifierUserId The verifier user ID
     * @return List of verifications performed by the user
     */
    List<Verification> findByVerifierUser_UserIdOrderByVerificationDateDesc(Long verifierUserId);
    
    /**
     * Find verifications within a date range
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of verifications within the date range
     */
    List<Verification> findByVerificationDateBetweenOrderByVerificationDateDesc(Instant startDate, Instant endDate);
    
    /**
     * Count total verifications for a credential hash
     * @param blockchainHash The credential hash
     * @return Number of verification attempts
     */
    long countByBlockchainHash(String blockchainHash);
    
    /**
     * Count successful verifications for a credential hash
     * @param blockchainHash The credential hash
     * @return Number of successful verification attempts
     */
    long countByBlockchainHashAndIsValidOnChain(String blockchainHash, Boolean isValidOnChain);
    
    /**
     * Find recent verifications (last 24 hours)
     * @param since The timestamp to search from
     * @return List of recent verifications
     */
    @Query("SELECT v FROM Verification v WHERE v.verificationDate >= :since ORDER BY v.verificationDate DESC")
    List<Verification> findRecentVerifications(@Param("since") Instant since);
    
    /**
     * Get verification statistics for a date range
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return Array containing [total_verifications, successful_verifications, failed_verifications]
     */
    @Query("SELECT COUNT(v), " +
           "SUM(CASE WHEN v.isValidOnChain = true THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN v.isValidOnChain = false THEN 1 ELSE 0 END) " +
           "FROM Verification v WHERE v.verificationDate BETWEEN :startDate AND :endDate")
    Object[] getVerificationStatistics(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);
}