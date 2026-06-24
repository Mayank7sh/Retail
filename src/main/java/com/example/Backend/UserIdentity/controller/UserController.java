package com.example.Backend.UserIdentity.controller;

import com.example.Backend.UserIdentity.model.User;
import com.example.Backend.UserIdentity.model.UserStatus;
import com.example.Backend.UserIdentity.service.AuditLogService;
import com.example.Backend.UserIdentity.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AuditLogService auditLogService;

    public UserController(UserService userService, AuditLogService auditLogService) {
        this.userService = userService;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(userService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<User> getUser(@PathVariable Integer id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<User> updateStatus(@PathVariable Integer id, @RequestParam UserStatus status) {
        User u = userService.updateStatus(id, status);
        auditLogService.save(u, "STATUS_CHANGE", "User");
        return ResponseEntity.ok(u);
    }
}
