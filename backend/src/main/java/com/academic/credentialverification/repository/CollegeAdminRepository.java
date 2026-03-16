package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.CollegeAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollegeAdminRepository extends JpaRepository<CollegeAdmin, Long> {
    
    Optional<CollegeAdmin> findByUsername(String username);
    
    Optional<CollegeAdmin> findByWalletAddress(String walletAddress);
    
    Optional<CollegeAdmin> findByEmail(String email);
    
    Optional<CollegeAdmin> findByUsernameAndIsActive(String username, Boolean isActive);
    
    Optional<CollegeAdmin> findByWalletAddressAndIsActive(String walletAddress, Boolean isActive);
    
    List<CollegeAdmin> findByUniversityShortCode(String universityShortCode);
    
    List<CollegeAdmin> findByUniversityShortCodeAndIsActive(String universityShortCode, Boolean isActive);
    
    List<CollegeAdmin> findByIsActive(Boolean isActive);
    
    boolean existsByUsername(String username);
    
    boolean existsByWalletAddress(String walletAddress);
    
    boolean existsByEmail(String email);
    
    boolean existsByUniversityShortCodeAndEmail(String universityShortCode, String email);
}