package com.foodlink.service;

import com.foodlink.entity.Role;
import com.foodlink.entity.User;
import com.foodlink.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service

public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private LocationService locationService;

    public User registerUser(User user, double latitude, double longitude) {
        // In a real app we'd hash the password here (e.g., BCrypt)
        User savedUser = userRepository.save(user);
        locationService.saveUserLocation(savedUser, latitude, longitude);
        return savedUser;
    }

    public Optional<User> authenticate(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            return userOpt;
        }
        return Optional.empty();
    }
    
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }
}

