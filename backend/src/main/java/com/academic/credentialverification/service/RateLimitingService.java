package com.academic.credentialverification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service for rate limiting API requests to prevent abuse
 * Implements sliding window rate limiting per IP address and user
 */
@Service
public class RateLimitingService {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingService.class);

    // Rate limit configurations - Relaxed for development
    private static final int MAX_REQUESTS_PER_MINUTE = 1000;
    private static final int MAX_LOGIN_ATTEMPTS_PER_HOUR = 100;
    private static final int MAX_VERIFICATION_REQUESTS_PER_MINUTE = 200;
    
    // Storage for rate limiting data
    private final ConcurrentHashMap<String, RateLimitData> requestCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, RateLimitData> loginAttempts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, RateLimitData> verificationRequests = new ConcurrentHashMap<>();

    /**
     * Check if general API request is allowed for the given identifier
     * @param identifier IP address or user ID
     * @return true if request is allowed, false if rate limit exceeded
     */
    public boolean isRequestAllowed(String identifier) {
        return checkRateLimit(identifier, requestCounts, MAX_REQUESTS_PER_MINUTE, 1);
    }

    /**
     * Check if login attempt is allowed for the given identifier
     * @param identifier IP address or email
     * @return true if login attempt is allowed, false if rate limit exceeded
     */
    public boolean isLoginAttemptAllowed(String identifier) {
        return checkRateLimit(identifier, loginAttempts, MAX_LOGIN_ATTEMPTS_PER_HOUR, 60);
    }

    /**
     * Check if verification request is allowed for the given identifier
     * @param identifier IP address
     * @return true if verification request is allowed, false if rate limit exceeded
     */
    public boolean isVerificationRequestAllowed(String identifier) {
        return checkRateLimit(identifier, verificationRequests, MAX_VERIFICATION_REQUESTS_PER_MINUTE, 1);
    }

    /**
     * Record a failed login attempt
     * @param identifier IP address or email
     */
    public void recordFailedLoginAttempt(String identifier) {
        recordRequest(identifier, loginAttempts, 60);
        logger.warn("Failed login attempt recorded for: {}", identifier);
    }

    /**
     * Record a successful login (resets failed attempts)
     * @param identifier IP address or email
     */
    public void recordSuccessfulLogin(String identifier) {
        loginAttempts.remove(identifier);
        logger.info("Successful login recorded for: {}", identifier);
    }

    /**
     * Get remaining requests for the given identifier
     * @param identifier IP address or user ID
     * @return number of remaining requests
     */
    public int getRemainingRequests(String identifier) {
        RateLimitData data = requestCounts.get(identifier);
        if (data == null || isWindowExpired(data, 1)) {
            return MAX_REQUESTS_PER_MINUTE;
        }
        return Math.max(0, MAX_REQUESTS_PER_MINUTE - data.getCount());
    }

    /**
     * Get remaining login attempts for the given identifier
     * @param identifier IP address or email
     * @return number of remaining login attempts
     */
    public int getRemainingLoginAttempts(String identifier) {
        RateLimitData data = loginAttempts.get(identifier);
        if (data == null || isWindowExpired(data, 60)) {
            return MAX_LOGIN_ATTEMPTS_PER_HOUR;
        }
        return Math.max(0, MAX_LOGIN_ATTEMPTS_PER_HOUR - data.getCount());
    }

    /**
     * Check if identifier is currently blocked due to rate limiting
     * @param identifier IP address or user ID
     * @return true if blocked, false otherwise
     */
    public boolean isBlocked(String identifier) {
        return !isRequestAllowed(identifier) || !isLoginAttemptAllowed(identifier);
    }

    /**
     * Clear rate limiting data for the given identifier
     * @param identifier IP address or user ID
     */
    public void clearRateLimit(String identifier) {
        requestCounts.remove(identifier);
        loginAttempts.remove(identifier);
        verificationRequests.remove(identifier);
        logger.info("Rate limit data cleared for: {}", identifier);
    }

    /**
     * Clean up expired rate limit data (should be called periodically)
     */
    public void cleanupExpiredData() {
        Instant now = Instant.now();
        
        // Clean up general requests (1 minute window)
        requestCounts.entrySet().removeIf(entry -> 
            now.isAfter(entry.getValue().getWindowStart().plus(1, ChronoUnit.MINUTES)));
        
        // Clean up login attempts (1 hour window)
        loginAttempts.entrySet().removeIf(entry -> 
            now.isAfter(entry.getValue().getWindowStart().plus(60, ChronoUnit.MINUTES)));
        
        // Clean up verification requests (1 minute window)
        verificationRequests.entrySet().removeIf(entry -> 
            now.isAfter(entry.getValue().getWindowStart().plus(1, ChronoUnit.MINUTES)));
        
        logger.debug("Cleaned up expired rate limit data");
    }

    /**
     * Generic rate limit checking method
     */
    private boolean checkRateLimit(String identifier, ConcurrentHashMap<String, RateLimitData> storage, 
                                 int maxRequests, int windowMinutes) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return false;
        }

        Instant now = Instant.now();
        RateLimitData data = storage.computeIfAbsent(identifier, k -> new RateLimitData(now));

        // Check if window has expired
        if (isWindowExpired(data, windowMinutes)) {
            data.reset(now);
        }

        // Check if limit exceeded
        if (data.getCount() >= maxRequests) {
            logger.warn("Rate limit exceeded for {}: {} requests in {} minutes", 
                       identifier, data.getCount(), windowMinutes);
            return false;
        }

        // Increment counter
        data.increment();
        return true;
    }

    /**
     * Record a request without checking limits
     */
    private void recordRequest(String identifier, ConcurrentHashMap<String, RateLimitData> storage, 
                             int windowMinutes) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return;
        }

        Instant now = Instant.now();
        RateLimitData data = storage.computeIfAbsent(identifier, k -> new RateLimitData(now));

        // Check if window has expired
        if (isWindowExpired(data, windowMinutes)) {
            data.reset(now);
        }

        // Increment counter
        data.increment();
    }

    /**
     * Check if the rate limit window has expired
     */
    private boolean isWindowExpired(RateLimitData data, int windowMinutes) {
        return Instant.now().isAfter(data.getWindowStart().plus(windowMinutes, ChronoUnit.MINUTES));
    }

    /**
     * Data class for storing rate limit information
     */
    private static class RateLimitData {
        private Instant windowStart;
        private final AtomicInteger count;

        public RateLimitData(Instant windowStart) {
            this.windowStart = windowStart;
            this.count = new AtomicInteger(0);
        }

        public Instant getWindowStart() {
            return windowStart;
        }

        public int getCount() {
            return count.get();
        }

        public void increment() {
            count.incrementAndGet();
        }

        public void reset(Instant newWindowStart) {
            this.windowStart = newWindowStart;
            this.count.set(0);
        }
    }
}