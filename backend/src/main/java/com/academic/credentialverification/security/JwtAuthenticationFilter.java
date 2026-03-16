package com.academic.credentialverification.security;

import com.academic.credentialverification.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT Authentication Filter for processing JWT tokens in requests
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final JwtService jwtService;

    @Autowired
    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        logger.debug("Processing request: {} {}", request.getMethod(), request.getRequestURI());
        
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.debug("No Authorization header or doesn't start with Bearer");
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        logger.debug("Extracted JWT token: {}", jwt.substring(0, Math.min(jwt.length(), 20)) + "...");
        
        try {
            username = jwtService.extractUsername(jwt);
            logger.debug("Extracted username from JWT: {}", username);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (jwtService.validateToken(jwt, username)) {
                    String role = jwtService.extractRole(jwt);
                    String userType = jwtService.extractUserType(jwt);
                    
                    logger.debug("JWT validation successful. Username: {}, Role: {}, UserType: {}", username, role, userType);
                    
                    // Create authorities based on role
                    List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + role)
                    );

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities
                    );
                    
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    logger.debug("Authentication set in SecurityContext for user: {} with authorities: {}", username, authorities);
                } else {
                    logger.warn("JWT token validation failed for username: {}", username);
                }
            } else {
                if (username == null) {
                    logger.debug("Username is null from JWT token");
                }
                if (SecurityContextHolder.getContext().getAuthentication() != null) {
                    logger.debug("Authentication already exists in SecurityContext");
                }
            }
        } catch (Exception e) {
            // Log the exception and continue without authentication
            logger.error("JWT token validation failed: " + e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Skip JWT processing for login endpoints and other public endpoints
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        // Skip JWT filter for login endpoints
        if (path.equals("/api/admin/master/login") || 
            path.equals("/api/admin/college/login") || 
            path.equals("/api/admin/issuer/login")) {
            logger.debug("Skipping JWT filter for login endpoint: {}", path);
            return true;
        }
        
        // Skip JWT filter for other public endpoints
        if (path.startsWith("/auth/") || 
            path.startsWith("/health/") || 
            path.startsWith("/api/verify/") || 
            path.startsWith("/verify/") ||
            path.startsWith("/api/ganache/") ||
            path.startsWith("/api/admin-test/") ||
            path.equals("/favicon.ico") ||
            path.equals("/manifest.json") ||
            path.startsWith("/static/") ||
            path.startsWith("/assets/") ||
            path.matches(".*\\.(js|css|png|jpg|ico|json|html|txt|xml)$") ||
            path.equals("/robots.txt")) {
            return true;
        }
        
        return false;
    }
}