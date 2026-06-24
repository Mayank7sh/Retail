package com.example.Backend.PromotionAndDiscount.returns.controller;

import jakarta.validation.Valid;
import com.example.Backend.PromotionAndDiscount.promotion.model.Promotion;
import com.example.Backend.PromotionAndDiscount.promotion.model.PromotionStatus;
import com.example.Backend.PromotionAndDiscount.returns.model.ReturnRequest;
import com.example.Backend.PromotionAndDiscount.returns.model.ReturnStatus;
import com.example.Backend.PromotionAndDiscount.returns.service.ReturnRequestService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/returns")
public class ReturnRequestController {
    private final ReturnRequestService returnRequestService;

    public ReturnRequestController(ReturnRequestService returnRequestService) {
        this.returnRequestService = returnRequestService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('Customer','Admin')")
    public ReturnRequest createReturn(@Valid @RequestBody ReturnRequest returnRequest){
        return returnRequestService.createReturn(returnRequest);
    }

    @GetMapping("/{id}")
    public ReturnRequest getReturn(@PathVariable Long id){
        return returnRequestService.getReturn(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public List<ReturnRequest> getAllReturn(){
        return returnRequestService.getAllReturns();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public ReturnRequest updateReturn(@Valid @PathVariable Long id,@RequestBody ReturnRequest returnRequest){
        return returnRequestService.updateReturn(id,returnRequest);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public ReturnRequest updateStatus(@PathVariable Long id, @RequestParam ReturnStatus status){
        return returnRequestService.updateStatus(id,status);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteReturn(@PathVariable Long id){
        returnRequestService.deleteReturn(id);
    }
}
