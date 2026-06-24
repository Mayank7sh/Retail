package com.example.Backend.PromotionAndDiscount.promotion.service;

import com.example.Backend.PromotionAndDiscount.promotion.model.LoyaltyAccount;
import com.example.Backend.PromotionAndDiscount.promotion.model.TierLevel;
import com.example.Backend.PromotionAndDiscount.promotion.repository.LoyaltyAccountRepository;
import com.example.Backend.UserIdentity.model.User;
import com.example.Backend.UserIdentity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoyaltyServiceImpl implements LoyaltyService {

    private final LoyaltyAccountRepository loyaltyAccountRepository;
    private final UserRepository userRepository;

    @Value("${loyalty.tier.silver.min:100}")
    private int silverMin;

    @Value("${loyalty.tier.gold.min:1000}")
    private int goldMin;

    @Value("${loyalty.tier.platinum.min:10000}")
    private int platinumMin;

    @Value("${loyalty.discount.bronze:0}")
    private double bronzeDiscount;

    @Value("${loyalty.discount.silver:2}")
    private double silverDiscount;

    @Value("${loyalty.discount.gold:5}")
    private double goldDiscount;

    @Value("${loyalty.discount.platinum:10}")
    private double platinumDiscount;

    public LoyaltyServiceImpl(LoyaltyAccountRepository loyaltyAccountRepository,UserRepository userRepository) {
        this.loyaltyAccountRepository = loyaltyAccountRepository;
        this.userRepository = userRepository;
    }

    @Override
    public LoyaltyAccount createAccount(Integer customerId) {
        if (loyaltyAccountRepository.findByCustomer_Id(customerId).isPresent()) {
            throw new RuntimeException("Loyalty account already exists for this customer");
        }
        User customer = userRepository.findById(customerId).orElseThrow(() -> new RuntimeException("User not found"));
        LoyaltyAccount account = new LoyaltyAccount();
        account.setCustomer(customer);
        account.setPointsBalance(0);
        account.setTierLevel(TierLevel.BRONZE);
        return loyaltyAccountRepository.save(account);
    }

    @Override
    public LoyaltyAccount getAccount(Integer customerId) {
        return loyaltyAccountRepository.findByCustomer_Id(customerId).orElseThrow(() -> new RuntimeException("Loyalty account not found"));
    }

    @Override
    public Optional<LoyaltyAccount> findAccount(Integer customerId) {
        return loyaltyAccountRepository.findByCustomer_Id(customerId);
    }

    @Override
    public LoyaltyAccount addPoints(Integer customerId, int points) {
        LoyaltyAccount account = getAccount(customerId);
        int newBalance = account.getPointsBalance() + points;
        account.setPointsBalance(newBalance);
        account.setTierLevel(calculateTier(newBalance));
        return loyaltyAccountRepository.save(account);
    }

    @Override
    public LoyaltyAccount redeemPoints(Integer customerId, int points) {
        LoyaltyAccount account = getAccount(customerId);
        if (account.getPointsBalance() < points) {
            throw new RuntimeException("Insufficient loyalty points");
        }
        int newBalance = account.getPointsBalance() - points;
        account.setPointsBalance(newBalance);
        account.setTierLevel(calculateTier(newBalance));
        return loyaltyAccountRepository.save(account);
    }


    @Override
    public double getTierDiscountPercent(TierLevel tier) {
        switch (tier) {
            case PLATINUM: return platinumDiscount;
            case GOLD:     return goldDiscount;
            case SILVER:   return silverDiscount;
            default:       return bronzeDiscount;
        }
    }


    private TierLevel calculateTier(int points) {
        if (points >= platinumMin) return TierLevel.PLATINUM;
        if (points >= goldMin)     return TierLevel.GOLD;
        if (points >= silverMin)   return TierLevel.SILVER;
        return TierLevel.BRONZE;
    }
}
