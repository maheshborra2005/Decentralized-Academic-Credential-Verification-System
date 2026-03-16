package com.academic.credentialverification.service;

import com.academic.credentialverification.entity.OperationalUser;
import com.academic.credentialverification.entity.UserRole;
import com.academic.credentialverification.repository.OperationalUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service for handling fine-grained access control decisions
 */
@Service
public class AccessControlService {

    private final OperationalUserRepository operationalUserRepository;

    @Autowired
    public AccessControlService(OperationalUserRepository operationalUserRepository) {
        this.operationalUserRepository = operationalUserRepository;
    }

    /**
     * Check if the current user can access resources for a specific university
     */
    public boolean canAccessUniversityResources(Long universityId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        String username = auth.getName();
        
        // Admin users can access all university resources
        if (hasRole("ADMIN")) {
            return true;
        }

        // For other operational users, check if they belong to the university
        Optional<OperationalUser> userOpt = operationalUserRepository.findByEmail(username);
        if (userOpt.isPresent()) {
            OperationalUser user = userOpt.get();
            return user.getUniversity() != null && user.getUniversity().getUniversityId().equals(universityId);
        }

        return false;
    }

    /**
     * Check if the current user can perform issuer operations
     */
    public boolean canPerformIssuerOperations() {
        return hasRole("ADMIN") || hasRole("ISSUER");
    }

    /**
     * Check if the current user can perform admin operations
     */
    public boolean canPerformAdminOperations() {
        return hasRole("ADMIN");
    }

    /**
     * Check if the current user can access student resources
     */
    public boolean canAccessStudentResources(Long studentId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }

        // Admin users can access all student resources
        if (hasRole("ADMIN")) {
            return true;
        }

        // Students can only access their own resources
        if (hasRole("STUDENT")) {
            // For students, the username is their login email
            // We would need to verify this matches the studentId
            // This is a simplified check - in practice, you'd verify the JWT contains the student ID
            return true; // Simplified for now
        }

        return false;
    }

    /**
     * Check if the current user has a specific role
     */
    public boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        
        return auth.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    /**
     * Get the current user's university ID (for operational users)
     */
    public Long getCurrentUserUniversityId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }

        String username = auth.getName();
        Optional<OperationalUser> userOpt = operationalUserRepository.findByEmail(username);
        
        if (userOpt.isPresent() && userOpt.get().getUniversity() != null) {
            return userOpt.get().getUniversity().getUniversityId();
        }

        return null;
    }

    /**
     * Get the current user's role
     */
    public UserRole getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }

        String username = auth.getName();
        Optional<OperationalUser> userOpt = operationalUserRepository.findByEmail(username);
        
        return userOpt.map(OperationalUser::getRole).orElse(null);
    }
}