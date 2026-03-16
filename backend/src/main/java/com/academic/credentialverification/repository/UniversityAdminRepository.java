package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.UniversityAdmin;
import com.academic.credentialverification.entity.UniversityAdminId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for university admin operations
 */
@Repository
public interface UniversityAdminRepository extends JpaRepository<UniversityAdmin, UniversityAdminId> {
    
    /**
     * Find all active university admins for a specific university
     * @param universityId The university ID
     * @return List of active university admins
     */
    @Query("SELECT ua FROM UniversityAdmin ua WHERE ua.universityId = :universityId AND ua.isActive = true")
    List<UniversityAdmin> findActiveAdminsByUniversityId(@Param("universityId") Long universityId);
    
    /**
     * Find all universities that a user is admin for
     * @param adminId The admin user ID
     * @return List of university admins for the user
     */
    @Query("SELECT ua FROM UniversityAdmin ua WHERE ua.adminId = :adminId AND ua.isActive = true")
    List<UniversityAdmin> findActiveUniversitiesByAdminId(@Param("adminId") Long adminId);
    
    /**
     * Check if user has access to a specific university
     * @param adminId The admin user ID
     * @param universityId The university ID
     * @return true if user has access, false otherwise
     */
    @Query("SELECT COUNT(ua) > 0 FROM UniversityAdmin ua WHERE ua.adminId = :adminId AND ua.universityId = :universityId AND ua.isActive = true")
    boolean hasUniversityAccess(@Param("adminId") Long adminId, @Param("universityId") Long universityId);
    
    /**
     * Find university admin by admin ID and university ID
     * @param adminId The admin user ID
     * @param universityId The university ID
     * @return Optional containing the university admin if found
     */
    Optional<UniversityAdmin> findByAdminIdAndUniversityId(Long adminId, Long universityId);
    
    /**
     * Find university admin by wallet address
     * @param walletAddress The wallet address
     * @return List of university admins with the wallet address
     */
    List<UniversityAdmin> findByWalletAddress(String walletAddress);
    
    /**
     * Check if wallet address is assigned to any university
     * @param walletAddress The wallet address
     * @return true if wallet is assigned, false otherwise
     */
    boolean existsByWalletAddress(String walletAddress);
    
    /**
     * Get all admins assigned by a specific super admin
     * @param assignedBy The super admin user ID
     * @return List of university admins assigned by the super admin
     */
    List<UniversityAdmin> findByAssignedBy(Long assignedBy);
}