package com.academic.credentialverification.dto;

/**
 * Response DTO for batch processing progress tracking
 */
public class BatchProgressResponse {
    
    private String batchId;
    private int totalCredentials;
    private int processedCredentials;
    private int successfulCredentials;
    private int failedCredentials;
    private String status; // PROCESSING, COMPLETED, FAILED
    private String message;
    
    public BatchProgressResponse() {}
    
    public BatchProgressResponse(String batchId, int totalCredentials, int processedCredentials,
                               int successfulCredentials, int failedCredentials, String status, String message) {
        this.batchId = batchId;
        this.totalCredentials = totalCredentials;
        this.processedCredentials = processedCredentials;
        this.successfulCredentials = successfulCredentials;
        this.failedCredentials = failedCredentials;
        this.status = status;
        this.message = message;
    }
    
    public String getBatchId() {
        return batchId;
    }
    
    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }
    
    public int getTotalCredentials() {
        return totalCredentials;
    }
    
    public void setTotalCredentials(int totalCredentials) {
        this.totalCredentials = totalCredentials;
    }
    
    public int getProcessedCredentials() {
        return processedCredentials;
    }
    
    public void setProcessedCredentials(int processedCredentials) {
        this.processedCredentials = processedCredentials;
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}