package com.academic.credentialverification.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.DefaultGasProvider;

import java.util.Map;

/**
 * Configuration for blockchain connectivity and Web3j setup
 */
@Configuration
public class BlockchainConfig {

    private static final Logger logger = LoggerFactory.getLogger(BlockchainConfig.class);

    @Value("${blockchain.rpc.url:http://127.0.0.1:7545}")
    private String rpcUrl;

    @Value("${blockchain.private.key:}")
    private String privateKey;

    @Value("${blockchain.contract.address:}")
    private String contractAddress;

    @Value("${blockchain.gas.limit:3000000}")
    private Long gasLimit;

    @Value("${blockchain.gas.price:20000000000}")
    private Long gasPrice;

    @Value("${blockchain.network.id:5777}")
    private Long networkId;

    @Value("#{${blockchain.university.keys:{}}}")
    private Map<String, String> universityPrivateKeys;

    /**
     * Web3j instance for blockchain connectivity
     */
    @Bean
    public Web3j web3j() {
        return Web3j.build(new HttpService(rpcUrl));
    }

    /**
     * Credentials for signing transactions
     * In production, this should be loaded from secure key management
     */
    @Bean
    public Credentials credentials() {
        if (privateKey == null || privateKey.isEmpty()) {
            // Use a default development private key for testing/development
            // This is a well-known test private key - NEVER use in production
            String defaultPrivateKey = "0x0000000000000000000000000000000000000000000000000000000000000001";
            logger.warn("Using default development private key. Configure BLOCKCHAIN_PRIVATE_KEY for production!");
            return Credentials.create(defaultPrivateKey);
        }
        return Credentials.create(privateKey);
    }

    /**
     * Gas provider for transaction costs
     */
    @Bean
    public DefaultGasProvider gasProvider() {
        return new DefaultGasProvider();
    }

    // Getters for configuration values
    public String getRpcUrl() {
        return rpcUrl;
    }

    public String getContractAddress() {
        return contractAddress;
    }

    public Long getGasLimit() {
        return gasLimit;
    }

    public Long getGasPrice() {
        return gasPrice;
    }

    public Long getNetworkId() {
        return networkId;
    }

    /**
     * Get private key for a specific university wallet address
     * @param walletAddress The university's wallet address
     * @return Private key for the wallet address, or default key if not found
     */
    public String getPrivateKeyForUniversity(String walletAddress) {
        if (universityPrivateKeys != null && universityPrivateKeys.containsKey(walletAddress)) {
            return universityPrivateKeys.get(walletAddress);
        }
        // Fallback to default private key
        return privateKey;
    }

    /**
     * Create credentials for a specific university wallet address
     * @param walletAddress The university's wallet address
     * @return Credentials object for the university
     */
    public Credentials getCredentialsForUniversity(String walletAddress) {
        String universityPrivateKey = getPrivateKeyForUniversity(walletAddress);
        if (universityPrivateKey == null || universityPrivateKey.isEmpty()) {
            // Use default development private key for testing
            String defaultPrivateKey = "0x0000000000000000000000000000000000000000000000000000000000000001";
            logger.warn("Using default development private key for university {}. Configure university-specific keys for production!", walletAddress);
            return Credentials.create(defaultPrivateKey);
        }
        return Credentials.create(universityPrivateKey);
    }
}