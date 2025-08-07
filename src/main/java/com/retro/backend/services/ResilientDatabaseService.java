package com.retro.backend.services;

import com.retro.backend.models.User;
import com.retro.backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class ResilientDatabaseService {

    private static final Logger logger = LoggerFactory.getLogger(ResilientDatabaseService.class);
    
    private UserRepository userRepository;

    /**
     * Save user with retry mechanism for connection failures
     */
    @Retryable(
        retryFor = {DataAccessException.class}, 
        maxAttempts = 3, 
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public User saveUser(User user) {
        logger.info("🔄 Attempting to save user: {}", user.getUsername());
        return userRepository.save(user);
    }

    /**
     * Recovery method when save operations fail
     */
    @Recover
    public User recoverSaveUser(DataAccessException ex, User user) {
        logger.error("❌ Failed to save user after retries: {} - {}", user.getUsername(), ex.getMessage());
        throw new RuntimeException("Unable to save user after multiple attempts. Please try again later.", ex);
    }

    /**
     * Check if username exists with retry mechanism
     */
    @Retryable(
        retryFor = {DataAccessException.class}, 
        maxAttempts = 3, 
        backoff = @Backoff(delay = 500, multiplier = 2)
    )
    public boolean existsByUsername(String username) {
        logger.debug("🔍 Checking if username exists: {}", username);
        return userRepository.existsByUsername(username);
    }

    /**
     * Recovery method for username check
     */
    @Recover
    public boolean recoverExistsByUsername(DataAccessException ex, String username) {
        logger.error("❌ Failed to check username existence after retries: {} - {}", username, ex.getMessage());
        // Return true to be safe - this will show "username taken" error rather than allowing duplicate
        return true;
    }

    /**
     * Check if email exists with retry mechanism
     */
    @Retryable(
        retryFor = {DataAccessException.class}, 
        maxAttempts = 3, 
        backoff = @Backoff(delay = 500, multiplier = 2)
    )
    public boolean existsByEmail(String email) {
        logger.debug("🔍 Checking if email exists: {}", email);
        return userRepository.existsByEmail(email);
    }

    /**
     * Recovery method for email check
     */
    @Recover
    public boolean recoverExistsByEmail(DataAccessException ex, String email) {
        logger.error("❌ Failed to check email existence after retries: {} - {}", email, ex.getMessage());
        // Return true to be safe - this will show "email taken" error rather than allowing duplicate
        return true;
    }

    /**
     * Find user by ID with retry mechanism
     */
    @Retryable(
        retryFor = {DataAccessException.class}, 
        maxAttempts = 3, 
        backoff = @Backoff(delay = 500, multiplier = 2)
    )
    public Optional<User> findById(Long id) {
        logger.debug("🔍 Finding user by ID: {}", id);
        return userRepository.findById(id);
    }

    /**
     * Recovery method for find by ID
     */
    @Recover
    public Optional<User> recoverFindById(DataAccessException ex, Long id) {
        logger.error("❌ Failed to find user by ID after retries: {} - {}", id, ex.getMessage());
        return Optional.empty();
    }

    /**
     * Find user by username with retry mechanism
     */
    @Retryable(
        retryFor = {DataAccessException.class}, 
        maxAttempts = 3, 
        backoff = @Backoff(delay = 500, multiplier = 2)
    )
    public Optional<User> findByUsername(String username) {
        logger.debug("🔍 Finding user by username: {}", username);
        return userRepository.findByUsername(username);
    }

    /**
     * Recovery method for find by username
     */
    @Recover
    public Optional<User> recoverFindByUsername(DataAccessException ex, String username) {
        logger.error("❌ Failed to find user by username after retries: {} - {}", username, ex.getMessage());
        return Optional.empty();
    }
}
