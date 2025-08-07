package com.retro.backend.controllers;

import com.retro.backend.models.Location;
import com.retro.backend.services.LocationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/location")
@AllArgsConstructor
public class LocationController {
    
    LocationService locationService;

    /**
     * Get current user's location based on their IP address
     */
    @GetMapping("/current")
    public ResponseEntity<Location> getCurrentLocation(HttpServletRequest request) {
        String realIP = locationService.getRealIPAddress(request);
        Location location = locationService.getLocationFromIP(realIP);
        return ResponseEntity.ok(location);
    }

    /**
     * Get location for a specific IP address
     */
    @GetMapping("/ip/{ipAddress}")
    public ResponseEntity<Location> getLocationByIP(@PathVariable String ipAddress) {
        Location location = locationService.getLocationFromIP(ipAddress);
        return ResponseEntity.ok(location);
    }
}
