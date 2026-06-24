package com.example.Backend.PromotionAndDiscount.promotion.controller;
import jakarta.validation.Valid;
import com.example.Backend.PromotionAndDiscount.promotion.model.Promotion;
import com.example.Backend.PromotionAndDiscount.promotion.model.PromotionStatus;
import com.example.Backend.PromotionAndDiscount.promotion.service.PromotionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/promotions")
public class PromotionController {
    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService){
        this.promotionService=promotionService;
    }

   @PostMapping
   @PreAuthorize("hasAnyRole('Marketing','Admin')")
   public Promotion createPromotion(@Valid @RequestBody Promotion promotion){
       return promotionService.createPromotion(promotion);
   }
   @GetMapping("/{id}")
    public Promotion getPromotion(@PathVariable Long id){
        return promotionService.getPromotion(id);
    }

    @GetMapping
    public  List<Promotion> getAllpromotions(){
        return promotionService.getAllPromotions();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Marketing','Admin')")
    public Promotion updatePromotion(@Valid @PathVariable Long id, @RequestBody Promotion promotion){
        return promotionService.updatePromotion(id, promotion);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('Marketing','Admin')")
    public Promotion updateStatus(@PathVariable Long id, @RequestParam PromotionStatus status){
        return promotionService.updateStatus(id,status);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Marketing','Admin')")
    public void deletePromotion(@PathVariable Long id){
        promotionService.deletePromotion(id);
    }
}