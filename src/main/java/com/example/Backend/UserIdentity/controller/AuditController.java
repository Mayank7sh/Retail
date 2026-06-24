package com.example.Backend.UserIdentity.controller;

import com.example.Backend.UserIdentity.model.AuditLog;
import com.example.Backend.UserIdentity.model.User;
import com.example.Backend.UserIdentity.service.AuditLogService;
import com.example.Backend.UserIdentity.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditLogService auditLogService;
    private final UserService userService;

    public AuditController(AuditLogService auditLogService, UserService userService) {
        this.auditLogService = auditLogService;
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<List<AuditLog>> all() {
        return ResponseEntity.ok(auditLogService.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<AuditLog> create(@RequestParam Integer userId,
                                           @RequestParam String action,
                                           @RequestParam String entityType) {
        User u = userService.getById(userId);
        AuditLog a = auditLogService.save(u, action, entityType);
        return ResponseEntity.status(201).body(a);
    }
}
