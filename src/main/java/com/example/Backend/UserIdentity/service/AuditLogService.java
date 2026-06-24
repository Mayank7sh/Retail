package com.example.Backend.UserIdentity.service;

import com.example.Backend.UserIdentity.model.AuditLog;
import com.example.Backend.UserIdentity.model.User;
import com.example.Backend.UserIdentity.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog save(User user, String action, String entityType) {
        AuditLog a = new AuditLog();
        a.setUser(user);
        a.setAction(action);
        a.setEntityType(entityType);
        return auditLogRepository.save(a);
    }

    public List<AuditLog> findAll() {
        return auditLogRepository.findAll();
    }
}
