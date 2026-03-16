package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.CollegeIssuer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollegeIssuerRepository extends JpaRepository<CollegeIssuer, Long> {
    
    Optional<CollegeIssuer> findByUsername(String username);
    
    Optional<CollegeIssuer> findByWalletAddress(String walletAddress);
    
    Optional<CollegeIssuer> findByEmail(String email);
    
    Optional<CollegeIssuer> findByUsernameAndIsActive(String username, Boolean isActive);
    
    Optional<CollegeIssuer> findByWalletAddressAndIsActive(String walletAddress, Boolean isActive);
    
    List<CollegeIssuer> findByUniversityShortCode(String universityShortCode);
    
    List<CollegeIssuer> findByUniversityShortCodeAndIsActive(String universityShortCode, Boolean isActive);
    
    List<CollegeIssuer> findByCreatedByAdminId(Long adminId);
    
    List<CollegeIssuer> findByCreatedByAdminIdAndIsActive(Long adminId, Boolean isActive);
    
    List<CollegeIssuer> findByIsActive(Boolean isActive);
    
    boolean existsByUsername(String username);
    
    boolean existsByWalletAddress(String walletAddress);
    
    boolean existsByEmail(String email);
    
    boolean existsByUniversityShortCodeAndEmail(String universityShortCode, String email);
}