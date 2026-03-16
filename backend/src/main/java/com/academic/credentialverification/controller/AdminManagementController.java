package com.academic.credentialverification.controller;

import com.academic.credentialverification.dto.*;
import com.academic.credentialverification.entity.*;
import com.academic.credentialverification.repository.*;
import com.academic.credentialverification.service.AdminManagementService;
import com.academic.credentialverification.service.JwtService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, maxAge = 3600)
public class AdminManagementController {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminManagementController.class);
    
    private final AdminManagementService adminManagementService;
    private final JwtService jwtService;
    private final MasterAdminRepository masterAdminRepository;
    private final CollegeAdminRepository collegeAdminRepository;
    private final UniversityRepository universityRepository;
    
    @Autowired
    public AdminManagementController(AdminManagementService adminManagementService, 
                                   JwtService jwtService,
                                   MasterAdminRepository masterAdminRepository,
                                   CollegeAdminRepository collegeAdminRepository,
                                   UniversityRepository universityRepository) {
        this.adminManagementService = adminManagementService;
        this.jwtService = jwtService;
        this.masterAdminRepository = masterAdminRepository;
        this.collegeAdminRepository = collegeAdminRepository;
        this.universityRepository = universityRepository;
    }
    
    /**
     * Master admin login
     */
    @PostMapping("/master/login")
    public ResponseEntity<?> masterAdminLogin(@Valid @RequestBody AdminLoginRequest request) {
        logger.info("Master admin login attempt for wallet: {}", request.getWalletAddress());
        
        try {
            Optional<MasterAdmin> adminOpt = adminManagementService.authenticateMasterAdmin(
                request.getWalletAddress(), request.getPassword());
            
            if (adminOpt.isPresent()) {
                MasterAdmin admin = adminOpt.get();
                String token = jwtService.generateToken(admin.getWalletAddress(), "MASTER_ADMIN", "ADMIN");
                
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("user", Map.of(
                    "id", admin.getId(),
                    "username", admin.getUsername(),
                    "fullName", admin.getFullName(),
                    "email", admin.getEmail(),
                    "walletAddress", admin.getWalletAddress(),
                    "role", "MASTER_ADMIN"
                ));
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
            }
        } catch (Exception e) {
            logger.error("Master admin login failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Login failed"));
        }
    }
    
    /**
     * College admin login
     */
    @PostMapping("/college/login")
    public ResponseEntity<?> collegeAdminLogin(@Valid @RequestBody AdminLoginRequest request) {
        logger.info("College admin login attempt for wallet: {}", request.getWalletAddress());
        
        try {
            Optional<CollegeAdmin> adminOpt = adminManagementService.authenticateCollegeAdmin(
                request.getWalletAddress(), request.getPassword());
            
            if (adminOpt.isPresent()) {
                CollegeAdmin admin = adminOpt.get();
                String token = jwtService.generateToken(admin.getWalletAddress(), "COLLEGE_ADMIN", "ADMIN");
                
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("user", Map.of(
                    "id", admin.getId(),
                    "username", admin.getUsername(),
                    "fullName", admin.getFullName(),
                    "email", admin.getEmail(),
                    "walletAddress", admin.getWalletAddress(),
                    "universityShortCode", admin.getUniversityShortCode(),
                    "role", "COLLEGE_ADMIN"
                ));
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
            }
        } catch (Exception e) {
            logger.error("College admin login failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Login failed"));
        }
    }
    
    /**
     * College issuer login
     */
    @PostMapping("/issuer/login")
    public ResponseEntity<?> collegeIssuerLogin(@Valid @RequestBody AdminLoginRequest request) {
        logger.info("College issuer login attempt for wallet: {}", request.getWalletAddress());
        
        try {
            Optional<CollegeIssuer> issuerOpt = adminManagementService.authenticateCollegeIssuer(
                request.getWalletAddress(), request.getPassword());
            
            if (issuerOpt.isPresent()) {
                CollegeIssuer issuer = issuerOpt.get();
                String token = jwtService.generateToken(issuer.getWalletAddress(), "COLLEGE_ISSUER", "ISSUER");
                
                Map<String, Object> response = new HashMap<>();
                response.put("token", token);
                response.put("user", Map.of(
                    "id", issuer.getId(),
                    "username", issuer.getUsername(),
                    "fullName", issuer.getFullName(),
                    "email", issuer.getEmail(),
                    "walletAddress", issuer.getWalletAddress(),
                    "universityShortCode", issuer.getUniversityShortCode(),
                    "role", "COLLEGE_ISSUER"
                ));
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
            }
        } catch (Exception e) {
            logger.error("College issuer login failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Login failed"));
        }
    }
    
    /**
     * Create college admin (Master admin only)
     */
    @PostMapping("/master/create-college-admin")
    public ResponseEntity<?> createCollegeAdmin(@Valid @RequestBody CreateCollegeAdminRequest request,
                                              @RequestHeader("Authorization") String authHeader) {
        logger.info("Creating college admin for university: {}", request.getUniversityShortCode());
        
        try {
            // Extract wallet address from JWT token
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            
            // Get master admin by wallet address
            Optional<MasterAdmin> masterAdminOpt = masterAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
            if (masterAdminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only master admin can create college admins"));
            }
            
            CollegeAdmin createdAdmin = adminManagementService.createCollegeAdmin(request, masterAdminOpt.get().getId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "College admin created successfully");
            response.put("admin", Map.of(
                "id", createdAdmin.getId(),
                "username", createdAdmin.getUsername(),
                "fullName", createdAdmin.getFullName(),
                "email", createdAdmin.getEmail(),
                "walletAddress", createdAdmin.getWalletAddress(),
                "universityShortCode", createdAdmin.getUniversityShortCode()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create college admin: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error creating college admin", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to create college admin"));
        }
    }
    
    /**
     * Create college issuer (College admin only)
     */
    @PostMapping("/college/create-issuer")
    public ResponseEntity<?> createCollegeIssuer(@Valid @RequestBody CreateCollegeIssuerRequest request,
                                                @RequestHeader("Authorization") String authHeader) {
        logger.info("Creating college issuer");
        
        try {
            // Extract wallet address from JWT token
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            
            // Get college admin by wallet address
            Optional<CollegeAdmin> adminOpt = collegeAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
            if (adminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only college admin can create issuers"));
            }
            
            CollegeIssuer createdIssuer = adminManagementService.createCollegeIssuer(request, adminOpt.get().getId());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "College issuer created successfully");
            response.put("issuer", Map.of(
                "id", createdIssuer.getId(),
                "username", createdIssuer.getUsername(),
                "fullName", createdIssuer.getFullName(),
                "email", createdIssuer.getEmail(),
                "walletAddress", createdIssuer.getWalletAddress(),
                "universityShortCode", createdIssuer.getUniversityShortCode()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create college issuer: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error creating college issuer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to create college issuer"));
        }
    }
    
    /**
     * Get all college admins (Master admin only)
     */
    @GetMapping("/master/college-admins")
    public ResponseEntity<?> getAllCollegeAdmins() {
        try {
            List<CollegeAdmin> admins = adminManagementService.getAllCollegeAdmins();
            
            List<Map<String, Object>> adminList = admins.stream()
                .<Map<String, Object>>map(admin -> Map.of(
                    "id", admin.getId(),
                    "username", admin.getUsername(),
                    "fullName", admin.getFullName(),
                    "email", admin.getEmail(),
                    "walletAddress", admin.getWalletAddress(),
                    "universityShortCode", admin.getUniversityShortCode(),
                    "createdAt", admin.getCreatedAt(),
                    "isActive", admin.getIsActive()
                ))
                .toList();
            
            return ResponseEntity.ok(Map.of("admins", adminList));
            
        } catch (Exception e) {
            logger.error("Error fetching college admins", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch college admins"));
        }
    }
    
    /**
     * Get college issuers for current admin
     */
    @GetMapping("/college/issuers")
    public ResponseEntity<?> getCollegeIssuers(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            
            // Get college admin by wallet address
            Optional<CollegeAdmin> adminOpt = collegeAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
            if (adminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
            }
            
            List<CollegeIssuer> issuers = adminManagementService.getCollegeIssuersByAdmin(adminOpt.get().getId());
            
            List<Map<String, Object>> issuerList = issuers.stream()
                .<Map<String, Object>>map(issuer -> Map.of(
                    "id", issuer.getId(),
                    "username", issuer.getUsername(),
                    "fullName", issuer.getFullName(),
                    "email", issuer.getEmail(),
                    "walletAddress", issuer.getWalletAddress(),
                    "universityShortCode", issuer.getUniversityShortCode(),
                    "createdAt", issuer.getCreatedAt(),
                    "isActive", issuer.getIsActive()
                ))
                .toList();
            
            return ResponseEntity.ok(Map.of("issuers", issuerList));
            
        } catch (Exception e) {
            logger.error("Error fetching college issuers", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch college issuers"));
        }
    }
    
    /**
     * Deactivate college admin (Master admin only)
     */
    @PutMapping("/master/deactivate-admin/{adminId}")
    public ResponseEntity<?> deactivateCollegeAdmin(@PathVariable Long adminId) {
        try {
            adminManagementService.deactivateCollegeAdmin(adminId);
            return ResponseEntity.ok(Map.of("message", "College admin deactivated successfully"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error deactivating college admin", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to deactivate college admin"));
        }
    }
    
    /**
     * Deactivate college issuer (College admin only)
     */
    @PutMapping("/college/deactivate-issuer/{issuerId}")
    public ResponseEntity<?> deactivateCollegeIssuer(@PathVariable Long issuerId) {
        try {
            adminManagementService.deactivateCollegeIssuer(issuerId);
            return ResponseEntity.ok(Map.of("message", "College issuer deactivated successfully"));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Error deactivating college issuer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to deactivate college issuer"));
        }
    }
    
    /**
     * Validate issuer access to university (for credential issuance)
     */
    @GetMapping("/validate-issuer-access/{universityShortCode}")
    public ResponseEntity<?> validateIssuerAccess(@PathVariable String universityShortCode,
                                                 @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            
            boolean canAccess = adminManagementService.canIssuerAccessUniversity(walletAddress, universityShortCode);
            
            return ResponseEntity.ok(Map.of(
                "canAccess", canAccess,
                "universityShortCode", universityShortCode
            ));
            
        } catch (Exception e) {
            logger.error("Error validating issuer access", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to validate access"));
        }
    }
    
    /**
     * Get all universities (for dropdown in admin creation forms)
     */
    @GetMapping("/universities")
    public ResponseEntity<?> getAllUniversities() {
        logger.info("Getting all universities...");
        try {
            logger.info("Calling universityRepository.findAll()...");
            // Use findAll and sort manually to avoid any query issues
            List<University> universities = universityRepository.findAll();
            logger.info("Found {} universities", universities.size());
            
            universities.sort((u1, u2) -> u1.getName().compareToIgnoreCase(u2.getName()));
            logger.info("Sorted universities");
            
            List<Map<String, Object>> universityList = universities.stream()
                .<Map<String, Object>>map(university -> {
                    logger.debug("Processing university: {}", university.getName());
                    return Map.of(
                        "id", university.getUniversityId(),
                        "name", university.getName(),
                        "shortCode", university.getShortCode(),
                        "country", university.getCountry() != null ? university.getCountry() : "",
                        "displayName", university.getName() + " (" + university.getShortCode() + ")"
                    );
                })
                .toList();
            
            logger.info("Processed {} universities into response format", universityList.size());
            return ResponseEntity.ok(Map.of("universities", universityList));
            
        } catch (Exception e) {
            logger.error("Error fetching universities", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch universities"));
        }
    }
    
    /**
     * Get all universities (for dropdown in admin creation forms)
     * This endpoint provides all universities for initial dropdown population
     */
    @GetMapping("/universities/all")
    public ResponseEntity<?> getAllUniversitiesForDropdown() {
        logger.info("Getting all universities for dropdown");
        try {
            List<University> universities = universityRepository.findAll();
            universities.sort((u1, u2) -> u1.getName().compareToIgnoreCase(u2.getName()));
            
            List<Map<String, Object>> universityList = universities.stream()
                .<Map<String, Object>>map(university -> Map.of(
                    "id", university.getUniversityId(),
                    "name", university.getName(),
                    "shortCode", university.getShortCode(),
                    "country", university.getCountry() != null ? university.getCountry() : "",
                    "displayName", university.getName() + " (" + university.getShortCode() + ")"
                ))
                .toList();
            
            logger.info("Successfully processed {} universities for dropdown", universityList.size());
            return ResponseEntity.ok(Map.of("universities", universityList));
            
        } catch (Exception e) {
            logger.error("Error fetching all universities for dropdown", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch universities"));
        }
    }
    
    /**
     * Search universities by name or short code (for searchable dropdown)
     */
    @GetMapping("/universities/search")
    public ResponseEntity<?> searchUniversities(@RequestParam(value = "q", required = false) String q) {
        // Handle null or empty query parameter
        String searchQuery = (q != null) ? q : "";
        logger.info("Searching universities with query: '{}'", searchQuery);
        try {
            List<University> universities;
            
            if (searchQuery.trim().isEmpty()) {
                logger.info("Empty search term, fetching all universities");
                // If search term is empty, return all universities
                universities = universityRepository.findAll();
                logger.info("Found {} universities from findAll()", universities.size());
                universities.sort((u1, u2) -> u1.getName().compareToIgnoreCase(u2.getName()));
                logger.info("Sorted universities successfully");
            } else {
                logger.info("Non-empty search term, using search query");
                universities = universityRepository.searchByNameOrShortCode(searchQuery.trim());
                logger.info("Found {} universities from search", universities.size());
            }
            
            logger.info("Converting {} universities to response format", universities.size());
            List<Map<String, Object>> universityList = universities.stream()
                .<Map<String, Object>>map(university -> Map.of(
                    "id", university.getUniversityId(),
                    "name", university.getName(),
                    "shortCode", university.getShortCode(),
                    "country", university.getCountry() != null ? university.getCountry() : "",
                    "displayName", university.getName() + " (" + university.getShortCode() + ")"
                ))
                .toList();
            
            logger.info("Successfully processed {} universities", universityList.size());
            return ResponseEntity.ok(Map.of("universities", universityList));
            
        } catch (Exception e) {
            logger.error("Error searching universities with query: '{}'", searchQuery, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to search universities"));
        }
    }
    
    // =====================================================
    // UNIVERSITY CRUD OPERATIONS (Master Admin Only)
    // =====================================================
    
    /**
     * Get all universities with full details (Master admin only)
     */
    @GetMapping("/master/universities")
    public ResponseEntity<?> getAllUniversitiesForManagement(@RequestHeader("Authorization") String authHeader) {
        logger.info("Getting all universities for management");
        try {
            // Verify master admin access
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            Optional<MasterAdmin> masterAdminOpt = masterAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
            if (masterAdminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only master admin can manage universities"));
            }
            
            List<University> universities = universityRepository.findAll();
            universities.sort((u1, u2) -> u1.getName().compareToIgnoreCase(u2.getName()));
            
            List<Map<String, Object>> universityList = universities.stream()
                .<Map<String, Object>>map(university -> Map.of(
                    "id", university.getUniversityId(),
                    "name", university.getName(),
                    "shortCode", university.getShortCode(),
                    "country", university.getCountry() != null ? university.getCountry() : "",
                    "address", university.getAddress() != null ? university.getAddress() : "",
                    "website", university.getWebsite() != null ? university.getWebsite() : "",
                    "createdAt", university.getCreatedAt()
                ))
                .toList();
            
            logger.info("Successfully fetched {} universities for management", universityList.size());
            return ResponseEntity.ok(Map.of("universities", universityList));
            
        } catch (Exception e) {
            logger.error("Error fetching universities for management", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to fetch universities"));
        }
    }
    
    /**
     * Create a new university (Master admin only)
     */
    @PostMapping("/master/universities")
    public ResponseEntity<?> createUniversity(@Valid @RequestBody CreateUniversityRequest request,
                                            @RequestHeader("Authorization") String authHeader) {
        logger.info("Creating new university: {}", request.getName());
        try {
            // Verify master admin access
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            Optional<MasterAdmin> masterAdminOpt = masterAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
            if (masterAdminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only master admin can create universities"));
            }
            
            // Check if university with same name or short code already exists
            if (universityRepository.existsByName(request.getName())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "University with this name already exists"));
            }
            
            if (universityRepository.existsByShortCode(request.getShortCode().toUpperCase())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "University with this short code already exists"));
            }
            
            // Create new university
            University university = new University();
            university.setName(request.getName());
            university.setShortCode(request.getShortCode().toUpperCase());
            university.setCountry(request.getCountry());
            university.setAddress(request.getAddress());
            university.setWebsite(request.getWebsite());
            
            University savedUniversity = universityRepository.save(university);
            
            Map<String, Object> response = Map.of(
                "message", "University created successfully",
                "university", Map.of(
                    "id", savedUniversity.getUniversityId(),
                    "name", savedUniversity.getName(),
                    "shortCode", savedUniversity.getShortCode(),
                    "country", savedUniversity.getCountry() != null ? savedUniversity.getCountry() : "",
                    "address", savedUniversity.getAddress() != null ? savedUniversity.getAddress() : "",
                    "website", savedUniversity.getWebsite() != null ? savedUniversity.getWebsite() : "",
                    "createdAt", savedUniversity.getCreatedAt()
                )
            );
            
            logger.info("Successfully created university: {} ({})", savedUniversity.getName(), savedUniversity.getShortCode());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error creating university", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to create university"));
        }
    }
    
    /**
     * Update an existing university (Master admin only)
     */
    @PutMapping("/master/universities/{universityId}")
    public ResponseEntity<?> updateUniversity(@PathVariable Long universityId,
                                            @Valid @RequestBody UpdateUniversityRequest request,
                                            @RequestHeader("Authorization") String authHeader) {
        logger.info("Updating university with ID: {}", universityId);
        try {
            // Verify master admin access
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            Optional<MasterAdmin> masterAdminOpt = masterAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
            if (masterAdminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only master admin can update universities"));
            }
            
            // Find the university to update
            Optional<University> universityOpt = universityRepository.findById(universityId);
            if (universityOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            University university = universityOpt.get();
            
            // Check if new name or short code conflicts with other universities
            if (!university.getName().equals(request.getName()) && 
                universityRepository.existsByName(request.getName())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "University with this name already exists"));
            }
            
            if (!university.getShortCode().equals(request.getShortCode().toUpperCase()) && 
                universityRepository.existsByShortCode(request.getShortCode().toUpperCase())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "University with this short code already exists"));
            }
            
            // Update university fields
            university.setName(request.getName());
            university.setShortCode(request.getShortCode().toUpperCase());
            university.setCountry(request.getCountry());
            university.setAddress(request.getAddress());
            university.setWebsite(request.getWebsite());
            
            University updatedUniversity = universityRepository.save(university);
            
            Map<String, Object> response = Map.of(
                "message", "University updated successfully",
                "university", Map.of(
                    "id", updatedUniversity.getUniversityId(),
                    "name", updatedUniversity.getName(),
                    "shortCode", updatedUniversity.getShortCode(),
                    "country", updatedUniversity.getCountry() != null ? updatedUniversity.getCountry() : "",
                    "address", updatedUniversity.getAddress() != null ? updatedUniversity.getAddress() : "",
                    "website", updatedUniversity.getWebsite() != null ? updatedUniversity.getWebsite() : "",
                    "createdAt", updatedUniversity.getCreatedAt()
                )
            );
            
            logger.info("Successfully updated university: {} ({})", updatedUniversity.getName(), updatedUniversity.getShortCode());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error updating university", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to update university"));
        }
    }
    
    /**
     * Delete a university (Master admin only)
     */
    @DeleteMapping("/master/universities/{universityId}")
    public ResponseEntity<?> deleteUniversity(@PathVariable Long universityId,
                                            @RequestHeader("Authorization") String authHeader) {
        logger.info("Deleting university with ID: {}", universityId);
        try {
            // Verify master admin access
            String token = authHeader.replace("Bearer ", "");
            String walletAddress = jwtService.extractUsername(token);
            Optional<MasterAdmin> masterAdminOpt = masterAdminRepository.findByWalletAddressAndIsActive(walletAddress, true);
            if (masterAdminOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only master admin can delete universities"));
            }
            
            // Find the university to delete
            Optional<University> universityOpt = universityRepository.findById(universityId);
            if (universityOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            University university = universityOpt.get();
            
            // Check if there are any college admins or issuers associated with this university
            List<CollegeAdmin> associatedAdmins = collegeAdminRepository.findByUniversityShortCode(university.getShortCode());
            if (!associatedAdmins.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Cannot delete university. There are " + associatedAdmins.size() + " college admins associated with this university."));
            }
            
            // Delete the university
            universityRepository.delete(university);
            
            logger.info("Successfully deleted university: {} ({})", university.getName(), university.getShortCode());
            return ResponseEntity.ok(Map.of("message", "University deleted successfully"));
            
        } catch (Exception e) {
            logger.error("Error deleting university", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Failed to delete university"));
        }
    }
}