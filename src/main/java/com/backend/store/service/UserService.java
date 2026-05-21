package com.backend.store.service;

import com.backend.store.DTO.UserRequestDTO;
import com.backend.store.entity.User;
import com.backend.store.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(UserRequestDTO request) {

        // 🔹 Validation
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        // 🔹 Check duplicate user
        userRepository.findByUsername(request.getUsername())
                .ifPresent(u -> {
                    throw new IllegalArgumentException("Username already exists");
                });

        // 🔹 Role handling (default ROLE_USER)
        String role = (request.getRole() == null || request.getRole().isEmpty())
                ? "ROLE_USER"
                : formatRole(request.getRole());

        // 🔹 Create user
        User user = new User();
        user.setUsername(request.getUsername());

        // 🔥 IMPORTANT: Encrypt password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRoles(Set.of(role));

        return userRepository.save(user);
    }

    // 🔹 Helper method for role formatting
    private String formatRole(String role) {
        role = role.toUpperCase();
        if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }
        return role;
    }
}