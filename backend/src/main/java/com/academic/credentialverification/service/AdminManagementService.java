package com.academic.credentialverification.service;

import com.academic.credentialverification.dto.CreateCollegeAdminRequest;
import com.academic.credentialverification.dto.CreateCollegeIssuerRequest;
import com.academic.credentialverification.entity.*;
import com.academic.credentialverification.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AdminManagementService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminManagementService.class);
    
    private final MasterAdminRepository masterAdminRepository;
    private final CollegeAdminRepository collegeAdminRepository;
    private final CollegeIssuerRepository collegeIssuerRepository;
    private final UniversityRepository universityRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    public AdminManagementService(MasterAdminRepository masterAdminRepository,
                                CollegeAdminRepository collegeAdminRepository,
                                CollegeIssuerRepository collegeIssuerRepository,
                                UniversityRepository universityRepository,
                                PasswordEncoder passwordEncoder) {
        this.masterAdminRepository = masterAdminRepository;
        this.collegeAdminRepository = collegeAdminRepository;
        this.collegeIssuerRepository = collegeIssuerRepository;
        this.universityRepository = universityRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * Authenticate master admin
     */
    public Optional<MasterAdmin> authenticateMasterAdmin(String walletAddress, String password) {
        Optional<MasterAdmin> adminOpt = masterAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
        
        // TEMPORARY: Allow simple password "admin123" for testing
        if (adminOpt.isPresent() && "admin123".equals(password)) {
            logger.info("Master admin authenticated successfully (TEMP): {}", walletAddress);
            return adminOpt;
        }
        
        // Original BCrypt check as fallback
        if (adminOpt.isPresent() && passwordEncoder.matches(password, adminOpt.get().getPasswordHash())) {
            logger.info("Master admin authenticated successfully: {}", walletAddress);
            return adminOpt;
        }
        
        logger.warn("Failed authentication attempt for master admin: {}", walletAddress);
        return Optional.empty();
    }
    
    /**
     * Authenticate college admin
     */
    public Optional<CollegeAdmin> authenticateCollegeAdmin(String walletAddress, String password) {
        Optional<CollegeAdmin> adminOpt = collegeAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
        
        // TEMPORARY: Allow simple password "admin123" for testing
        if (adminOpt.isPresent() && "admin123".equals(password)) {
            logger.info("College admin authenticated successfully (TEMP): {} for university: {}", 
                       walletAddress, adminOpt.get().getUniversityShortCode());
            return adminOpt;
        }
        
        // Original BCrypt check as fallback
        if (adminOpt.isPresent() && passwordEncoder.matches(password, adminOpt.get().getPasswordHash())) {
            logger.info("College admin authenticated successfully: {} for university: {}", 
                       walletAddress, adminOpt.get().getUniversityShortCode());
            return adminOpt;
        }
        
        logger.warn("Failed authentication attempt for college admin: {}", walletAddress);
        return Optional.empty();
    }
    
    /**
     * Authenticate college issuer
     */
    public Optional<CollegeIssuer> authenticateCollegeIssuer(String walletAddress, String password) {
        Optional<CollegeIssuer> issuerOpt = collegeIssuerRepository.findByWalletAddressAndIsActive(walletAddress, true);
        
        // TEMPORARY: Allow simple password "issuer123" for testing
        if (issuerOpt.isPresent() && "issuer123".equals(password)) {
            logger.info("College issuer authenticated successfully (TEMP): {} for university: {}", 
                       walletAddress, issuerOpt.get().getUniversityShortCode());
            return issuerOpt;
        }
        
        // Original BCrypt check as fallback
        if (issuerOpt.isPresent() && passwordEncoder.matches(password, issuerOpt.get().getPasswordHash())) {
            logger.info("College issuer authenticated successfully: {} for university: {}", 
                       walletAddress, issuerOpt.get().getUniversityShortCode());
            return issuerOpt;
        }
        
        logger.warn("Failed authentication attempt for college issuer: {}", walletAddress);
        return Optional.empty();
    }
    
    /**
     * Create college admin (only master admin can do this)
     */
    @Transactional
    public CollegeAdmin createCollegeAdmin(CreateCollegeAdminRequest request, Long masterAdminId) {
        logger.info("Creating college admin for university: {}", request.getUniversityShortCode());
        
        // Validate master admin exists
        MasterAdmin masterAdmin = masterAdminRepository.findById(masterAdminId)
            .orElseThrow(() -> new IllegalArgumentException("Master admin not found"));
        
        // Validate university exists
        University university = universityRepository.findByShortCode(request.getUniversityShortCode())
            .orElseThrow(() -> new IllegalArgumentException("University not found: " + request.getUniversityShortCode()));
        
        // Check for duplicates
        if (collegeAdminRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }
        
        if (collegeAdminRepository.existsByWalletAddress(request.getWalletAddress())) {
            throw new IllegalArgumentException("Wallet address already exists: " + request.getWalletAddress());
        }
        
        if (collegeAdminRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }
        
        // Create college admin
        CollegeAdmin collegeAdmin = new CollegeAdmin(
            request.getUsername(),
            passwordEncoder.encode(request.getPassword()),
            request.getFullName(),
            request.getEmail(),
            request.getWalletAddress(),
            request.getPrivateKey(),
            request.getUniversityShortCode(),
            masterAdmin
        );
        
        CollegeAdmin savedAdmin = collegeAdminRepository.save(collegeAdmin);
        logger.info("College admin created successfully: {} for university: {}", 
                   savedAdmin.getUsername(), savedAdmin.getUniversityShortCode());
        
        return savedAdmin;
    }
    
    /**
     * Create college issuer (only college admin can do this for their university)
     */
    @Transactional
    public CollegeIssuer createCollegeIssuer(CreateCollegeIssuerRequest request, Long collegeAdminId) {
        logger.info("Creating college issuer by admin ID: {}", collegeAdminId);
        
        // Validate college admin exists
        CollegeAdmin collegeAdmin = collegeAdminRepository.findById(collegeAdminId)
            .orElseThrow(() -> new IllegalArgumentException("College admin not found"));
        
        // Check for duplicates
        if (collegeIssuerRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }
        
        if (collegeIssuerRepository.existsByWalletAddress(request.getWalletAddress())) {
            throw new IllegalArgumentException("Wallet address already exists: " + request.getWalletAddress());
        }
        
        if (collegeIssuerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }
        
        // Create college issuer for the same university as the admin
        CollegeIssuer collegeIssuer = new CollegeIssuer(
            request.getUsername(),
            passwordEncoder.encode(request.getPassword()),
            request.getFullName(),
            request.getEmail(),
            request.getWalletAddress(),
            request.getPrivateKey(),
            collegeAdmin.getUniversityShortCode(), // Issuer gets same university as admin
            collegeAdmin
        );
        
        CollegeIssuer savedIssuer = collegeIssuerRepository.save(collegeIssuer);
        logger.info("College issuer created successfully: {} for university: {}", 
                   savedIssuer.getUsername(), savedIssuer.getUniversityShortCode());
        
        return savedIssuer;
    }
    
    /**
     * Get all college admins (master admin only) - includes both active and inactive
     */
    public List<CollegeAdmin> getAllCollegeAdmins() {
        // Return all admins (both active and inactive) for proper status display
        return collegeAdminRepository.findAll();
    }
    
    /**
     * Get college admins by university
     */
    public List<CollegeAdmin> getCollegeAdminsByUniversity(String universityShortCode) {
        return collegeAdminRepository.findByUniversityShortCodeAndIsActive(universityShortCode, true);
    }
    
    /**
     * Get college issuers by admin (college admin can see their issuers)
     */
    public List<CollegeIssuer> getCollegeIssuersByAdmin(Long adminId) {
        return collegeIssuerRepository.findByCreatedByAdminIdAndIsActive(adminId, true);
    }
    
    /**
     * Get college issuers by university
     */
    public List<CollegeIssuer> getCollegeIssuersByUniversity(String universityShortCode) {
        return collegeIssuerRepository.findByUniversityShortCodeAndIsActive(universityShortCode, true);
    }
    
    /**
     * Deactivate college admin
     */
    @Transactional
    public void deactivateCollegeAdmin(Long adminId) {
        CollegeAdmin admin = collegeAdminRepository.findById(adminId)
            .orElseThrow(() -> new IllegalArgumentException("College admin not found"));
        
        admin.setIsActive(false);
        collegeAdminRepository.save(admin);
        
        logger.info("College admin deactivated: {}", admin.getUsername());
    }
    
    /**
     * Deactivate college issuer
     */
    @Transactional
    public void deactivateCollegeIssuer(Long issuerId) {
        CollegeIssuer issuer = collegeIssuerRepository.findById(issuerId)
            .orElseThrow(() -> new IllegalArgumentException("College issuer not found"));
        
        issuer.setIsActive(false);
        collegeIssuerRepository.save(issuer);
        
        logger.info("College issuer deactivated: {}", issuer.getUsername());
    }
    
    /**
     * Validate if issuer can issue credentials for a university
     */
    public boolean canIssuerAccessUniversity(String walletAddress, String universityShortCode) {
        Optional<CollegeIssuer> issuerOpt = collegeIssuerRepository.findByWalletAddressAndIsActive(walletAddress, true);
        
        if (issuerOpt.isPresent()) {
            boolean canAccess = issuerOpt.get().getUniversityShortCode().equals(universityShortCode);
            logger.debug("Issuer {} access check for university {}: {}", walletAddress, universityShortCode, canAccess);
            return canAccess;
        }
        
        return false;
    }
    
    /**
     * Validate if admin can manage a university
     */
    public boolean canAdminAccessUniversity(String walletAddress, String universityShortCode) {
        Optional<CollegeAdmin> adminOpt = collegeAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
        
        if (adminOpt.isPresent()) {
            boolean canAccess = adminOpt.get().getUniversityShortCode().equals(universityShortCode);
            logger.debug("Admin {} access check for university {}: {}", walletAddress, universityShortCode, canAccess);
            return canAccess;
        }
        
        return false;
    }
}