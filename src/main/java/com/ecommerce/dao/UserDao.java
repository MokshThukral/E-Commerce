package com.ecommerce.dao;

import java.util.List;

import com.ecommerce.model.User;

/**
 * Data Access Object interface for User entity
 */
public interface UserDao {
    
    /**
     * Save a new user to the database
     * @param user User object to save
     * @return Generated user ID
     */
    Long save(User user);
    
    /**
     * Update an existing user
     * @param user User object with updated information
     * @return true if update was successful, false otherwise
     */
    boolean update(User user);
    
    /**
     * Delete a user by ID
     * @param userId ID of the user to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean delete(Long userId);
    
    /**
     * Find a user by ID
     * @param userId ID of the user to find
     * @return User object if found, null otherwise
     */
    User findById(Long userId);
    
    /**
     * Find a user by email
     * @param email Email of the user to find
     * @return User object if found, null otherwise
     */
    User findByEmail(String email);
    
    /**
     * Get all users
     * @return List of all users
     */
    List<User> findAll();
    
    /**
     * Get all active users
     * @return List of active users
     */
    List<User> findAllActive();
    
    /**
     * Check if email exists in the database
     * @param email Email to check
     * @return true if email exists, false otherwise
     */
    boolean emailExists(String email);
}