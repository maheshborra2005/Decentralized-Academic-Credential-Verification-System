package com.academic.credentialverification.repository;

import com.academic.credentialverification.entity.University;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for University entity
 */
@Repository
public interface UniversityRepository extends JpaRepository<University, Long> {
    
    Optional<University> findByShortCode(String shortCode);
    
    Optional<University> findByName(String name);
    
    boolean existsByShortCode(String shortCode);
    
    boolean existsByName(String name);
    
    /**
     * Search universities by name or short code (case-insensitive)
     */
    @Query("SELECT u FROM University u WHERE " +
           "LOWER(u.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.shortCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "ORDER BY u.name ASC")
    List<University> searchByNameOrShortCode(@Param("searchTerm") String searchTerm);
    
    /**
     * Find all universities ordered by name
     */
    @Query("SELECT u FROM University u ORDER BY u.name ASC")
    List<University> findAllOrderByName();
}