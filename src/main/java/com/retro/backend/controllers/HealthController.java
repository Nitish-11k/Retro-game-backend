package com.retro.backend.controllers;

import com.retro.backend.services.DatabaseHealthService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/health")
@AllArgsConstructor
public class HealthController {
    
    DatabaseHealthService databaseHealthService;

    /**
     * Application health check endpoint
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        health.put("application", "retro-backend");
        
        return ResponseEntity.ok(health);
    }

    /**
     * Database health check endpoint
     */
    @GetMapping("/database")
    public ResponseEntity<Map<String, Object>> databaseHealth() {
        Map<String, Object> response = new HashMap<>();
        
        boolean isHealthy = databaseHealthService.isDatabaseHealthy();
        String poolStats = databaseHealthService.getConnectionPoolStats();
        
        response.put("database_status", isHealthy ? "UP" : "DOWN");
        response.put("connection_pool", poolStats);
        response.put("timestamp", System.currentTimeMillis());
        
        HttpStatus status = isHealthy ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(response);
    }

    /**
     * Manual database connection test
     */
    @PostMapping("/database/test")
    public ResponseEntity<Map<String, Object>> testDatabaseConnection() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            databaseHealthService.testConnection();
            response.put("message", "Database connection test initiated - check logs for details");
            response.put("status", "TEST_INITIATED");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "Database connection test failed: " + e.getMessage());
            response.put("status", "TEST_FAILED");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
