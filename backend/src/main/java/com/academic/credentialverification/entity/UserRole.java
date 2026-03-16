package com.academic.credentialverification.entity;

/**
 * Enumeration for operational user roles in the system - now includes hierarchical structure
 */
public enum UserRole {
    SUPER_ADMIN,  // Can manage all universities and create university admins
    ADMIN,        // University-level admin (deprecated, use SUPER_ADMIN)
    ISSUER,       // Can issue credentials for their assigned university
    VERIFIER      // Can verify credentials for their assigned university
}