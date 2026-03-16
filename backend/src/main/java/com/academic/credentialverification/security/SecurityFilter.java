package com.academic.credentialverification.security;

import com.academic.credentialverification.service.RateLimitingService;
import com.academic.credentialverification.service.ValidationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Enumeration;

/**
 * Security filter that applies rate limiting and input validation
 * Runs before authentication to protect against abuse and injection attacks
 */
@Component
public class SecurityFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(SecurityFilter.class);

    private final RateLimitingService rateLimitingService;
    private final ValidationService validationService;

    @Autowired
    public SecurityFilter(RateLimitingService rateLimitingService, ValidationService validationService) {
        this.rateLimitingService = rateLimitingService;
        this.validationService = validationService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {

        String clientIp = getClientIpAddress(request);
        String requestUri = request.getRequestURI();
        String method = request.getMethod();

        // Skip security filter entirely for admin endpoints
        if (requestUri.startsWith("/api/admin/")) {
            logger.debug("Skipping security filter for admin endpoint: {}", requestUri);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Apply rate limiting
            if (!applyRateLimiting(request, response, clientIp, requestUri)) {
                return; // Request blocked due to rate limiting
            }

            // Validate request parameters and headers
            if (!validateRequestInputs(request, response)) {
                return; // Request blocked due to invalid input
            }

            // Add security headers to response
            addSecurityHeaders(response);

            // Continue with the filter chain
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            logger.error("Security filter error for request {} from {}", requestUri, clientIp, e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Security validation failed\"}");
        }
    }

    /**
     * Apply rate limiting based on request type and client IP
     */
    private boolean applyRateLimiting(HttpServletRequest request, HttpServletResponse response, 
                                    String clientIp, String requestUri) throws IOException {

        // Check general rate limiting
        if (!rateLimitingService.isRequestAllowed(clientIp)) {
            logger.warn("Rate limit exceeded for IP: {} on URI: {}", clientIp, requestUri);
            response.setStatus(429); // Too Many Requests
            response.setHeader("Retry-After", "60");
            response.getWriter().write("{\"error\":\"Rate limit exceeded. Please try again later.\"}");
            return false;
        }

        // Special rate limiting for login endpoints
        if ((requestUri.contains("/auth/") || requestUri.contains("/admin/")) && "POST".equals(request.getMethod()) && requestUri.contains("/login")) {
            if (!rateLimitingService.isLoginAttemptAllowed(clientIp)) {
                logger.warn("Login rate limit exceeded for IP: {}", clientIp);
                response.setStatus(429); // Too Many Requests
                response.setHeader("Retry-After", "3600");
                response.getWriter().write("{\"error\":\"Too many login attempts. Please try again later.\"}");
                return false;
            }
        }

        // Special rate limiting for verification endpoints
        if (requestUri.contains("/verify/")) {
            if (!rateLimitingService.isVerificationRequestAllowed(clientIp)) {
                logger.warn("Verification rate limit exceeded for IP: {}", clientIp);
                response.setStatus(429); // Too Many Requests
                response.setHeader("Retry-After", "60");
                response.getWriter().write("{\"error\":\"Too many verification requests. Please try again later.\"}");
                return false;
            }
        }

        return true;
    }

    /**
     * Validate request parameters and headers for security threats
     */
    private boolean validateRequestInputs(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {

        String requestUri = request.getRequestURI();
        
        // Skip parameter validation for verification endpoints as they handle blockchain data
        if (requestUri.startsWith("/api/verify/") || requestUri.startsWith("/verify/")) {
            logger.debug("Skipping parameter validation for verification endpoint: {}", requestUri);
            return true;
        }
        
        // Skip parameter validation for admin login endpoints as they handle wallet addresses
        if (requestUri.startsWith("/api/admin/") && requestUri.contains("/login")) {
            logger.debug("Skipping parameter validation for admin login endpoint: {}", requestUri);
            return true;
        }
        
        // Skip parameter validation for admin test endpoints
        if (requestUri.startsWith("/api/admin-test/")) {
            logger.debug("Skipping parameter validation for admin test endpoint: {}", requestUri);
            return true;
        }

        // Validate query parameters for other endpoints
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String[] paramValues = request.getParameterValues(paramName);
            
            for (String paramValue : paramValues) {
                try {
                    // Special handling for blockchain-related parameters
                    if (isBlockchainParameter(paramName, paramValue)) {
                        validateBlockchainParameter(paramName, paramValue);
                    } else {
                        validationService.validateUserInput(paramValue, "Parameter " + paramName);
                    }
                } catch (IllegalArgumentException e) {
                    logger.warn("Invalid parameter detected: {} = {} from IP: {}", 
                               paramName, paramValue, getClientIpAddress(request));
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().write("{\"error\":\"Invalid input detected: " + e.getMessage() + "\"}");
                    return false;
                }
            }
        }

        // Validate critical headers
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null) {
            try {
                validationService.validateUserInput(userAgent, "User-Agent");
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid User-Agent detected from IP: {}", getClientIpAddress(request));
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"error\":\"Invalid User-Agent header\"}");
                return false;
            }
        }

        // Check for suspicious headers
        String referer = request.getHeader("Referer");
        if (referer != null && (referer.contains("<script") || referer.contains("javascript:"))) {
            logger.warn("Suspicious Referer header detected from IP: {}", getClientIpAddress(request));
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\":\"Invalid Referer header\"}");
            return false;
        }

        return true;
    }
    
    /**
     * Check if a parameter is blockchain-related (transaction hash, wallet address, etc.)
     */
    private boolean isBlockchainParameter(String paramName, String paramValue) {
        if (paramName == null || paramValue == null) {
            return false;
        }
        
        String lowerParamName = paramName.toLowerCase();
        
        // Check parameter names that indicate blockchain data
        if (lowerParamName.contains("hash") || 
            lowerParamName.contains("address") || 
            lowerParamName.contains("wallet") ||
            lowerParamName.equals("txhash") ||
            lowerParamName.equals("tx")) {
            return true;
        }
        
        // Check parameter values that look like blockchain data
        if (paramValue.startsWith("0x") && paramValue.length() >= 42) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Validate blockchain-specific parameters using appropriate validation rules
     */
    private void validateBlockchainParameter(String paramName, String paramValue) {
        if (paramValue == null || paramValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Blockchain parameter " + paramName + " cannot be empty");
        }
        
        String trimmed = paramValue.trim();
        
        // Validate transaction hash format
        if (paramName.toLowerCase().contains("hash") || paramName.toLowerCase().contains("tx")) {
            if (!validationService.isValidTransactionHash(trimmed) && !validationService.isValidHash(trimmed.replace("0x", ""))) {
                throw new IllegalArgumentException("Invalid blockchain hash format for parameter " + paramName);
            }
        }
        
        // Validate wallet address format
        if (paramName.toLowerCase().contains("address") || paramName.toLowerCase().contains("wallet")) {
            if (!validationService.isValidWalletAddress(trimmed)) {
                throw new IllegalArgumentException("Invalid wallet address format for parameter " + paramName);
            }
        }
        
        // Check for basic injection patterns even in blockchain data
        if (validationService.containsSqlInjectionPatterns(trimmed) || 
            validationService.containsXssPatterns(trimmed)) {
            throw new IllegalArgumentException("Blockchain parameter " + paramName + " contains suspicious patterns");
        }
    }

    /**
     * Add security headers to the response
     */
    private void addSecurityHeaders(HttpServletResponse response) {
        // Prevent caching of sensitive responses
        if (!response.containsHeader("Cache-Control")) {
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Expires", "0");
        }

        // Add security headers if not already present
        if (!response.containsHeader("X-Content-Type-Options")) {
            response.setHeader("X-Content-Type-Options", "nosniff");
        }
        
        if (!response.containsHeader("X-Frame-Options")) {
            response.setHeader("X-Frame-Options", "DENY");
        }
        
        if (!response.containsHeader("X-XSS-Protection")) {
            response.setHeader("X-XSS-Protection", "1; mode=block");
        }
    }

    /**
     * Extract client IP address from request, considering proxy headers
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    /**
     * Skip security filter for certain paths (like health checks)
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        // Skip filter for health check endpoints
        return path.startsWith("/api/health") || 
               path.startsWith("/actuator") ||
               path.equals("/api/") ||
               path.equals("/");
    }
}