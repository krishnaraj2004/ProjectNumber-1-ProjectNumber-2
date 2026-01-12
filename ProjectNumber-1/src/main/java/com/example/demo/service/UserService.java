package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service class for User operations.
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public boolean exists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public void register(String username, String email, String password) {
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(password);
        u.setVerified(true);
        userRepository.save(u);
    }

    public boolean login(String email, String password) {
        return userRepository.findByEmail(email)
                .map(u -> u.getPassword().equals(password))
                .orElse(false);
    }

    public boolean isEmailValid(String email) {
        return email != null && email.contains("@");
    }

    /**
     * Get user by email.
     * 
     * @param email The user's email
     * @return Optional User if found
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Get user by ID.
     * 
     * @param id The user's ID
     * @return Optional User if found
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
}