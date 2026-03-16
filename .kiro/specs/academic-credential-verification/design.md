# Design Document: Academic Credential Verification System

## Overview

The Decentralized Academic Credential Verification System is a hybrid blockchain-database application that provides secure, verifiable academic credential management. The system uses a modular monolith architecture with Java Spring Boot backend, React frontend, PostgreSQL for off-chain data storage, and Ethereum blockchain for immutable credential hash storage.

The core innovation is the hybrid approach: storing only cryptographic hashes on the blockchain while maintaining detailed credential data in a private database. This provides the security benefits of blockchain immutability while ensuring privacy and performance for sensitive academic data.

## Architecture

### System Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        A[React Frontend]
        B[MetaMask Wallet]
    end
    
    subgraph "API Layer"
        C[Spring Boot Backend]
        D[REST API Controllers]
        E[Security Layer - JWT/RBAC]
    end
    
    subgraph "Service Layer"
        F[Authentication Service]
        G[Credential Service]
        H[Blockchain Service]
        I[Verification Service]
        J[Audit Service]
    end
    
    subgraph "Data Layer"
        K[PostgreSQL Database]
        L[Ethereum Blockchain]
        M[Smart Contract]
    end
    
    A --> D
    B --> A
    D --> E
    E --> F
    E --> G
    E --> H
    E --> I
    E --> J
    G --> K
    H --> L
    H --> M
    I --> K
    I --> M
    J --> K
```

### Technology Stack

- **Frontend**: React 18+ with TypeScript, Material-UI for components
- **Backend**: Java 17+, Spring Boot 3.x, Spring Security, Spring Data JPA
- **Database**: PostgreSQL 14+ with JSONB support for credential storage
- **Blockchain**: Ethereum (Sepolia testnet), Solidity 0.8.x smart contracts
- **Blockchain Integration**: Web3j library for Java-Ethereum interaction
- **Authentication**: JWT tokens with BCrypt password hashing
- **Security**: HTTPS/TLS, OWASP compliance, role-based access control

## Components and Interfaces

### Backend Components

#### 1. Authentication Controller & Service
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/student/register")
    public ResponseEntity<AuthResponse> registerStudent(@RequestBody StudentRegisterRequest request);
    
    @PostMapping("/student/login") 
    public ResponseEntity<AuthResponse> loginStudent(@RequestBody StudentLoginRequest request);
    
    @PostMapping("/operational/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthResponse> registerOperationalUser(@RequestBody OperationalUserRegisterRequest request);
    
    @PostMapping("/operational/login")
    public ResponseEntity<AuthResponse> loginOperationalUser(@RequestBody OperationalUserLoginRequest request);
    
    @PostMapping("/logout")
    public ResponseEntity<Void> logout();
    
    @PostMapping("/mfa/verify")
    public ResponseEntity<AuthResponse> verifyMFA(@RequestBody MFAVerificationRequest request);
}

@Service
public class AuthService {
    public AuthResponse registerStudent(StudentRegisterRequest request);
    public AuthResponse registerOperationalUser(OperationalUserRegisterRequest request);
    public AuthResponse authenticateStudent(StudentLoginRequest request);
    public AuthResponse authenticateOperationalUser(OperationalUserLoginRequest request);
    public boolean validateMFA(Long userId, String otpCode);
    public String generateMFAToken(Long userId);
}
```

#### 2. Credential Management
```java
@RestController
@RequestMapping("/api/credentials")
public class CredentialController {
    @PostMapping("/issue")
    @PreAuthorize("hasRole('ISSUER')")
    public ResponseEntity<CredentialResponse> issueCredential(@RequestBody CredentialRequest request);
    
    @PostMapping("/issue-batch")
    @PreAuthorize("hasRole('ISSUER')")
    public ResponseEntity<BatchResponse> issueBatchCredentials(@RequestParam MultipartFile file);
    
    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<List<CredentialSummary>> getStudentCredentials(@PathVariable Long studentId);
    
    @PostMapping("/{credentialId}/revoke")
    @PreAuthorize("hasRole('ISSUER')")
    public ResponseEntity<Void> revokeCredential(@PathVariable Long credentialId);
}

@Service
public class CredentialService {
    private final DynamicCredentialRepository dynamicCredentialRepository;
    private final BlockchainService blockchainService;
    
    public String generateCredentialHash(CredentialData data);
    public CredentialResponse issueCredential(CredentialRequest request);
    public BatchResponse processBatchIssuance(List<CredentialData> credentials, String universityShortCode);
    public void revokeCredential(String credentialHash, String issuerAddress, String universityShortCode);
    public List<Credential> getCredentialsForStudent(Long studentId, String universityShortCode);
}

@Service
public class DynamicCredentialRepository {
    public void createCredentialTableForUniversity(String shortCode);
    public void saveCredential(Credential credential, String universityShortCode);
    public Optional<Credential> findByHash(String hash, String universityShortCode);
    public List<Credential> findByStudentId(Long studentId, String universityShortCode);
    public void updateCredentialStatus(String hash, CredentialStatus status, String universityShortCode);
}
```

#### 3. Blockchain Integration
```java
@Service
public class BlockchainService {
    private Web3j web3j;
    private CredentialContract contract;
    
    public TransactionReceipt issueCredentialOnChain(String hash, String studentAddress, String issuerAddress);
    public boolean isCredentialValid(String hash);
    public TransactionReceipt revokeCredentialOnChain(String hash, String issuerAddress);
    public Optional<CredentialRecord> getCredentialRecord(String hash);
}
```

#### 4. Verification Service
```java
@RestController
@RequestMapping("/api/verify")
public class VerificationController {
    @GetMapping("/credential/{hash}")
    public ResponseEntity<VerificationResponse> verifyCredential(@PathVariable String hash);
    
    @GetMapping("/link/{token}")
    public ResponseEntity<VerificationResponse> verifyByShareLink(@PathVariable String token);
}

@Service
public class VerificationService {
    public VerificationResponse verifyCredential(String hash);
    public VerificationResponse verifyByShareLink(String token);
    private CredentialData retrieveOffChainData(String hash);
}
```

### Smart Contract Interface

```solidity
pragma solidity ^0.8.0;

contract CredentialContract {
    struct CredentialRecord {
        address issuer;
        address owner;
        string credentialHash;
        bool isRevoked;
        uint256 issueDate;
    }
    
    mapping(string => CredentialRecord) public credentials;
    mapping(address => bool) public authorizedIssuers;
    
    function issueCredential(string memory hash, address owner) external;
    function revokeCredential(string memory hash) external;
    function isCredentialValid(string memory hash) external view returns (bool);
    function getCredentialRecord(string memory hash) external view returns (CredentialRecord memory);
}
```

### Frontend Components

#### 1. Authentication Components
- `LoginForm`: User login with email/password
- `RegisterForm`: New user registration
- `MFAComponent`: Multi-factor authentication for admins
- `ProtectedRoute`: Route protection based on user roles

#### 2. Student Portal Components
- `StudentDashboard`: Overview of student's credentials
- `CredentialList`: Paginated list of student credentials
- `CredentialDetail`: Detailed view of individual credential
- `WalletConnection`: MetaMask wallet integration
- `ShareLinkGenerator`: Generate shareable verification links

#### 3. Issuer Portal Components
- `IssuerDashboard`: Issuer overview and statistics
- `CredentialIssueForm`: Manual credential issuance
- `BatchUpload`: File upload for batch credential issuance
- `CredentialManagement`: View and revoke issued credentials

#### 4. Verifier Portal Components
- `VerificationForm`: Input credential hash or scan QR code
- `VerificationResult`: Display verification status and credential details
- `PublicVerification`: Public-facing verification interface

## Data Models

### Database Schema

The system uses a multi-tenant database architecture where each university has its own credential table for data isolation and security.

#### Identity Tables (Centralized)

##### Universities Table
```sql
CREATE TABLE universities (
    university_id BIGSERIAL PRIMARY KEY,
    short_code VARCHAR(50) NOT NULL UNIQUE, -- Used for dynamic credential table naming (e.g., credentials_GTU)
    name VARCHAR(255) NOT NULL UNIQUE,
    country VARCHAR(100),
    address TEXT,
    issuer_wallet_address CHAR(42) NOT NULL UNIQUE, -- Public key for transaction signing
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
```

##### Students Table (Central Identity)
```sql
CREATE TABLE students (
    student_id BIGSERIAL PRIMARY KEY,
    wallet_address CHAR(42) NOT NULL UNIQUE, -- Student's immutable blockchain identifier
    display_name VARCHAR(255) NOT NULL,    -- Student's preferred name for portal
    primary_email VARCHAR(255) NOT NULL UNIQUE,
    phone_no VARCHAR(20),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
```

#### Authentication Tables (Separate Access Control)

##### Student Credentials Table
```sql
CREATE TABLE student_credentials (
    student_id BIGINT PRIMARY KEY, -- Foreign Key is also the Primary Key (1:1 relationship)
    login_email VARCHAR(255) NOT NULL UNIQUE, -- Login ID
    password_hash CHAR(60) NOT NULL, -- BCrypt hash
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);
```

##### Operational Users Table (Staff/Verifier)
```sql
CREATE TABLE users_operational (
    user_id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE, -- Staff/Verifier Login ID
    password_hash CHAR(60) NOT NULL, -- BCrypt hash
    role VARCHAR(50) NOT NULL,       -- ADMIN, ISSUER, or VERIFIER
    university_id BIGINT,            -- Links Issuer/Admin to institution
    is_mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (university_id) REFERENCES universities(university_id) ON DELETE SET NULL
);
```

#### Dynamic Credential Tables (Per-University)

Each university has its own credential table created dynamically based on the university's `short_code`.

##### Example: credentials_GTU (Global Tech University)
```sql
CREATE TABLE credentials_GTU (
    credential_id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL,          -- FK to the central students table
    blockchain_hash CHAR(64) NOT NULL UNIQUE, -- The SHA-256 integrity proof
    official_reg_id VARCHAR(100) NOT NULL,  -- Official ID assigned by this college
    credential_data JSONB NOT NULL,       -- Full PII (Official Name, Degree, etc.)
    issue_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ISSUED', -- ISSUED or REVOKED
    blockchain_tx_hash CHAR(66) NOT NULL, -- Immutable transaction hash
    revoked_tx_hash CHAR(66),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE RESTRICT
);

-- Index for fast verification lookups
CREATE INDEX idx_credentials_GTU_hash ON credentials_GTU (blockchain_hash);
```

#### Workflow & Audit Tables

##### Share Links Table
```sql
CREATE TABLE share_links (
    link_id BIGSERIAL PRIMARY KEY,
    blockchain_hash CHAR(64) NOT NULL UNIQUE, -- Links the token to the specific hash
    unique_token CHAR(32) NOT NULL UNIQUE,   -- The short, shareable token in the URL
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
```

##### Verifications Table
```sql
CREATE TABLE verifications (
    verification_id BIGSERIAL PRIMARY KEY,
    blockchain_hash CHAR(64) NOT NULL,
    verifier_user_id BIGINT,
    verification_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_valid_on_chain BOOLEAN NOT NULL,
    ip_address INET NOT NULL,
    FOREIGN KEY (verifier_user_id) REFERENCES users_operational(user_id) ON DELETE SET NULL
);

-- Index for fast audit/reporting on verification attempts
CREATE INDEX idx_verifications_hash ON verifications (blockchain_hash);
```

##### Audit Logs Table
```sql
CREATE TABLE audit_logs (
    log_id BIGSERIAL PRIMARY KEY,
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    user_id BIGINT,                      -- User who performed the action (NULL for system events)
    action_type VARCHAR(100) NOT NULL,   -- e.g., 'LOGIN_SUCCESS', 'CREDENTIAL_REVOKED'
    details JSONB NOT NULL,              -- Contextual data for the action
    ip_address INET,
    FOREIGN KEY (user_id) REFERENCES users_operational(user_id) ON DELETE SET NULL
);

-- Index for efficient chronological lookup
CREATE INDEX idx_audit_logs_time ON audit_logs (timestamp);
```

### Java Entity Models

```java
@Entity
@Table(name = "universities")
public class University {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long universityId;
    
    @Column(unique = true, nullable = false)
    private String shortCode;
    
    @Column(unique = true, nullable = false)
    private String name;
    
    private String country;
    private String address;
    
    @Column(unique = true, nullable = false, length = 42)
    private String issuerWalletAddress;
    
    @CreationTimestamp
    private Instant createdAt;
}

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    
    @Column(unique = true, nullable = false, length = 42)
    private String walletAddress;
    
    @Column(nullable = false)
    private String displayName;
    
    @Column(unique = true, nullable = false)
    private String primaryEmail;
    
    private String phoneNo;
    
    @CreationTimestamp
    private Instant createdAt;
}

@Entity
@Table(name = "student_credentials")
public class StudentCredential {
    @Id
    private Long studentId;
    
    @OneToOne
    @MapsId
    @JoinColumn(name = "student_id")
    private Student student;
    
    @Column(unique = true, nullable = false)
    private String loginEmail;
    
    @Column(nullable = false, length = 60)
    private String passwordHash;
    
    @Column(nullable = false)
    private Boolean isActive = true;
}

@Entity
@Table(name = "users_operational")
public class OperationalUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false, length = 60)
    private String passwordHash;
    
    @Enumerated(EnumType.STRING)
    private UserRole role; // ADMIN, ISSUER, VERIFIER
    
    @ManyToOne
    @JoinColumn(name = "university_id")
    private University university;
    
    @Column(nullable = false)
    private Boolean isMfaEnabled = false;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @CreationTimestamp
    private Instant createdAt;
}

// Dynamic credential entity - table name determined at runtime
@Entity
public class Credential {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long credentialId;
    
    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;
    
    @Column(unique = true, nullable = false, length = 64)
    private String blockchainHash;
    
    @Column(nullable = false)
    private String officialRegId;
    
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private CredentialData credentialData;
    
    @Column(nullable = false)
    private LocalDate issueDate;
    
    @Enumerated(EnumType.STRING)
    private CredentialStatus status = CredentialStatus.ISSUED;
    
    @Column(nullable = false, length = 66)
    private String blockchainTxHash;
    
    @Column(length = 66)
    private String revokedTxHash;
    
    @CreationTimestamp
    private Instant createdAt;
}

@Entity
@Table(name = "share_links")
public class ShareLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long linkId;
    
    @Column(unique = true, nullable = false, length = 64)
    private String blockchainHash;
    
    @Column(unique = true, nullable = false, length = 32)
    private String uniqueToken;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    private Instant expiresAt;
    
    @CreationTimestamp
    private Instant createdAt;
}

@Embeddable
public class CredentialData {
    private String studentName;
    private String studentID;
    private String degreeProgram;
    private String specialization;
    private LocalDate dateOfGraduation;
    private UniversityInfo issuingUniversity;
    private BigDecimal cumulativeGPA;
    private List<String> majorCourses;
    private String uniqueCredentialID;
}

public enum UserRole {
    ADMIN, ISSUER, VERIFIER
}

public enum CredentialStatus {
    ISSUED, REVOKED
}
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Based on the prework analysis, the following properties have been identified as testable through property-based testing:

### Property 1: User Registration Consistency
*For any* valid email and password combination, user registration should create exactly one account and send confirmation
**Validates: Requirements 1.1**

### Property 2: Role-Based Authentication
*For any* registered user with valid credentials, authentication should redirect them to their role-specific dashboard
**Validates: Requirements 1.2**

### Property 3: Admin MFA Enforcement
*For any* admin user, login attempts without valid MFA should fail, and login attempts with valid MFA should succeed
**Validates: Requirements 1.3**

### Property 4: Access Control Enforcement
*For any* user and protected resource, access should be granted only if the user's role has appropriate permissions
**Validates: Requirements 1.4**

### Property 5: Session Invalidation
*For any* authenticated user, logout should invalidate their session and prevent further authenticated requests
**Validates: Requirements 1.5**

### Property 6: Wallet Connection Persistence
*For any* student and wallet address, connecting the wallet should link it to their profile and persist across sessions
**Validates: Requirements 2.1, 2.5**

### Property 7: Credential Dashboard Completeness
*For any* student with credentials, their dashboard should display all credentials linked to their wallet address
**Validates: Requirements 2.2**

### Property 8: Credential Detail Retrieval
*For any* valid credential, selecting it should retrieve and display complete off-chain credential data
**Validates: Requirements 2.3**

### Property 9: Share Link Uniqueness
*For any* credential, generating shareable links should produce unique URLs that enable third-party verification
**Validates: Requirements 2.4**

### Property 10: Credential Issuance Integrity
*For any* valid credential data submitted by an issuer, the system should generate a consistent hash and initiate blockchain transaction
**Validates: Requirements 3.1**

### Property 11: Batch Processing Completeness
*For any* structured file with multiple credentials, batch processing should handle each credential and record all on blockchain
**Validates: Requirements 3.2**

### Property 12: Issuance Notification
*For any* successfully issued credential, the respective student should receive automatic notification
**Validates: Requirements 3.3**

### Property 13: Revocation Effectiveness
*For any* issued credential, revocation by the original issuer should mark it as invalid on blockchain
**Validates: Requirements 3.4**

### Property 14: Multi-Tenancy Isolation
*For any* issuer, they should only be able to manage credentials for their own institution
**Validates: Requirements 3.5**

### Property 15: Verification Process Initiation
*For any* credential hash or shareable link provided by a verifier, the system should initiate the verification process
**Validates: Requirements 4.1**

### Property 16: Blockchain Verification Status
*For any* credential hash queried on blockchain, the system should return accurate verification status (Verified, Not Verified, or Revoked)
**Validates: Requirements 4.2**

### Property 17: Verified Credential Data Retrieval
*For any* credential that passes blockchain verification, the system should retrieve and display corresponding off-chain data
**Validates: Requirements 4.3**

### Property 18: Invalid Credential Privacy Protection
*For any* revoked or invalid credential, verification should display appropriate status without revealing credential details
**Validates: Requirements 4.4**

### Property 19: Smart Contract Issuance Immutability
*For any* unique credential hash and valid addresses, calling issueCredential should create an immutable blockchain record
**Validates: Requirements 5.2**

### Property 20: Smart Contract Revocation Authority
*For any* issued credential, only the original issuer should be able to successfully revoke it on the smart contract
**Validates: Requirements 5.3**

### Property 21: Smart Contract Validity Query
*For any* credential hash, the isCredentialValid function should return accurate validity status without gas fees
**Validates: Requirements 5.4**

### Property 22: Smart Contract Duplicate Prevention
*For any* credential hash, attempting to issue it twice should fail on the second attempt
**Validates: Requirements 5.5**

### Property 23: Hash Consistency
*For any* identical credential data, the system should generate the same SHA-256 hash consistently
**Validates: Requirements 6.1**

### Property 24: Off-Chain Data Storage
*For any* credential data, it should be stored completely as JSONB in the private database and be retrievable
**Validates: Requirements 6.2**

### Property 25: Backup Data Integrity
*For any* stored credential document, a secure backup should exist and be accessible for data recovery
**Validates: Requirements 6.3**

### Property 26: Blockchain Privacy Protection
*For any* blockchain transaction, only cryptographic hashes should be stored, never raw PII
**Validates: Requirements 6.4**

### Property 27: Hash Sensitivity
*For any* credential data with minimal changes, the system should produce a completely different hash
**Validates: Requirements 6.5**

### Property 28: Comprehensive Audit Logging
*For any* significant user action, it should be logged with complete details including user, action, timestamp, and status
**Validates: Requirements 7.1, 7.2**

### Property 29: Audit Log Immutability
*For any* audit log entry, it should remain unmodifiable for at least 6 months after creation
**Validates: Requirements 7.3, 7.5**

### Property 30: Audit Log Access Control
*For any* admin accessing audit logs, they should see chronological activity records with appropriate access controls
**Validates: Requirements 7.4**

### Property 31: Password Security
*For any* user password, it should be stored using BCrypt with minimum 10 rounds and never be retrievable in plaintext
**Validates: Requirements 8.5**

### Property 32: JSON Parsing Correctness
*For any* valid JSON credential data, the parser should successfully convert it to Credential objects
**Validates: Requirements 9.1**

### Property 33: Parse Error Handling
*For any* invalid JSON credential data, the parser should return descriptive error messages without crashing
**Validates: Requirements 9.2**

### Property 34: JSON Serialization
*For any* Credential object, the pretty printer should format it into valid JSON
**Validates: Requirements 9.3**

### Property 35: Serialization Round-Trip
*For any* valid Credential object, parsing then printing then parsing should produce an equivalent object
**Validates: Requirements 9.4**

## Error Handling

### Authentication Errors
- **Invalid Credentials**: Return 401 Unauthorized with clear error message
- **Account Locked**: Return 423 Locked after multiple failed attempts
- **MFA Failure**: Return 401 with MFA-specific error for admin users
- **Session Expired**: Return 401 and redirect to login page

### Credential Operation Errors
- **Blockchain Transaction Failure**: Retry mechanism with exponential backoff, rollback off-chain changes
- **Insufficient Gas**: Clear error message with gas estimation
- **Duplicate Hash**: Return 409 Conflict with descriptive message
- **Unauthorized Revocation**: Return 403 Forbidden for non-issuer revocation attempts

### Data Validation Errors
- **Invalid JSON**: Return 400 Bad Request with specific parsing error details
- **Missing Required Fields**: Return 400 with field-specific validation messages
- **Invalid Hash Format**: Return 400 with hash format requirements
- **File Upload Errors**: Return 413 for oversized files, 415 for unsupported formats

### System Errors
- **Database Connection**: Implement connection pooling and retry logic
- **Blockchain Network Issues**: Graceful degradation with cached responses where appropriate
- **External Service Failures**: Circuit breaker pattern for third-party integrations

### Error Response Format
```json
{
  "error": {
    "code": "CREDENTIAL_NOT_FOUND",
    "message": "The specified credential hash was not found",
    "details": {
      "hash": "abc123...",
      "timestamp": "2025-01-08T10:30:00Z"
    }
  }
}
```

## Testing Strategy

### Dual Testing Approach

The system will employ both unit testing and property-based testing to ensure comprehensive coverage:

**Unit Tests**: Verify specific examples, edge cases, and error conditions
- Focus on integration points between components
- Test specific business logic scenarios
- Validate error handling paths
- Test security controls and access restrictions

**Property Tests**: Verify universal properties across all inputs
- Test correctness properties identified in this design
- Use randomized input generation for comprehensive coverage
- Validate system behavior under various conditions
- Ensure data integrity and consistency

### Property-Based Testing Configuration

**Framework**: Use QuickCheck for Java (or similar property-based testing library)
**Test Configuration**: Minimum 100 iterations per property test
**Test Tagging**: Each property test must reference its design document property using the format:
```java
// Feature: academic-credential-verification, Property 35: Serialization Round-Trip
@Property
void credentialSerializationRoundTrip(@ForAll CredentialData data) {
    // Test implementation
}
```

### Testing Layers

#### 1. Unit Testing
- **Controllers**: Test request/response handling, validation, error cases
- **Services**: Test business logic, data transformations, external integrations
- **Repositories**: Test data access patterns, query correctness
- **Smart Contracts**: Test contract functions with various inputs and states

#### 2. Integration Testing
- **API Integration**: Test complete request flows from controller to database
- **Blockchain Integration**: Test Web3j integration with test blockchain
- **Database Integration**: Test JPA mappings and complex queries
- **Security Integration**: Test authentication and authorization flows

#### 3. Property-Based Testing
- **Data Integrity**: Test hash consistency, serialization round-trips
- **Business Rules**: Test credential issuance, verification, revocation properties
- **Security Properties**: Test access control, audit logging, privacy protection
- **System Invariants**: Test multi-tenancy isolation, session management

#### 4. End-to-End Testing
- **User Journeys**: Test complete workflows from UI to blockchain
- **Cross-Role Interactions**: Test issuer-student-verifier workflows
- **Error Scenarios**: Test system behavior under failure conditions

### Test Data Management

**Test Blockchain**: Use Ganache or Hardhat for local blockchain testing
**Test Database**: Use TestContainers for isolated PostgreSQL instances
**Mock External Services**: Mock MetaMask interactions and external APIs
**Test Data Generation**: Use property-based testing generators for realistic test data

### Performance Testing

**Load Testing**: Verify system performance under concurrent user load
**Blockchain Performance**: Test transaction throughput and confirmation times
**Database Performance**: Test query performance with large datasets
**API Response Times**: Validate response time requirements from NFRs

### Security Testing

**Vulnerability Scanning**: Automated OWASP Top 10 vulnerability detection
**Penetration Testing**: Manual security testing of authentication and authorization
**Smart Contract Auditing**: Security review of Solidity contracts
**Data Privacy Testing**: Verify PII protection and GDPR compliance