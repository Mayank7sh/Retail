package com.example.Backend.PromotionAndDiscount.promotion.service;

import com.example.Backend.PromotionAndDiscount.promotion.model.LoyaltyAccount;
import com.example.Backend.PromotionAndDiscount.promotion.model.TierLevel;

import java.util.Optional;

public interface LoyaltyService {
    LoyaltyAccount createAccount(Integer customerId);
    LoyaltyAccount getAccount(Integer customerId);

    Optional<LoyaltyAccount> findAccount(Integer customerId);

    LoyaltyAccount addPoints(Integer customerId, int points);
    LoyaltyAccount redeemPoints(Integer customerId, int points);

    double getTierDiscountPercent(TierLevel tier);
}
