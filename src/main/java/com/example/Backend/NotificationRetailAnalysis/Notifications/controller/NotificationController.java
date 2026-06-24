package com.example.Backend.NotificationRetailAnalysis.Notifications.controller;

import com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification;
import com.example.Backend.NotificationRetailAnalysis.Notifications.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.Backend.UserIdentity.repository.UserRepository;
import com.example.Backend.UserIdentity.model.User;

import java.util.List;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService service;
    @Autowired
    private UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('Marketing','Admin')")
    public String sendMsg(@RequestBody Notification notification) {
        return service.sendMsg(notification);
    }

    @GetMapping("/{uId}")
    @PreAuthorize("isAuthenticated()")
    public List<Notification> getAllMsg(@PathVariable Integer uId) {
        // allow Admin to fetch any user's notifications
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return service.getAllMsg(uId);
        }

        // map principal (email) to user id and verify owner
        String principal = (auth.getPrincipal() instanceof String) ? (String) auth.getPrincipal() : null;
        if (principal != null) {
            User u = userRepository.findByEmail(principal).orElse(null);
            if (u != null && u.getId() != null && u.getId().equals(uId)) {
                return service.getAllMsg(uId);
            }
        }

        throw new SecurityException("Forbidden: not owner or admin");
    }

    @PatchMapping("/markRead/{notificationId}")
    @PreAuthorize("isAuthenticated()")
    public String markRead(@PathVariable Long notificationId) {
        // Only owner of notification or Admin can mark
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return service.markRead(notificationId);
        }
        String principal = (auth.getPrincipal() instanceof String) ? (String) auth.getPrincipal() : null;
        if (principal != null) {
            User u = userRepository.findByEmail(principal).orElse(null);
            if (u != null && service.isOwner(notificationId, u.getId())) {
                return service.markRead(notificationId);
            }
        }
        throw new SecurityException("Forbidden: not owner or admin");
    }


    @PatchMapping("/markDismiss/{notificationId}")
    @PreAuthorize("isAuthenticated()")
    public String markDismiss(@PathVariable Long notificationId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return service.markDismiss(notificationId);
        }
        String principal = (auth.getPrincipal() instanceof String) ? (String) auth.getPrincipal() : null;
        if (principal != null) {
            User u = userRepository.findByEmail(principal).orElse(null);
            if (u != null && service.isOwner(notificationId, u.getId())) {
                return service.markDismiss(notificationId);
            }
        }
        throw new SecurityException("Forbidden: not owner or admin");
    }

    @GetMapping("/unread/{uId}")
    @PreAuthorize("isAuthenticated()")
    public List<Notification> getUnread(@PathVariable Integer uId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return service.getUnread(uId);
        }
        String principal = (auth.getPrincipal() instanceof String) ? (String) auth.getPrincipal() : null;
        if (principal != null) {
            User u = userRepository.findByEmail(principal).orElse(null);
            if (u != null && u.getId() != null && u.getId().equals(uId)) {
                return service.getUnread(uId);
            }
        }
        throw new SecurityException("Forbidden: not owner or admin");
    }


    @DeleteMapping("/{notificationId}")
    @PreAuthorize("hasRole('Admin')")
    public String deleteMsg(@PathVariable Long notificationId) {
        return service.deleteMsg(notificationId);
    }


    @GetMapping("/unreadCount/{uId}")
    @PreAuthorize("isAuthenticated()")
    public int countUnread(@PathVariable Integer uId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return service.countUnread(uId);
        }
        String principal = (auth.getPrincipal() instanceof String) ? (String) auth.getPrincipal() : null;
        if (principal != null) {
            User u = userRepository.findByEmail(principal).orElse(null);
            if (u != null && u.getId() != null && u.getId().equals(uId)) {
                return service.countUnread(uId);
            }
        }
        throw new SecurityException("Forbidden: not owner or admin");
    }
}
