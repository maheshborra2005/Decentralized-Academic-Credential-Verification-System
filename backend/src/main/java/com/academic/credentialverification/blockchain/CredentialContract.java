package com.academic.credentialverification.blockchain;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Event;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.BaseEventResponse;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tuples.generated.Tuple5;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

/**
 * Auto generated code.
 * <p><strong>Do not modify!</strong>
 * <p>Please use the <a href="https://docs.web3j.io/command_line.html">web3j command line tools</a>,
 * or the org.web3j.codegen.SolidityFunctionWrapperGenerator in the 
 * <a href="https://github.com/web3j/web3j/tree/master/codegen">codegen module</a> to update.
 *
 * <p>Generated with web3j version 4.10.3.
 */
@SuppressWarnings("rawtypes")
public class CredentialContract extends Contract {
    public static final String BINARY = ""; // Contract bytecode would go here
    
    public static final String FUNC_AUTHORIZEIISSUER = "authorizeIssuer";
    public static final String FUNC_AUTHORIZEDISSUERS = "authorizedIssuers";
    public static final String FUNC_CREDENTIALS = "credentials";
    public static final String FUNC_DEAUTHORIZEISSUER = "deauthorizeIssuer";
    public static final String FUNC_GETCREDENTIALISSUER = "getCredentialIssuer";
    public static final String FUNC_GETCREDENTIALOWNER = "getCredentialOwner";
    public static final String FUNC_GETCREDENTIALRECORD = "getCredentialRecord";
    public static final String FUNC_ISAUTHORIZEDISSUER = "isAuthorizedIssuer";
    public static final String FUNC_ISCREDENTIALREVOKED = "isCredentialRevoked";
    public static final String FUNC_ISCREDENTIALVALID = "isCredentialValid";
    public static final String FUNC_ISSUECREDENTIAL = "issueCredential";
    public static final String FUNC_OWNER = "owner";
    public static final String FUNC_REVOKECREDENTIAL = "revokeCredential";
    
    public static final Event CREDENTIALISSUED_EVENT = new Event("CredentialIssued", 
            Arrays.<TypeReference<?>>asList(
                new TypeReference<Utf8String>(true) {},
                new TypeReference<Address>(true) {},
                new TypeReference<Address>(true) {},
                new TypeReference<Uint256>() {}));
    
    public static final Event CREDENTIALREVOKED_EVENT = new Event("CredentialRevoked", 
            Arrays.<TypeReference<?>>asList(
                new TypeReference<Utf8String>(true) {},
                new TypeReference<Address>(true) {},
                new TypeReference<Uint256>() {}));

    protected CredentialContract(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    protected CredentialContract(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static class CredentialRecord extends org.web3j.abi.datatypes.DynamicStruct {
        public String issuer;
        public String owner;
        public String credentialHash;
        public Boolean isRevoked;
        public BigInteger issueDate;

        public CredentialRecord(String issuer, String owner, String credentialHash, Boolean isRevoked, BigInteger issueDate) {
            super(new Address(issuer), new Address(owner), new Utf8String(credentialHash), new Bool(isRevoked), new Uint256(issueDate));
            this.issuer = issuer;
            this.owner = owner;
            this.credentialHash = credentialHash;
            this.isRevoked = isRevoked;
            this.issueDate = issueDate;
        }

        public CredentialRecord(Address issuer, Address owner, Utf8String credentialHash, Bool isRevoked, Uint256 issueDate) {
            super(issuer, owner, credentialHash, isRevoked, issueDate);
            this.issuer = issuer.getValue();
            this.owner = owner.getValue();
            this.credentialHash = credentialHash.getValue();
            this.isRevoked = isRevoked.getValue();
            this.issueDate = issueDate.getValue();
        }
    }

    public RemoteFunctionCall<TransactionReceipt> authorizeIssuer(String issuer) {
        final Function function = new Function(
                FUNC_AUTHORIZEIISSUER, 
                Arrays.<Type>asList(new Address(160, issuer)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<Boolean> authorizedIssuers(String param0) {
        final Function function = new Function(FUNC_AUTHORIZEDISSUERS, 
                Arrays.<Type>asList(new Address(160, param0)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<Tuple5<String, String, String, Boolean, BigInteger>> credentials(String param0) {
        final Function function = new Function(FUNC_CREDENTIALS, 
                Arrays.<Type>asList(new Utf8String(param0)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}, new TypeReference<Address>() {}, new TypeReference<Utf8String>() {}, new TypeReference<Bool>() {}, new TypeReference<Uint256>() {}));
        return new RemoteFunctionCall<Tuple5<String, String, String, Boolean, BigInteger>>(function,
                new Callable<Tuple5<String, String, String, Boolean, BigInteger>>() {
                    @Override
                    public Tuple5<String, String, String, Boolean, BigInteger> call() throws Exception {
                        List<Type> results = executeCallMultipleValueReturn(function);
                        return new Tuple5<String, String, String, Boolean, BigInteger>(
                                (String) results.get(0).getValue(), 
                                (String) results.get(1).getValue(), 
                                (String) results.get(2).getValue(), 
                                (Boolean) results.get(3).getValue(), 
                                (BigInteger) results.get(4).getValue());
                    }
                });
    }

    public RemoteFunctionCall<TransactionReceipt> deauthorizeIssuer(String issuer) {
        final Function function = new Function(
                FUNC_DEAUTHORIZEISSUER, 
                Arrays.<Type>asList(new Address(160, issuer)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<String> getCredentialIssuer(String hash) {
        final Function function = new Function(FUNC_GETCREDENTIALISSUER, 
                Arrays.<Type>asList(new Utf8String(hash)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<String> getCredentialOwner(String hash) {
        final Function function = new Function(FUNC_GETCREDENTIALOWNER, 
                Arrays.<Type>asList(new Utf8String(hash)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<CredentialRecord> getCredentialRecord(String hash) {
        final Function function = new Function(FUNC_GETCREDENTIALRECORD, 
                Arrays.<Type>asList(new Utf8String(hash)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<CredentialRecord>() {}));
        return executeRemoteCallSingleValueReturn(function, CredentialRecord.class);
    }

    public RemoteFunctionCall<Boolean> isAuthorizedIssuer(String issuer) {
        final Function function = new Function(FUNC_ISAUTHORIZEDISSUER, 
                Arrays.<Type>asList(new Address(160, issuer)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<Boolean> isCredentialRevoked(String hash) {
        final Function function = new Function(FUNC_ISCREDENTIALREVOKED, 
                Arrays.<Type>asList(new Utf8String(hash)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<Boolean> isCredentialValid(String hash) {
        final Function function = new Function(FUNC_ISCREDENTIALVALID, 
                Arrays.<Type>asList(new Utf8String(hash)), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<TransactionReceipt> issueCredential(String hash, String credentialOwner) {
        final Function function = new Function(
                FUNC_ISSUECREDENTIAL, 
                Arrays.<Type>asList(new Utf8String(hash), new Address(160, credentialOwner)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<String> owner() {
        final Function function = new Function(FUNC_OWNER, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Address>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<TransactionReceipt> revokeCredential(String hash) {
        final Function function = new Function(
                FUNC_REVOKECREDENTIAL, 
                Arrays.<Type>asList(new Utf8String(hash)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public static CredentialContract load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new CredentialContract(contractAddress, web3j, credentials, contractGasProvider);
    }

    public static CredentialContract load(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new CredentialContract(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static RemoteCall<CredentialContract> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return deployRemoteCall(CredentialContract.class, web3j, credentials, contractGasProvider, BINARY, "");
    }

    public static RemoteCall<CredentialContract> deploy(Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return deployRemoteCall(CredentialContract.class, web3j, transactionManager, contractGasProvider, BINARY, "");
    }

    public static class CredentialIssuedEventResponse extends BaseEventResponse {
        public String credentialHash;
        public String issuer;
        public String owner;
        public BigInteger issueDate;
    }

    public static class CredentialRevokedEventResponse extends BaseEventResponse {
        public String credentialHash;
        public String issuer;
        public BigInteger revokeDate;
    }
}