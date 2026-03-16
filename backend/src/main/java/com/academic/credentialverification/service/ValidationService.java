package com.academic.credentialverification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Service for input validation and sanitization following OWASP guidelines
 * Prevents injection attacks and ensures data integrity
 */
@Service
public class ValidationService {

    private static final Logger logger = LoggerFactory.getLogger(ValidationService.class);

    // Regex patterns for validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    private static final Pattern WALLET_ADDRESS_PATTERN = Pattern.compile(
        "^0x[a-fA-F0-9]{40}$"
    );
    
    private static final Pattern HASH_PATTERN = Pattern.compile(
        "^[a-fA-F0-9]{64}$"
    );
    
    private static final Pattern TX_HASH_PATTERN = Pattern.compile(
        "^0x[a-fA-F0-9]{64}$"
    );
    
    private static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9\\s\\-_.]+$"
    );
    
    private static final Pattern SAFE_TEXT_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9\\s\\-_.,()&]+$"
    );

    // Dangerous characters that should be escaped or rejected
    private static final Pattern DANGEROUS_CHARS = Pattern.compile(
        "[<>\"'%;()&+]"
    );

    /**
     * Validate email address format
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String trimmed = email.trim();
        return trimmed.length() <= 255 && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Validate Ethereum wallet address format
     */
    public boolean isValidWalletAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return false;
        }
        
        return WALLET_ADDRESS_PATTERN.matcher(address.trim()).matches();
    }

    /**
     * Validate SHA-256 hash format
     */
    public boolean isValidHash(String hash) {
        if (hash == null || hash.trim().isEmpty()) {
            return false;
        }
        
        return HASH_PATTERN.matcher(hash.trim()).matches();
    }

    /**
     * Validate Ethereum transaction hash format
     */
    public boolean isValidTransactionHash(String txHash) {
        if (txHash == null || txHash.trim().isEmpty()) {
            return false;
        }
        
        return TX_HASH_PATTERN.matcher(txHash.trim()).matches();
    }

    /**
     * Validate password strength
     */
    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        // Check for at least one uppercase, lowercase, digit, and special character
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> "!@#$%^&*()_+-=[]{}|;:,.<>?".indexOf(ch) >= 0);
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    /**
     * Validate alphanumeric text (for IDs, codes, etc.)
     */
    public boolean isValidAlphanumeric(String text, int maxLength) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        
        String trimmed = text.trim();
        return trimmed.length() <= maxLength && ALPHANUMERIC_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Validate safe text input (for names, descriptions, etc.)
     */
    public boolean isValidSafeText(String text, int maxLength) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        
        String trimmed = text.trim();
        return trimmed.length() <= maxLength && SAFE_TEXT_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Sanitize text input by removing dangerous characters
     */
    public String sanitizeText(String input) {
        if (input == null) {
            return null;
        }
        
        // Remove dangerous characters
        String sanitized = DANGEROUS_CHARS.matcher(input).replaceAll("");
        
        // Trim whitespace
        sanitized = sanitized.trim();
        
        // Log if sanitization occurred
        if (!input.equals(sanitized)) {
            logger.warn("Input sanitized: original length {}, sanitized length {}", 
                       input.length(), sanitized.length());
        }
        
        return sanitized;
    }

    /**
     * Validate and sanitize email input
     */
    public String validateAndSanitizeEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email cannot be null");
        }
        
        String sanitized = email.trim().toLowerCase();
        
        if (!isValidEmail(sanitized)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        return sanitized;
    }

    /**
     * Validate and sanitize wallet address
     */
    public String validateAndSanitizeWalletAddress(String address) {
        if (address == null) {
            throw new IllegalArgumentException("Wallet address cannot be null");
        }
        
        String sanitized = address.trim();
        
        if (!isValidWalletAddress(sanitized)) {
            throw new IllegalArgumentException("Invalid wallet address format");
        }
        
        return sanitized;
    }

    /**
     * Validate and sanitize hash
     */
    public String validateAndSanitizeHash(String hash) {
        if (hash == null) {
            throw new IllegalArgumentException("Hash cannot be null");
        }
        
        String sanitized = hash.trim().toLowerCase();
        
        if (!isValidHash(sanitized)) {
            throw new IllegalArgumentException("Invalid hash format");
        }
        
        return sanitized;
    }

    /**
     * Validate and sanitize transaction hash
     */
    public String validateAndSanitizeTransactionHash(String txHash) {
        if (txHash == null) {
            throw new IllegalArgumentException("Transaction hash cannot be null");
        }
        
        String sanitized = txHash.trim().toLowerCase();
        
        if (!isValidTransactionHash(sanitized)) {
            throw new IllegalArgumentException("Invalid transaction hash format");
        }
        
        return sanitized;
    }

    /**
     * Validate and sanitize name input
     */
    public String validateAndSanitizeName(String name, int maxLength) {
        if (name == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        
        String sanitized = sanitizeText(name);
        
        if (sanitized.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        
        if (sanitized.length() > maxLength) {
            throw new IllegalArgumentException("Name exceeds maximum length of " + maxLength);
        }
        
        if (!isValidSafeText(sanitized, maxLength)) {
            throw new IllegalArgumentException("Name contains invalid characters");
        }
        
        return sanitized;
    }

    /**
     * Validate and sanitize ID input
     */
    public String validateAndSanitizeId(String id, int maxLength) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        
        String sanitized = sanitizeText(id);
        
        if (sanitized.isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty");
        }
        
        if (sanitized.length() > maxLength) {
            throw new IllegalArgumentException("ID exceeds maximum length of " + maxLength);
        }
        
        if (!isValidAlphanumeric(sanitized, maxLength)) {
            throw new IllegalArgumentException("ID contains invalid characters");
        }
        
        return sanitized;
    }

    /**
     * Check if input contains potential SQL injection patterns
     */
    public boolean containsSqlInjectionPatterns(String input) {
        if (input == null) {
            return false;
        }
        
        String lowerInput = input.toLowerCase();
        
        // Common SQL injection patterns
        String[] sqlPatterns = {
            "union", "select", "insert", "update", "delete", "drop", "create", "alter",
            "exec", "execute", "sp_", "xp_", "--", "/*", "*/", "@@", "char(",
            "nchar(", "varchar(", "nvarchar(", "alter(", "begin(", "cast(",
            "convert(", "cursor(", "declare(", "end(", "exec(", "fetch(",
            "kill(", "open(", "sys", "sysobjects", "syscolumns", "table_name",
            "column_name", "information_schema"
        };
        
        for (String pattern : sqlPatterns) {
            if (lowerInput.contains(pattern)) {
                logger.warn("Potential SQL injection detected: {}", pattern);
                return true;
            }
        }
        
        return false;
    }

    /**
     * Check if input contains potential XSS patterns
     */
    public boolean containsXssPatterns(String input) {
        if (input == null) {
            return false;
        }
        
        String lowerInput = input.toLowerCase();
        
        // Common XSS patterns
        String[] xssPatterns = {
            "<script", "</script>", "javascript:", "onload=", "onerror=", "onclick=",
            "onmouseover=", "onfocus=", "onblur=", "onchange=", "onsubmit=",
            "alert(", "confirm(", "prompt(", "document.cookie", "document.write",
            "eval(", "expression(", "vbscript:", "data:", "base64"
        };
        
        for (String pattern : xssPatterns) {
            if (lowerInput.contains(pattern)) {
                logger.warn("Potential XSS detected: {}", pattern);
                return true;
            }
        }
        
        return false;
    }

    /**
     * Comprehensive security validation for user input
     */
    public void validateUserInput(String input, String fieldName) {
        if (input == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
        
        if (containsSqlInjectionPatterns(input)) {
            throw new IllegalArgumentException(fieldName + " contains potentially dangerous SQL patterns");
        }
        
        if (containsXssPatterns(input)) {
            throw new IllegalArgumentException(fieldName + " contains potentially dangerous script patterns");
        }
    }
}