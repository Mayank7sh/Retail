package com.example.Backend.PromotionAndDiscount.promotion.repository;

import com.example.Backend.PromotionAndDiscount.promotion.model.LoyaltyAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoyaltyAccountRepository extends JpaRepository<LoyaltyAccount, Long> {
    Optional<LoyaltyAccount> findByCustomer_Id(Integer customerId);
}
