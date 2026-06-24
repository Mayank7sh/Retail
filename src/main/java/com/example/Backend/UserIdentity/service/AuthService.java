package com.example.Backend.UserIdentity.service;

import com.example.Backend.UserIdentity.model.User;
import com.example.Backend.UserIdentity.model.UserRole;
import com.example.Backend.UserIdentity.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(Map<String, String> req) {
        if (userRepository.findByEmail(req.get("email")).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        User u = new User();
        u.setName(req.get("name"));
        u.setEmail(req.get("email"));
        u.setPhone(req.get("phone"));
        if (req.get("storeId") != null) {
            u.setStoreId(Integer.parseInt(req.get("storeId")));
        }
        String role = req.get("role");
        if (role != null && !role.isBlank()) {
            try { u.setRole(UserRole.valueOf(role)); }
            catch (IllegalArgumentException e) { u.setRole(UserRole.Customer); }
        } else {
            u.setRole(UserRole.Customer);
        }
        u.setPasswordHash(passwordEncoder.encode(req.get("password")));
        return userRepository.save(u);
    }

    public User login(Map<String, String> req) {
        User u = userRepository.findByEmail(req.get("email"))
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(req.get("password"), u.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        u.setLastLogin(LocalDateTime.now());
        return userRepository.save(u);
    }
}
