package com.academic.credentialverification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for updating an existing university
 */
public class UpdateUniversityRequest {
    
    @NotBlank(message = "University name is required")
    @Size(max = 255, message = "University name must not exceed 255 characters")
    private String name;
    
    @NotBlank(message = "Short code is required")
    @Size(max = 50, message = "Short code must not exceed 50 characters")
    private String shortCode;
    
    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;
    
    private String address;
    
    @Size(max = 255, message = "Website URL must not exceed 255 characters")
    private String website;
    
    // Default constructor
    public UpdateUniversityRequest() {}
    
    // Constructor
    public UpdateUniversityRequest(String name, String shortCode, String country, String address, String website) {
        this.name = name;
        this.shortCode = shortCode;
        this.country = country;
        this.address = address;
        this.website = website;
    }
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getShortCode() {
        return shortCode;
    }
    
    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getWebsite() {
        return website;
    }
    
    public void setWebsite(String website) {
        this.website = website;
    }
}