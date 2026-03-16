package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.MasterAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MasterAdminRepository extends JpaRepository<MasterAdmin, Long> {
    
    Optional<MasterAdmin> findByUsername(String username);
    
    Optional<MasterAdmin> findByWalletAddress(String walletAddress);
    
    Optional<MasterAdmin> findByEmail(String email);
    
    Optional<MasterAdmin> findByUsernameAndIsActive(String username, Boolean isActive);
    
    Optional<MasterAdmin> findByWalletAddressAndIsActive(String walletAddress, Boolean isActive);
    
    boolean existsByUsername(String username);
    
    boolean existsByWalletAddress(String walletAddress);
    
    boolean existsByEmail(String email);
}