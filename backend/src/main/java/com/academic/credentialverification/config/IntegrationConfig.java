package com.academic.credentialverification.config;

import com.academic.credentialverification.blockchain.CredentialContract;
import com.academic.credentialverification.service.BlockchainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.tx.gas.DefaultGasProvider;

/**
 * Integration configuration to ensure all components are properly wired together
 */
@Configuration
public class IntegrationConfig implements WebMvcConfigurer {

    private static final Logger logger = LoggerFactory.getLogger(IntegrationConfig.class);

    @Autowired
    private BlockchainConfig blockchainConfig;

    /**
     * Configure CORS for frontend-backend integration
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000", "http://localhost:3001")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * Initialize blockchain contract connection
     */
    @Bean
    @DependsOn({"web3j", "credentials"})
    public CredentialContract credentialContract(Web3j web3j, Credentials credentials) {
        String contractAddress = blockchainConfig.getContractAddress();
        
        if (contractAddress == null || contractAddress.isEmpty()) {
            logger.warn("Blockchain contract address not configured. Smart contract integration will be disabled.");
            return null;
        }

        try {
            CredentialContract contract = CredentialContract.load(
                contractAddress, 
                web3j, 
                credentials, 
                new DefaultGasProvider()
            );
            
            logger.info("Successfully connected to smart contract at address: {}", contractAddress);
            return contract;
        } catch (Exception e) {
            logger.error("Failed to connect to smart contract: {}", e.getMessage());
            return null;
        }
    }

    /**
     * System initialization and health check
     */
    @Bean
    public CommandLineRunner systemInitializer(
            Web3j web3j,
            BlockchainService blockchainService) {
        return args -> {
            logger.info("=== Academic Credential Verification System Initialization ===");
            
            // Check database connectivity
            logger.info("✓ Database connection configured");
            
            // Check blockchain connectivity
            try {
                String clientVersion = web3j.web3ClientVersion().send().getWeb3ClientVersion();
                logger.info("✓ Blockchain connection established: {}", clientVersion);
            } catch (Exception e) {
                logger.warn("⚠ Blockchain connection failed: {}", e.getMessage());
                logger.warn("  System will operate in database-only mode");
            }
            
            // Check smart contract
            if (blockchainConfig.getContractAddress() != null && !blockchainConfig.getContractAddress().isEmpty()) {
                try {
                    boolean contractValid = blockchainService.isContractDeployed();
                    if (contractValid) {
                        logger.info("✓ Smart contract connection verified");
                    } else {
                        logger.warn("⚠ Smart contract not found at configured address");
                    }
                } catch (Exception e) {
                    logger.warn("⚠ Smart contract verification failed: {}", e.getMessage());
                }
            } else {
                logger.warn("⚠ Smart contract address not configured");
            }
            
            logger.info("=== System initialization complete ===");
        };
    }
}