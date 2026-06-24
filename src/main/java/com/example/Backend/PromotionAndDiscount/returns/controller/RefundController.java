package com.example.Backend.PromotionAndDiscount.returns.controller;

import java.util.List;

import jakarta.validation.Valid;
import com.example.Backend.PromotionAndDiscount.returns.model.Refund;
import com.example.Backend.PromotionAndDiscount.returns.model.RefundStatus;
import com.example.Backend.PromotionAndDiscount.returns.service.RefundService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/refunds")
public class RefundController {
    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public Refund createRefund(@Valid @RequestBody Refund refund){
        return refundService.createRefund(refund);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public Refund getRefund(@PathVariable Long id){
        return refundService.getRefund(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public List<Refund> getAllRefunds(){
        return refundService.getAllRefunds();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public Refund updateRefund(@Valid @PathVariable Long id, @RequestBody Refund refund){
        return refundService.updateRefund(id, refund);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public Refund updateStatus(@PathVariable Long id, @RequestParam RefundStatus status){
        return refundService.updateStatus(id,status);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteRefund(@PathVariable Long id){
        refundService.deleteRefund(id);
    }
}
