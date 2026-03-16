package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.StudentCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for StudentCredential entity
 */
@Repository
public interface StudentCredentialRepository extends JpaRepository<StudentCredential, Long> {
    
    Optional<StudentCredential> findByLoginEmail(String loginEmail);
    
    Optional<StudentCredential> findByStudentId(Long studentId);
    
    boolean existsByLoginEmail(String loginEmail);
}