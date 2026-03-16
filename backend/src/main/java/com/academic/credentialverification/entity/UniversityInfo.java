package com.academic.credentialverification.entity;

import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Embeddable class representing university information within credential data
 */
@Embeddable
public class UniversityInfo {
    
    private String name;
    private String shortCode;
    private String country;
    private String address;
    
    // Default constructor
    public UniversityInfo() {}
    
    // Constructor with required fields
    public UniversityInfo(String name, String shortCode, String country) {
        this.name = name;
        this.shortCode = shortCode;
        this.country = country;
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
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UniversityInfo that = (UniversityInfo) o;
        return Objects.equals(name, that.name) &&
               Objects.equals(shortCode, that.shortCode) &&
               Objects.equals(country, that.country) &&
               Objects.equals(address, that.address);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name, shortCode, country, address);
    }
    
    @Override
    public String toString() {
        return "UniversityInfo{" +
                "name='" + name + '\'' +
                ", shortCode='" + shortCode + '\'' +
                ", country='" + country + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}