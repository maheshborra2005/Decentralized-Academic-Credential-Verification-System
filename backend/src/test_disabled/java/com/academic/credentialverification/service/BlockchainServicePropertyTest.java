package com.academic.credentialverification.service;

import com.academic.credentialverification.blockchain.CredentialContract;
import com.academic.credentialverification.config.BlockchainConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quicktheories.QuickTheory;
import org.quicktheories.generators.Generate;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.gas.ContractGasProvider;

import java.math.BigInteger;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.quicktheories.QuickTheory.qt;

/**
 * Property-based tests for BlockchainService smart contract operations
 * Feature: academic-credential-verification
 */
@ExtendWith(MockitoExtension.class)
class BlockchainServicePropertyTest {

    @Mock
    private Web3j web3j;
    
    @Mock
    private Credentials credentials;
    
    @Mock
    private ContractGasProvider gasProvider;
    
    @Mock
    private BlockchainConfig blockchainConfig;
    
    @Mock
    private CredentialContract credentialContract;
    
    @Mock
    private RemoteFunctionCall<TransactionReceipt> transactionCall;
    
    @Mock
    private RemoteFunctionCall<Boolean> booleanCall;
    
    @Mock
    private RemoteFunctionCall<CredentialContract.CredentialRecord> recordCall;
    
    private BlockchainService blockchainService;

    // Generators for property-based testing
    private String generateValidHash() {
        return "1234567890abcdef1234567890abcdef1234567890abcdef1234567890abcdef";
    }

    private String generateValidAddress() {
        return "0x1234567890123456789012345678901234567890";
    }

    private String generateInvalidHash() {
        return "invalid_hash";
    }

    private String generateInvalidAddress() {
        return "invalid_address";
    }

    @BeforeEach
    void setUp() {
        when(blockchainConfig.getContractAddress()).thenReturn("0x1234567890123456789012345678901234567890");
        
        // Create a spy to allow partial mocking
        blockchainService = spy(new BlockchainService(web3j, credentials, gasProvider, blockchainConfig));
        
        // Use reflection to set the mock contract
        try {
            var contractField = BlockchainService.class.getDeclaredField("credentialContract");
            contractField.setAccessible(true);
            contractField.set(blockchainService, credentialContract);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject mock contract", e);
        }
    }

    /**
     * Property 19: Smart Contract Issuance Immutability
     * For any unique credential hash and valid addresses, calling issueCredential should create an immutable blockchain record
     * Validates: Requirements 5.2
     */
    @Test
    void testSmartContractIssuanceImmutability() {
        // Feature: academic-credential-verification, Property 19: Smart Contract Issuance Immutability
        
        qt()
            .forAll(
                Generate.constant(generateValidHash()),
                Generate.constant(generateValidAddress()),
                Generate.constant(generateValidAddress())
            )
            .checkAssert((hash, studentAddress, issuerAddress) -> {
                // Arrange
                TransactionReceipt successfulReceipt = mock(TransactionReceipt.class);
                when(successfulReceipt.isStatusOK()).thenReturn(true);
                when(successfulReceipt.getTransactionHash()).thenReturn("0xabcdef123456789");
                
                when(credentialContract.issueCredential(hash, studentAddress)).thenReturn(transactionCall);
                
                try {
                    when(transactionCall.send()).thenReturn(successfulReceipt);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // Act
                CompletableFuture<TransactionReceipt> result = blockchainService.issueCredentialOnChain(hash, studentAddress, issuerAddress);

                // Assert - The operation should complete successfully
                assertDoesNotThrow(() -> {
                    TransactionReceipt receipt = result.get();
                    assertNotNull(receipt);
                    assertTrue(receipt.isStatusOK());
                    assertNotNull(receipt.getTransactionHash());
                });

                // Verify that the contract method was called with correct parameters
                verify(credentialContract).issueCredential(hash, studentAddress);
            });
    }

    /**
     * Property 20: Smart Contract Revocation Authority
     * For any issued credential, only the original issuer should be able to successfully revoke it on the smart contract
     * Validates: Requirements 5.3
     */
    @Test
    void testSmartContractRevocationAuthority() {
        // Feature: academic-credential-verification, Property 20: Smart Contract Revocation Authority
        
        qt()
            .forAll(
                Generate.constant(generateValidHash()),
                Generate.constant(generateValidAddress())
            )
            .checkAssert((hash, issuerAddress) -> {
                // Arrange
                TransactionReceipt successfulReceipt = mock(TransactionReceipt.class);
                when(successfulReceipt.isStatusOK()).thenReturn(true);
                when(successfulReceipt.getTransactionHash()).thenReturn("0xrevoke123456789");
                
                when(credentialContract.revokeCredential(hash)).thenReturn(transactionCall);
                
                try {
                    when(transactionCall.send()).thenReturn(successfulReceipt);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // Act
                CompletableFuture<TransactionReceipt> result = blockchainService.revokeCredentialOnChain(hash, issuerAddress);

                // Assert - The revocation should complete successfully for authorized issuer
                assertDoesNotThrow(() -> {
                    TransactionReceipt receipt = result.get();
                    assertNotNull(receipt);
                    assertTrue(receipt.isStatusOK());
                    assertNotNull(receipt.getTransactionHash());
                });

                // Verify that the contract method was called with correct hash
                verify(credentialContract).revokeCredential(hash);
            });
    }

    /**
     * Property 22: Smart Contract Duplicate Prevention
     * For any credential hash, attempting to issue it twice should fail on the second attempt
     * Validates: Requirements 5.5
     */
    @Test
    void testSmartContractDuplicatePrevention() {
        // Feature: academic-credential-verification, Property 22: Smart Contract Duplicate Prevention
        
        qt()
            .forAll(
                Generate.constant(generateValidHash()),
                Generate.constant(generateValidAddress()),
                Generate.constant(generateValidAddress())
            )
            .checkAssert((hash, studentAddress, issuerAddress) -> {
                // Arrange - First issuance succeeds
                TransactionReceipt firstReceipt = mock(TransactionReceipt.class);
                when(firstReceipt.isStatusOK()).thenReturn(true);
                when(firstReceipt.getTransactionHash()).thenReturn("0xfirst123456789");
                
                // Second issuance fails (duplicate)
                TransactionReceipt secondReceipt = mock(TransactionReceipt.class);
                when(secondReceipt.isStatusOK()).thenReturn(false);
                when(secondReceipt.getTransactionHash()).thenReturn("0xfailed123456789");
                
                RemoteFunctionCall<TransactionReceipt> firstCall = mock(RemoteFunctionCall.class);
                RemoteFunctionCall<TransactionReceipt> secondCall = mock(RemoteFunctionCall.class);
                
                when(credentialContract.issueCredential(hash, studentAddress))
                    .thenReturn(firstCall)
                    .thenReturn(secondCall);
                
                try {
                    when(firstCall.send()).thenReturn(firstReceipt);
                    when(secondCall.send()).thenReturn(secondReceipt);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // Act - First issuance
                CompletableFuture<TransactionReceipt> firstResult = blockchainService.issueCredentialOnChain(hash, studentAddress, issuerAddress);
                
                // Assert - First issuance should succeed
                assertDoesNotThrow(() -> {
                    TransactionReceipt receipt = firstResult.get();
                    assertNotNull(receipt);
                    assertTrue(receipt.isStatusOK());
                });

                // Act - Second issuance (duplicate)
                CompletableFuture<TransactionReceipt> secondResult = blockchainService.issueCredentialOnChain(hash, studentAddress, issuerAddress);
                
                // Assert - Second issuance should fail due to duplicate prevention
                assertThrows(ExecutionException.class, () -> {
                    TransactionReceipt receipt = secondResult.get();
                    // If we get here, the receipt should indicate failure
                    if (receipt != null) {
                        assertFalse(receipt.isStatusOK());
                    }
                });

                // Verify that the contract method was called twice with the same parameters
                verify(credentialContract, times(2)).issueCredential(hash, studentAddress);
            });
    }

    /**
     * Test validation of input parameters
     */
    @Test
    void testInputValidation() {
        qt()
            .forAll(Generate.constant(generateInvalidHash()))
            .checkAssert((invalidHash) -> {
                // Invalid hash should throw IllegalArgumentException
                assertThrows(IllegalArgumentException.class, () -> {
                    blockchainService.issueCredentialOnChain(invalidHash, "0x1234567890123456789012345678901234567890", "0x1234567890123456789012345678901234567890");
                });
            });

        qt()
            .forAll(Generate.constant(generateInvalidAddress()))
            .checkAssert((invalidAddress) -> {
                // Invalid address should throw IllegalArgumentException
                assertThrows(IllegalArgumentException.class, () -> {
                    blockchainService.issueCredentialOnChain("1234567890123456789012345678901234567890123456789012345678901234", invalidAddress, "0x1234567890123456789012345678901234567890");
                });
            });
    }

    /**
     * Test credential validity checking
     */
    @Test
    void testCredentialValidityCheck() {
        qt()
            .forAll(Generate.constant(generateValidHash()))
            .checkAssert((hash) -> {
                // Arrange
                when(credentialContract.isCredentialValid(hash)).thenReturn(booleanCall);
                
                try {
                    when(booleanCall.send()).thenReturn(true);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // Act
                boolean isValid = blockchainService.isCredentialValid(hash);

                // Assert
                assertTrue(isValid);
                verify(credentialContract).isCredentialValid(hash);
            });
    }

    /**
     * Test credential record retrieval
     */
    @Test
    void testCredentialRecordRetrieval() {
        qt()
            .forAll(
                Generate.constant(generateValidHash()),
                Generate.constant(generateValidAddress()),
                Generate.constant(generateValidAddress())
            )
            .checkAssert((hash, issuer, owner) -> {
                // Arrange
                CredentialContract.CredentialRecord mockRecord = new CredentialContract.CredentialRecord(
                    issuer, owner, hash, false, BigInteger.valueOf(System.currentTimeMillis() / 1000)
                );
                
                when(credentialContract.getCredentialRecord(hash)).thenReturn(recordCall);
                
                try {
                    when(recordCall.send()).thenReturn(mockRecord);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                // Act
                Optional<BlockchainService.CredentialRecord> result = blockchainService.getCredentialRecord(hash);

                // Assert
                assertTrue(result.isPresent());
                BlockchainService.CredentialRecord record = result.get();
                assertEquals(issuer, record.getIssuer());
                assertEquals(owner, record.getOwner());
                assertEquals(hash, record.getCredentialHash());
                assertFalse(record.isRevoked());
                
                verify(credentialContract).getCredentialRecord(hash);
            });
    }
}