package com.example.Backend.PromotionAndDiscount.returns.service;

import com.example.Backend.PromotionAndDiscount.returns.model.Refund;
import com.example.Backend.PromotionAndDiscount.returns.model.RefundStatus;

import java.util.List;

public interface RefundService {
    Refund createRefund(Refund refund);
    Refund getRefund(Long refundId);
    List<Refund> getAllRefunds();
    Refund updateRefund(Long refundId, Refund refund);
    Refund updateStatus(Long refundId, RefundStatus status);
    void deleteRefund(Long refundId);
}
