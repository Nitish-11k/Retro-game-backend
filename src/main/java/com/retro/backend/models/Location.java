package com.retro.backend.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Location {
    private String country;
    private String countryCode;
    private String region;
    private String regionName;
    private String city;
    private String zip;
    private Double lat;
    private Double lon;
    private String timezone;
    private String isp;
    private String query; // IP address
    private String status;
    
    // Constructor for just country code (backward compatibility)
    public Location(String countryCode) {
        this.countryCode = countryCode;
    }
}
