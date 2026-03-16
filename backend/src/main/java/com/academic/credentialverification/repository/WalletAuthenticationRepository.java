package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.WalletAuthentication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/**
 * Repository for wallet authentication operations
 */
@Repository
public interface WalletAuthenticationRepository extends JpaRepository<WalletAuthentication, String> {
    
    /**
     * Find wallet authentication by wallet address
     * @param walletAddress The wallet address
     * @return Optional containing the wallet authentication if found
     */
    Optional<WalletAuthentication> findByWalletAddress(String walletAddress);
    
    /**
     * Find wallet authentication by nonce
     * @param nonce The nonce value
     * @return Optional containing the wallet authentication if found
     */
    Optional<WalletAuthentication> findByNonce(String nonce);
    
    /**
     * Check if wallet address exists
     * @param walletAddress The wallet address
     * @return true if exists, false otherwise
     */
    boolean existsByWalletAddress(String walletAddress);
    
    /**
     * Update last login time for a wallet
     * @param walletAddress The wallet address
     * @param lastLogin The last login timestamp
     */
    @Modifying
    @Query("UPDATE WalletAuthentication wa SET wa.lastLogin = :lastLogin WHERE wa.walletAddress = :walletAddress")
    void updateLastLogin(@Param("walletAddress") String walletAddress, @Param("lastLogin") Instant lastLogin);
    
    /**
     * Update nonce for a wallet
     * @param walletAddress The wallet address
     * @param nonce The new nonce
     */
    @Modifying
    @Query("UPDATE WalletAuthentication wa SET wa.nonce = :nonce WHERE wa.walletAddress = :walletAddress")
    void updateNonce(@Param("walletAddress") String walletAddress, @Param("nonce") String nonce);
    
    /**
     * Delete old nonces (cleanup)
     * @param cutoffTime The cutoff time for old nonces
     */
    @Modifying
    @Query("DELETE FROM WalletAuthentication wa WHERE wa.updatedAt < :cutoffTime")
    void deleteOldNonces(@Param("cutoffTime") Instant cutoffTime);
}