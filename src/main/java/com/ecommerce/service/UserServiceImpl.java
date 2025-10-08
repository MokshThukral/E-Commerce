package com.ecommerce.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.dao.UserDao;
import com.ecommerce.model.User;

/**
 * Implementation of UserService
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    @Override
    public User registerUser(User user) throws Exception {
        // Validate input
        validateUserForRegistration(user);
        
        // Check if email already exists
        if (userDao.emailExists(user.getEmail())) {
            throw new Exception("Email already exists: " + user.getEmail());
        }
        
        // Set default values
        user.setActive(true);
        
        // Save user and get generated ID
        Long userId = userDao.save(user);
        user.setUserId(userId);
        
        return user;
    }

    @Override
    public User authenticateUser(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        
        User user = userDao.findByEmail(email);
        if (user != null && user.isActive() && password.equals(user.getPassword())) {
            return user;
        }
        
        return null;
    }

    @Override
    public boolean updateUserProfile(User user) {
        if (user == null || user.getUserId() == null) {
            return false;
        }
        
        try {
            validateUserForUpdate(user);
            return userDao.update(user);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public User getUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return userDao.findById(userId);
    }

    @Override
    public User getUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return userDao.findByEmail(email);
    }

    @Override
    public List<User> getAllActiveUsers() {
        return userDao.findAllActive();
    }

    @Override
    public boolean deactivateUser(Long userId) {
        if (userId == null) {
            return false;
        }
        return userDao.delete(userId);
    }

    @Override
    public boolean isEmailAvailable(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return !userDao.emailExists(email);
    }

    /**
     * Validate user data for registration
     */
    private void validateUserForRegistration(User user) throws Exception {
        if (user == null) {
            throw new Exception("User object cannot be null");
        }
        
        if (user.getFirstName() == null || user.getFirstName().trim().isEmpty()) {
            throw new Exception("First name is required");
        }
        
        if (user.getLastName() == null || user.getLastName().trim().isEmpty()) {
            throw new Exception("Last name is required");
        }
        
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new Exception("Email is required");
        }
        
        if (!EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
            throw new Exception("Invalid email format");
        }
        
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            throw new Exception("Password must be at least 6 characters long");
        }
    }

    /**
     * Validate user data for update
     */
    private void validateUserForUpdate(User user) throws Exception {
        if (user == null) {
            throw new Exception("User object cannot be null");
        }
        
        if (user.getUserId() == null) {
            throw new Exception("User ID is required for update");
        }
        
        if (user.getFirstName() != null && user.getFirstName().trim().isEmpty()) {
            throw new Exception("First name cannot be empty");
        }
        
        if (user.getLastName() != null && user.getLastName().trim().isEmpty()) {
            throw new Exception("Last name cannot be empty");
        }
        
        if (user.getEmail() != null && !EMAIL_PATTERN.matcher(user.getEmail()).matches()) {
            throw new Exception("Invalid email format");
        }
    }
    
    @Override
    public List<User> getAllUsers() {
        return userDao.findAll();
    }
    
    @Override
    public User updateUser(User user) {
        try {
            validateUserForUpdate(user);
            boolean updated = userDao.update(user);
            return updated ? user : null;
        } catch (Exception e) {
            System.err.println("Error updating user: " + e.getMessage());
            return null;
        }
    }
}