package com.example.Backend.PromotionAndDiscount.returns.repository;


import com.example.Backend.PromotionAndDiscount.returns.model.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long>{
}
