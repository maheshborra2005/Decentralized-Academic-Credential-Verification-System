package com.academic.credentialverification.config;

import com.academic.credentialverification.security.JwtAuthenticationFilter;
import com.academic.credentialverification.security.SecurityFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final SecurityFilter securityFilter;

    @Value("${cors.allowed-origins:http://localhost:3000}")
    private List<String> allowedOrigins;

    @Value("${cors.allowed-methods:GET,POST,PUT,DELETE,OPTIONS}")
    private List<String> allowedMethods;

    @Value("${cors.allowed-headers:*}")
    private List<String> allowedHeaders;

    @Value("${cors.allow-credentials:true}")
    private boolean allowCredentials;

    @Autowired
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, SecurityFilter securityFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.securityFilter = securityFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Security Headers (OWASP recommendations)
            .headers(headers -> headers
                .frameOptions().sameOrigin() // Allow frames for H2 console
                .contentTypeOptions().and() // Prevent MIME sniffing
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000) // 1 year
                    .includeSubDomains(true)
                )
                .referrerPolicy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                .and()
                .addHeaderWriter((request, response) -> {
                    // Content Security Policy
                    response.setHeader("Content-Security-Policy", 
                        "default-src 'self'; " +
                        "script-src 'self' 'unsafe-inline'; " +
                        "style-src 'self' 'unsafe-inline'; " +
                        "img-src 'self' data: https:; " +
                        "connect-src 'self' https:; " +
                        "font-src 'self'; " +
                        "object-src 'none'; " +
                        "media-src 'self'; " +
                        "frame-src 'none';"
                    );
                    
                    // Additional security headers
                    response.setHeader("X-Content-Type-Options", "nosniff");
                    response.setHeader("X-Frame-Options", "DENY");
                    response.setHeader("X-XSS-Protection", "1; mode=block");
                    response.setHeader("Permissions-Policy", 
                        "geolocation=(), microphone=(), camera=(), payment=(), usb=()");
                })
            )
            
            .authorizeHttpRequests(authz -> authz
                // Public endpoints - MUST BE FIRST (most specific rules first)
                .requestMatchers("/auth/**", "/health/**", "/h2-console/**").permitAll()
                
                // Admin management endpoints - PUBLIC ACCESS for login
                .requestMatchers("/api/admin/master/login", "/api/admin/college/login", "/api/admin/issuer/login").permitAll()
                
                // Verification endpoints - PUBLIC ACCESS (no authentication required)
                .requestMatchers("/api/verify/**", "/verify/**").permitAll()
                
                // Test endpoints - PUBLIC ACCESS for development
                .requestMatchers("/api/ganache/**", "/api/credentials/test-*", "/api/admin-test/**").permitAll()
                
                // Static resources - Allow all static resources and common web files
                .requestMatchers("/favicon.ico", "/manifest.json", "/static/**", "/assets/**", 
                                "/*.js", "/*.css", "/*.png", "/*.jpg", "/*.ico", "/*.json", 
                                "/*.html", "/*.txt", "/*.xml", "/robots.txt", "/logo192.png", "/logo512.png").permitAll()
                
                // Master admin endpoints
                .requestMatchers("/api/admin/master/**").hasRole("MASTER_ADMIN")
                
                // College admin endpoints
                .requestMatchers("/api/admin/college/**").hasRole("COLLEGE_ADMIN")
                
                // College issuer endpoints
                .requestMatchers("/api/admin/issuer/**").hasRole("COLLEGE_ISSUER")
                
                // Admin validation endpoints (for issuers and admins)
                .requestMatchers("/api/admin/validate-*").hasAnyRole("COLLEGE_ADMIN", "COLLEGE_ISSUER")
                
                // Universities endpoints (for admin dropdowns)
                .requestMatchers("/api/admin/universities", "/api/admin/universities/**").hasAnyRole("MASTER_ADMIN", "COLLEGE_ADMIN", "COLLEGE_ISSUER")
                
                // Admin-only endpoints (legacy)
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/auth/operational/register").hasRole("ADMIN")
                
                // Issuer endpoints (Admin, College Admin, and College Issuer can access)
                .requestMatchers("/issuer/**", "/api/credentials/**", "/credentials/**").hasAnyRole("ADMIN", "ISSUER", "COLLEGE_ADMIN", "COLLEGE_ISSUER")
                
                // Student endpoints (Admin and Student can access)
                .requestMatchers("/student/**", "/api/student/**", "/api/credentials/student/**", "/credentials/student/**").hasAnyRole("ADMIN", "STUDENT")
                
                // Verifier dashboard endpoints (authenticated users only - but verification itself is public)
                .requestMatchers("/verifier/**", "/api/verifier/**").hasAnyRole("ADMIN", "ISSUER", "VERIFIER", "STUDENT", "COLLEGE_ADMIN", "COLLEGE_ISSUER")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            // Add security filter before JWT filter
            .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(allowedMethods);
        configuration.setAllowedHeaders(allowedHeaders);
        configuration.setAllowCredentials(allowCredentials);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // Using 12 rounds for security (meets requirement 8.5)
    }
}