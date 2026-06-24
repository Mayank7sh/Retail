package com.example.Backend.PromotionAndDiscount.promotion.service;
import com.example.Backend.PromotionAndDiscount.promotion.model.Promotion;
import com.example.Backend.PromotionAndDiscount.promotion.model.PromotionStatus;

import java.util.List;


public interface PromotionService {
    Promotion createPromotion(Promotion promotion);
    Promotion getPromotion(Long promotionId);
    List<Promotion> getAllPromotions();
    Promotion updatePromotion(Long promotionId, Promotion promotion);
    Promotion updateStatus(Long promotionId, PromotionStatus status);
    void deletePromotion(Long promotionId);
}
