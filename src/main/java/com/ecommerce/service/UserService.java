package com.ecommerce.service;

import java.util.List;

import com.ecommerce.model.User;

/**
 * Service interface for User-related business operations
 */
public interface UserService {
    
    /**
     * Register a new user
     * @param user User object with registration details
     * @return User object with generated ID
     * @throws Exception if email already exists or validation fails
     */
    User registerUser(User user) throws Exception;
    
    /**
     * Authenticate user login
     * @param email User's email
     * @param password User's password
     * @return User object if authentication successful, null otherwise
     */
    User authenticateUser(String email, String password);
    
    /**
     * Update user profile
     * @param user User object with updated information
     * @return true if update successful, false otherwise
     */
    boolean updateUserProfile(User user);
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return User object if found, null otherwise
     */
    User getUserById(Long userId);
    
    /**
     * Get user by email
     * @param email User's email
     * @return User object if found, null otherwise
     */
    User getUserByEmail(String email);
    
    /**
     * Get all active users
     * @return List of active users
     */
    List<User> getAllActiveUsers();
    
    /**
     * Deactivate user account
     * @param userId User ID to deactivate
     * @return true if deactivation successful, false otherwise
     */
    boolean deactivateUser(Long userId);
    
    /**
     * Check if email is available for registration
     * @param email Email to check
     * @return true if email is available, false if already exists
     */
    boolean isEmailAvailable(String email);
    
    /**
     * Get all users (including inactive)
     * @return List of all users
     */
    List<User> getAllUsers();
    
    /**
     * Update user information
     * @param user User object with updated information
     * @return Updated User object if successful, null otherwise
     */
    User updateUser(User user);
}