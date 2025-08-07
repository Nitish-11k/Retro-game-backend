package com.retro.backend.services;

import com.retro.backend.models.Location;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class LocationService {

    private static final Logger logger = LoggerFactory.getLogger(LocationService.class);
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Get comprehensive location data from IP address
     */
    public Location getLocationFromIP(String ipAddress) {
        try {
            // Handle local/private IP addresses
            if (isLocalOrPrivateIP(ipAddress)) {
                logger.warn("Local/Private IP detected: {}, using default location", ipAddress);
                return getDefaultLocation();
            }

            String url = "http://ip-api.com/json/" + ipAddress;
            logger.info("Fetching location for IP: {} from {}", ipAddress, url);
            
            String response = restTemplate.getForObject(url, String.class);
            JSONObject jsonResponse = new JSONObject(response);
            
            if ("success".equals(jsonResponse.getString("status"))) {
                Location location = new Location();
                location.setQuery(jsonResponse.optString("query", ipAddress));
                location.setStatus(jsonResponse.optString("status"));
                location.setCountry(jsonResponse.optString("country"));
                location.setCountryCode(jsonResponse.optString("countryCode"));
                location.setRegion(jsonResponse.optString("region"));
                location.setRegionName(jsonResponse.optString("regionName"));
                location.setCity(jsonResponse.optString("city"));
                location.setZip(jsonResponse.optString("zip"));
                location.setLat(jsonResponse.optDouble("lat", 0.0));
                location.setLon(jsonResponse.optDouble("lon", 0.0));
                location.setTimezone(jsonResponse.optString("timezone"));
                location.setIsp(jsonResponse.optString("isp"));
                
                logger.info("Location found: {} - {}, {}", location.getCountryCode(), location.getCity(), location.getCountry());
                return location;
            } else {
                logger.warn("IP-API returned failure status for IP: {}", ipAddress);
                return getDefaultLocation();
            }
        } catch (Exception e) {
            logger.error("Error fetching location for IP {}: {}", ipAddress, e.getMessage());
            return getDefaultLocation();
        }
    }

    /**
     * Get country code from IP address (backward compatibility)
     */
    public String getCountry(String ipAddress) {
        Location location = getLocationFromIP(ipAddress);
        return location.getCountryCode();
    }

    /**
     * Extract real IP address from HTTP request
     */
    public String getRealIPAddress(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("HTTP_CLIENT_IP");
        }
        
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        
        // Handle multiple IPs in X-Forwarded-For
        if (ipAddress != null && ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        
        logger.info("Extracted IP address: {}", ipAddress);
        return ipAddress;
    }

    /**
     * Check if IP is local or private
     */
    private boolean isLocalOrPrivateIP(String ip) {
        if (ip == null || ip.isEmpty()) return true;
        
        return ip.equals("127.0.0.1") || 
               ip.equals("0:0:0:0:0:0:0:1") || 
               ip.equals("::1") ||
               ip.startsWith("192.168.") ||
               ip.startsWith("10.") ||
               ip.startsWith("172.") ||
               ip.equals("localhost");
    }

    /**
     * Get default location when IP detection fails
     */
    private Location getDefaultLocation() {
        Location location = new Location();
        location.setCountry("United States");
        location.setCountryCode("US");
        location.setCity("New York");
        location.setRegionName("New York");
        location.setRegion("NY");
        location.setStatus("default");
        return location;
    }
}
