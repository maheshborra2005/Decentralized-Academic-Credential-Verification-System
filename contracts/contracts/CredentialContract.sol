// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

/**
 * @title CredentialContract
 * @dev Smart contract for managing academic credentials on blockchain
 * Stores only cryptographic hashes and metadata, never PII
 */
contract CredentialContract {
    
    struct CredentialRecord {
        address issuer;           // University's wallet address that issued the credential
        address owner;            // Student's wallet address who owns the credential
        string credentialHash;    // SHA-256 hash of the credential data
        bool isRevoked;          // Revocation status
        uint256 issueDate;       // Timestamp when credential was issued
    }
    
    // Mapping from credential hash to credential record
    mapping(string => CredentialRecord) public credentials;
    
    // Mapping to track authorized issuers (universities)
    mapping(address => bool) public authorizedIssuers;
    
    // Contract owner (admin)
    address public owner;
    
    // Events
    event CredentialIssued(
        string indexed credentialHash,
        address indexed issuer,
        address indexed owner,
        uint256 issueDate
    );
    
    event CredentialRevoked(
        string indexed credentialHash,
        address indexed issuer,
        uint256 revokeDate
    );
    
    event IssuerAuthorized(address indexed issuer, address indexed authorizer);
    event IssuerDeauthorized(address indexed issuer, address indexed authorizer);
    
    // Modifiers
    modifier onlyOwner() {
        require(msg.sender == owner, "Only contract owner can perform this action");
        _;
    }
    
    modifier onlyAuthorizedIssuer() {
        require(authorizedIssuers[msg.sender], "Only authorized issuers can perform this action");
        _;
    }
    
    modifier credentialExists(string memory hash) {
        require(bytes(credentials[hash].credentialHash).length > 0, "Credential does not exist");
        _;
    }
    
    modifier credentialNotExists(string memory hash) {
        require(bytes(credentials[hash].credentialHash).length == 0, "Credential already exists");
        _;
    }
    
    constructor() {
        owner = msg.sender;
        authorizedIssuers[msg.sender] = true; // Contract deployer is initially authorized
    }
    
    /**
     * @dev Authorize a new issuer (university)
     * @param issuer Address of the issuer to authorize
     */
    function authorizeIssuer(address issuer) external onlyOwner {
        require(issuer != address(0), "Invalid issuer address");
        require(!authorizedIssuers[issuer], "Issuer already authorized");
        
        authorizedIssuers[issuer] = true;
        emit IssuerAuthorized(issuer, msg.sender);
    }
    
    /**
     * @dev Deauthorize an existing issuer
     * @param issuer Address of the issuer to deauthorize
     */
    function deauthorizeIssuer(address issuer) external onlyOwner {
        require(authorizedIssuers[issuer], "Issuer not authorized");
        
        authorizedIssuers[issuer] = false;
        emit IssuerDeauthorized(issuer, msg.sender);
    }
    
    /**
     * @dev Issue a new credential
     * @param hash SHA-256 hash of the credential data
     * @param credentialOwner Address of the student who owns the credential
     */
    function issueCredential(
        string memory hash,
        address credentialOwner
    ) external onlyAuthorizedIssuer credentialNotExists(hash) {
        require(bytes(hash).length == 64, "Invalid hash length - must be 64 characters (SHA-256)");
        require(credentialOwner != address(0), "Invalid owner address");
        
        credentials[hash] = CredentialRecord({
            issuer: msg.sender,
            owner: credentialOwner,
            credentialHash: hash,
            isRevoked: false,
            issueDate: block.timestamp
        });
        
        emit CredentialIssued(hash, msg.sender, credentialOwner, block.timestamp);
    }
    
    /**
     * @dev Revoke an existing credential
     * @param hash SHA-256 hash of the credential to revoke
     */
    function revokeCredential(
        string memory hash
    ) external credentialExists(hash) {
        CredentialRecord storage credential = credentials[hash];
        require(msg.sender == credential.issuer, "Only the original issuer can revoke this credential");
        require(!credential.isRevoked, "Credential is already revoked");
        
        credential.isRevoked = true;
        emit CredentialRevoked(hash, msg.sender, block.timestamp);
    }
    
    /**
     * @dev Check if a credential is valid (exists and not revoked)
     * @param hash SHA-256 hash of the credential to check
     * @return bool True if credential is valid, false otherwise
     */
    function isCredentialValid(string memory hash) external view returns (bool) {
        CredentialRecord memory credential = credentials[hash];
        return bytes(credential.credentialHash).length > 0 && !credential.isRevoked;
    }
    
    /**
     * @dev Get complete credential record
     * @param hash SHA-256 hash of the credential
     * @return CredentialRecord The complete credential record
     */
    function getCredentialRecord(string memory hash) external view returns (CredentialRecord memory) {
        require(bytes(credentials[hash].credentialHash).length > 0, "Credential does not exist");
        return credentials[hash];
    }
    
    /**
     * @dev Check if an address is an authorized issuer
     * @param issuer Address to check
     * @return bool True if authorized, false otherwise
     */
    function isAuthorizedIssuer(address issuer) external view returns (bool) {
        return authorizedIssuers[issuer];
    }
    
    /**
     * @dev Get credential issuer address
     * @param hash SHA-256 hash of the credential
     * @return address The issuer's address
     */
    function getCredentialIssuer(string memory hash) external view credentialExists(hash) returns (address) {
        return credentials[hash].issuer;
    }
    
    /**
     * @dev Get credential owner address
     * @param hash SHA-256 hash of the credential
     * @return address The owner's address
     */
    function getCredentialOwner(string memory hash) external view credentialExists(hash) returns (address) {
        return credentials[hash].owner;
    }
    
    /**
     * @dev Check if credential is revoked
     * @param hash SHA-256 hash of the credential
     * @return bool True if revoked, false otherwise
     */
    function isCredentialRevoked(string memory hash) external view credentialExists(hash) returns (bool) {
        return credentials[hash].isRevoked;
    }
}