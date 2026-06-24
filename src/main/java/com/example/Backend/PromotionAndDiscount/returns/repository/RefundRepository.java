package com.example.Backend.PromotionAndDiscount.returns.repository;

import com.example.Backend.PromotionAndDiscount.returns.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {

    Optional<Refund> findByReturnRequest_ReturnId(Long returnId);
}
