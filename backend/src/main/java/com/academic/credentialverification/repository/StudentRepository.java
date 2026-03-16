package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Student entity - now wallet-centric
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    /**
     * Find student by primary email
     * @param primaryEmail The primary email
     * @return Optional containing the student if found
     */
    Optional<Student> findByPrimaryEmail(String primaryEmail);
    
    /**
     * Find student by wallet address (primary identifier)
     * @param walletAddress The wallet address
     * @return Optional containing the student if found
     */
    Optional<Student> findByWalletAddress(String walletAddress);
    
    /**
     * Check if primary email exists
     * @param primaryEmail The primary email
     * @return true if exists, false otherwise
     */
    boolean existsByPrimaryEmail(String primaryEmail);
    
    /**
     * Check if wallet address exists
     * @param walletAddress The wallet address
     * @return true if exists, false otherwise
     */
    boolean existsByWalletAddress(String walletAddress);
}