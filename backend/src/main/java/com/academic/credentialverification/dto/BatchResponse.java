package com.academic.credentialverification.dto;

import java.util.List;

/**
 * Response DTO for batch credential operations
 */
public class BatchResponse {
    
    private int totalCredentials;
    private int successfulCredentials;
    private int failedCredentials;
    private List<CredentialResponse> successfulResults;
    private List<String> errors;
    private String message;
    
    public BatchResponse() {}
    
    public BatchResponse(int totalCredentials, int successfulCredentials, int failedCredentials,
                        List<CredentialResponse> successfulResults, List<String> errors, String message) {
        this.totalCredentials = totalCredentials;
        this.successfulCredentials = successfulCredentials;
        this.failedCredentials = failedCredentials;
        this.successfulResults = successfulResults;
        this.errors = errors;
        this.message = message;
    }
    
    public int getTotalCredentials() {
        return totalCredentials;
    }
    
    public void setTotalCredentials(int totalCredentials) {
        this.totalCredentials = totalCredentials;
    }
    
    public int getSuccessfulCredentials() {
        return successfulCredentials;
    }
    
    public void setSuccessfulCredentials(int successfulCredentials) {
        this.successfulCredentials = successfulCredentials;
    }
    
    public int getFailedCredentials() {
        return failedCredentials;
    }
    
    public void setFailedCredentials(int failedCredentials) {
        this.failedCredentials = failedCredentials;
    }
    
    public List<CredentialResponse> getSuccessfulResults() {
        return successfulResults;
    }
    
    public void setSuccessfulResults(List<CredentialResponse> successfulResults) {
        this.successfulResults = successfulResults;
    }
    
    public List<String> getErrors() {
        return errors;
    }
    
    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}