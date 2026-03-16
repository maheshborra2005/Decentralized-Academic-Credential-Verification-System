package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.ShareLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing shareable verification links
 * Updated to support both credential_id and blockchain_hash approaches
 */
@Repository
public interface ShareLinkRepository extends JpaRepository<ShareLink, Long> {
    
    /**
     * Find a share link by its unique token
     * @param uniqueToken The unique token
     * @return Optional containing the share link if found
     */
    Optional<ShareLink> findByUniqueToken(String uniqueToken);
    
    /**
     * Find a share link by credential ID (new approach)
     * @param credentialId The credential ID
     * @return Optional containing the share link if found
     */
    Optional<ShareLink> findByCredentialId(Long credentialId);
    
    /**
     * Find all active share links for a credential ID (new approach)
     * @param credentialId The credential ID
     * @return List of active share links
     */
    List<ShareLink> findByCredentialIdAndIsActiveTrue(Long credentialId);
    
    /**
     * Find a share link by blockchain hash (legacy - deprecated)
     * @param blockchainHash The credential hash
     * @return Optional containing the share link if found
     */
    @Deprecated
    Optional<ShareLink> findByBlockchainHash(String blockchainHash);
    
    /**
     * Find all active share links for a credential hash (legacy - deprecated)
     * @param blockchainHash The credential hash
     * @return List of active share links
     */
    @Deprecated
    List<ShareLink> findByBlockchainHashAndIsActiveTrue(String blockchainHash);
    
    /**
     * Find all share links that have expired
     * @param currentTime The current timestamp
     * @return List of expired share links
     */
    @Query("SELECT s FROM ShareLink s WHERE s.isActive = true AND s.expiresAt IS NOT NULL AND s.expiresAt < :currentTime")
    List<ShareLink> findExpiredLinks(@Param("currentTime") Instant currentTime);
    
    /**
     * Check if a unique token already exists
     * @param uniqueToken The token to check
     * @return true if token exists, false otherwise
     */
    boolean existsByUniqueToken(String uniqueToken);
    
    /**
     * Deactivate all share links for a specific credential ID (new approach)
     * @param credentialId The credential ID
     * @return Number of links deactivated
     */
    @Modifying
    @Transactional
    @Query("UPDATE ShareLink s SET s.isActive = false WHERE s.credentialId = :credentialId")
    int deactivateLinksForCredentialId(@Param("credentialId") Long credentialId);
    
    /**
     * Deactivate all share links for a specific credential hash (legacy - deprecated)
     * @param blockchainHash The credential hash
     * @return Number of links deactivated
     */
    @Deprecated
    @Modifying
    @Transactional
    @Query("UPDATE ShareLink s SET s.isActive = false WHERE s.blockchainHash = :blockchainHash")
    int deactivateLinksForCredential(@Param("blockchainHash") String blockchainHash);
    
    /**
     * Deactivate expired share links
     * @param currentTime The current timestamp
     * @return Number of links deactivated
     */
    @Modifying
    @Transactional
    @Query("UPDATE ShareLink s SET s.isActive = false WHERE s.isActive = true AND s.expiresAt IS NOT NULL AND s.expiresAt < :currentTime")
    int deactivateExpiredLinks(@Param("currentTime") Instant currentTime);
    
    /**
     * Find share links created within a date range
     * @param startDate Start of the date range
     * @param endDate End of the date range
     * @return List of share links created within the range
     */
    List<ShareLink> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant startDate, Instant endDate);
    
    /**
     * Count active share links for a credential ID (new approach)
     * @param credentialId The credential ID
     * @return Number of active share links
     */
    long countByCredentialIdAndIsActiveTrue(Long credentialId);
    
    /**
     * Count active share links for a credential hash (legacy - deprecated)
     * @param blockchainHash The credential hash
     * @return Number of active share links
     */
    @Deprecated
    long countByBlockchainHashAndIsActiveTrue(String blockchainHash);
}