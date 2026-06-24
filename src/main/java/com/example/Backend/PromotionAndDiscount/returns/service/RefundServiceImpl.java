package com.example.Backend.PromotionAndDiscount.returns.service;

import com.example.Backend.OrderManagement.OrderManagement.model.Order;
import com.example.Backend.PromotionAndDiscount.returns.model.Refund;
import com.example.Backend.PromotionAndDiscount.returns.model.RefundStatus;
import com.example.Backend.PromotionAndDiscount.returns.repository.RefundRepository;
import com.example.Backend.PromotionAndDiscount.returns.model.ReturnRequest;
import com.example.Backend.PromotionAndDiscount.returns.repository.ReturnRequestRepository;
import com.example.Backend.NotificationRetailAnalysis.Notifications.service.NotificationService;
import com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification;
import com.example.Backend.UserIdentity.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RefundServiceImpl implements RefundService {

    private final RefundRepository refundRepository;
    private final ReturnRequestRepository returnRequestRepository;
    private final NotificationService notificationService;

    public RefundServiceImpl(RefundRepository refundRepository, ReturnRequestRepository returnRequestRepository, NotificationService notificationService) {
        this.refundRepository = refundRepository;
        this.returnRequestRepository = returnRequestRepository;
        this.notificationService = notificationService;
    }

    @Override
    public Refund createRefund(Refund refund) {
        Long returnId = refund.getReturnRequest().getReturnId();

        ReturnRequest returnRequest = returnRequestRepository.findById(returnId).orElseThrow(() -> new RuntimeException("Return Request not found"));

        refund.setReturnRequest(returnRequest);

        if (refund.getRefundAmount() == null || refund.getRefundAmount() <= 0) {
            Order order = returnRequest.getOrder();
            if (order != null && order.getTotalAmount() != null && order.getTotalAmount() > 0) {
                refund.setRefundAmount(order.getTotalAmount());
            } else {
                throw new RuntimeException(
                        "Cannot auto-calculate refund: linked order has no total amount. " +
                                "Please provide refundAmount explicitly.");
            }
        }

        Refund saved = refundRepository.save(refund);
        try {
            User customer = saved.getReturnRequest() != null ? saved.getReturnRequest().getCustomer() : null;
            if (customer != null) {
                String msg = String.format("Refund #%d created for return #%d. Amount: %.2f", saved.getRefundId(), returnId, saved.getRefundAmount());
                notificationService.sendNotification(customer, msg, com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification.Category.RETURNS);
            }
        } catch (Exception ignored) {}
        return saved;
    }

    @Override
    public Refund getRefund(Long refundId) {
        return refundRepository.findById(refundId).orElseThrow(() -> new RuntimeException("Refund not found"));
    }

    @Override
    public List<Refund> getAllRefunds() {
        return refundRepository.findAll();
    }

    @Override
    public Refund updateRefund(Long refundId, Refund refund) {
        Refund existingRefund = getRefund(refundId);
        existingRefund.setRefundAmount(refund.getRefundAmount());
        existingRefund.setRefundMethod(refund.getRefundMethod());
        existingRefund.setProcessedDate(refund.getProcessedDate());
        existingRefund.setStatus(refund.getStatus());
        return refundRepository.save(existingRefund);
    }

    @Override
    public Refund updateStatus(Long refundId, RefundStatus status) {
        Refund refund = refundRepository.findById(refundId).orElseThrow(() -> new RuntimeException("Refund not found"));

        refund.setStatus(status);
        Refund saved = refundRepository.save(refund);
        try {
            User customer = saved.getReturnRequest() != null ? saved.getReturnRequest().getCustomer() : null;
            if (customer != null) {
                String msg = String.format("Refund #%d status changed to %s", refundId, status);
                notificationService.sendNotification(customer, msg, com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification.Category.RETURNS);
            }
        } catch (Exception ignored) {}
        return saved;
    }

    @Override
    public void deleteRefund(Long refundId) {
        if (!refundRepository.existsById(refundId)) {
            throw new RuntimeException("Refund not found");
        }
        refundRepository.deleteById(refundId);
    }
}