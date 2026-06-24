package com.example.Backend.UserIdentity.controller;

import com.example.Backend.UserIdentity.model.User;
import com.example.Backend.UserIdentity.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import com.example.Backend.UserIdentity.utils.JwtUtil;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody Map<String, String> req) {
        User user = authService.register(req);
        return ResponseEntity.status(201).body(user);
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> req) {
        User user = authService.login(req);
        String token = jwtUtil.generateToken(user);
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        Map<String, Object> m = new HashMap<>();
        Object principal = authentication.getPrincipal();
        m.put("email", principal instanceof String ? (String) principal : principal.toString());
        // extract first role without ROLE_ prefix if present
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a != null && !a.isBlank())
                .findFirst()
                .map(r -> r.replaceFirst("^ROLE_", ""))
                .orElse(null);
        m.put("role", role);
        return ResponseEntity.ok(m);
    }
}
