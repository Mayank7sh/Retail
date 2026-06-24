package com.example.Backend.PromotionAndDiscount.promotion.service;

import com.example.Backend.PromotionAndDiscount.promotion.model.Promotion;
import com.example.Backend.PromotionAndDiscount.promotion.model.PromotionStatus;
import com.example.Backend.PromotionAndDiscount.promotion.repository.PromotionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PromotionServiceImpl implements PromotionService {

    private final PromotionRepository promotionRepository;

    public PromotionServiceImpl(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    @Override
    public Promotion createPromotion(Promotion promotion) {
        return promotionRepository.save(promotion);
    }

    @Override
    public Promotion getPromotion(Long promotionId) {
        return promotionRepository.findById(promotionId).orElseThrow(() -> new RuntimeException("Promotion not found"));
    }

    @Override
    public List<Promotion> getAllPromotions() {
        return promotionRepository.findAll();
    }

    @Override
    public Promotion updatePromotion(Long promotionId, Promotion promotion) {
        Promotion existingPromotion = getPromotion(promotionId);

        existingPromotion.setName(promotion.getName());
        existingPromotion.setDiscountType(promotion.getDiscountType());
        existingPromotion.setDiscountValue(promotion.getDiscountValue());
        existingPromotion.setStartDate(promotion.getStartDate());
        existingPromotion.setEndDate(promotion.getEndDate());
        existingPromotion.setApplicationScope(promotion.getApplicationScope());
        existingPromotion.setStatus(promotion.getStatus());

        return promotionRepository.save(existingPromotion);
    }

    @Override
    public Promotion updateStatus(Long promotionId, PromotionStatus status) {
        Promotion promotion = promotionRepository.findById(promotionId).orElseThrow(() -> new RuntimeException("Promotion not found"));

        promotion.setStatus(status);
        return promotionRepository.save(promotion);
    }

    @Override
    public void deletePromotion(Long promotionId) {
        if (!promotionRepository.existsById(promotionId)) {
            throw new RuntimeException("Promotion not found");
        }
        promotionRepository.deleteById(promotionId);
    }
}
