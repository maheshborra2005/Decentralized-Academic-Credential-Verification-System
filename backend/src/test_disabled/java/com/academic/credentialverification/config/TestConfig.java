package com.academic.credentialverification.config;

import com.academic.credentialverification.service.BlockchainService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Profile;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.tx.gas.ContractGasProvider;

/**
 * Test configuration that provides mocked blockchain dependencies
 * This allows tests to run without requiring actual blockchain configuration
 */
@TestConfiguration
@Profile("test")
public class TestConfig {
    
    /**
     * Mock Web3j for testing - prevents real blockchain connection
     */
    @MockBean
    public Web3j web3j;
    
    /**
     * Mock Credentials for testing - prevents real key loading
     */
    @MockBean
    public Credentials credentials;
    
    /**
     * Mock ContractGasProvider for testing
     */
    @MockBean
    public ContractGasProvider gasProvider;
    
    /**
     * Mock BlockchainConfig for testing
     */
    @MockBean
    public BlockchainConfig blockchainConfig;
    
    /**
     * Mock BlockchainService for testing - prevents real service initialization
     */
    @MockBean
    public BlockchainService blockchainService;
}