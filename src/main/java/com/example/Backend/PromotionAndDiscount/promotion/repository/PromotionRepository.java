package com.example.Backend.PromotionAndDiscount.promotion.repository;

import com.example.Backend.PromotionAndDiscount.promotion.model.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long>{

}
