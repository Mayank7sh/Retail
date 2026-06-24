package com.example.Backend.PromotionAndDiscount.promotion.controller;

import com.example.Backend.PromotionAndDiscount.promotion.model.LoyaltyAccount;
import com.example.Backend.PromotionAndDiscount.promotion.service.LoyaltyService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.Backend.UserIdentity.repository.UserRepository;
import com.example.Backend.UserIdentity.model.User;

@RestController
@RequestMapping("/loyalty")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;
    private final UserRepository userRepository;

    public LoyaltyController(LoyaltyService loyaltyService, UserRepository userRepository) {
        this.loyaltyService = loyaltyService;
        this.userRepository = userRepository;
    }

    @PostMapping("/create/{customerId}")
    @PreAuthorize("hasAnyRole('Marketing','Admin')")
    public LoyaltyAccount createAccount(@PathVariable Integer customerId) {
        return loyaltyService.createAccount(customerId);
    }

    @GetMapping("/{customerId}")
    @PreAuthorize("isAuthenticated()")
    public LoyaltyAccount getAccount(@PathVariable Integer customerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // Admin or Marketing can view any
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin") || a.getAuthority().equals("ROLE_Marketing"))) {
            return loyaltyService.getAccount(customerId);
        }
        // Customer can view their own account only
        String principal = (auth.getPrincipal() instanceof String) ? (String) auth.getPrincipal() : null;
        if (principal != null) {
            User u = userRepository != null ? userRepository.findByEmail(principal).orElse(null) : null;
            if (u != null && u.getId() != null && u.getId().equals(customerId)) {
                return loyaltyService.getAccount(customerId);
            }
        }
        throw new SecurityException("Forbidden: not owner or privileged role");
    }

    @PostMapping("/{customerId}/add-points/{points}")
    @PreAuthorize("hasAnyRole('Marketing','Admin')")
    public LoyaltyAccount addPoints(@PathVariable Integer customerId, @PathVariable int points) {
        return loyaltyService.addPoints(customerId, points);
    }

    @PostMapping("/{customerId}/redeem-points/{points}")
    @PreAuthorize("isAuthenticated()")
    public LoyaltyAccount redeemPoints(@PathVariable Integer customerId, @PathVariable int points) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // Admin allowed
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return loyaltyService.redeemPoints(customerId, points);
        }
        // Customer can redeem only for own account
        String principal = (auth.getPrincipal() instanceof String) ? (String) auth.getPrincipal() : null;
        if (principal != null) {
            User u = userRepository != null ? userRepository.findByEmail(principal).orElse(null) : null;
            if (u != null && u.getId() != null && u.getId().equals(customerId)) {
                return loyaltyService.redeemPoints(customerId, points);
            }
        }
        throw new SecurityException("Forbidden: not owner or admin");
    }
}
