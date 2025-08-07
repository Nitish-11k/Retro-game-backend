package com.retro.backend.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Service
public class DatabaseHealthService {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthService.class);
    
    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Check database connectivity and connection pool health
     */
    public boolean isDatabaseHealthy() {
        try {
            // Simple query to test connection
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            logger.debug("Database health check passed");
            return true;
        } catch (DataAccessException e) {
            logger.error("Database health check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get connection pool statistics
     */
    public String getConnectionPoolStats() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(5)) {
                logger.info("Database connection is valid");
                return "Connection pool healthy";
            } else {
                logger.warn("Database connection validation failed");
                return "Connection pool validation failed";
            }
        } catch (SQLException e) {
            logger.error("Error getting connection pool stats: {}", e.getMessage());
            return "Connection pool error: " + e.getMessage();
        }
    }

    /**
     * Scheduled health check every 5 minutes
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void scheduledHealthCheck() {
        if (!isDatabaseHealthy()) {
            logger.warn("⚠️ Database health check failed - possible connection issues");
        }
    }

    /**
     * Manual connection test for troubleshooting
     */
    public void testConnection() {
        logger.info("🔍 Testing database connection...");
        
        try (Connection connection = dataSource.getConnection()) {
            logger.info("✅ Connection obtained successfully");
            logger.info("📊 Connection Info: {}", connection.getMetaData().getURL());
            logger.info("🏷️ Database Product: {} {}", 
                connection.getMetaData().getDatabaseProductName(),
                connection.getMetaData().getDatabaseProductVersion());
            
            // Test with a simple query
            if (connection.isValid(10)) {
                logger.info("✅ Connection validation passed");
            } else {
                logger.warn("⚠️ Connection validation failed");
            }
            
        } catch (SQLException e) {
            logger.error("❌ Database connection test failed: {}", e.getMessage());
            logger.error("🔧 Possible causes:");
            logger.error("   - Connection pool exhausted");
            logger.error("   - Database server unreachable");
            logger.error("   - Network timeout");
            logger.error("   - Authentication failure");
        }
    }
}
