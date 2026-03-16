package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.OperationalUser;
import com.academic.credentialverification.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for OperationalUser entity
 */
@Repository
public interface OperationalUserRepository extends JpaRepository<OperationalUser, Long> {
    
    Optional<OperationalUser> findByEmail(String email);
    
    List<OperationalUser> findByRole(UserRole role);
    
    List<OperationalUser> findByUniversityUniversityId(Long universityId);
    
    boolean existsByEmail(String email);
}