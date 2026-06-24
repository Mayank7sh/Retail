package com.example.Backend.PromotionAndDiscount.returns.service;

import com.example.Backend.PromotionAndDiscount.returns.model.Refund;
import com.example.Backend.PromotionAndDiscount.returns.model.RefundMethod;
import com.example.Backend.PromotionAndDiscount.returns.model.RefundStatus;
import com.example.Backend.PromotionAndDiscount.returns.model.ReturnRequest;
import com.example.Backend.PromotionAndDiscount.returns.model.ReturnStatus;
import com.example.Backend.PromotionAndDiscount.returns.repository.RefundRepository;
import com.example.Backend.PromotionAndDiscount.returns.repository.ReturnRequestRepository;
import com.example.Backend.NotificationRetailAnalysis.Notifications.service.NotificationService;
import com.example.Backend.UserIdentity.model.User;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReturnRequestServiceImpl implements ReturnRequestService {

    private final ReturnRequestRepository returnRequestRepository;
    private final RefundRepository refundRepository;
    private final NotificationService notificationService;

    public ReturnRequestServiceImpl(ReturnRequestRepository returnRequestRepository, RefundRepository refundRepository, NotificationService notificationService) {
        this.returnRequestRepository = returnRequestRepository;
        this.refundRepository = refundRepository;
        this.notificationService = notificationService;
    }

    public ReturnRequest createReturn(ReturnRequest returnRequest) {
        ReturnRequest saved = returnRequestRepository.save(returnRequest);
        try {
            User customer = saved.getCustomer();
            if (customer != null) {
                String msg = String.format("Your return request #%d has been created with status %s", saved.getReturnId(), saved.getStatus());
                notificationService.sendNotification(customer, msg, com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification.Category.RETURNS);
            }
        } catch (Exception ignored) {}
        return saved;
    }

    public ReturnRequest getReturn(Long returnId) {
        return returnRequestRepository.findById(returnId).orElseThrow(() -> new RuntimeException("Return request not found"));
    }

    public List<ReturnRequest> getAllReturns() {
        return returnRequestRepository.findAll();
    }

    public ReturnRequest updateReturn(Long returnId, ReturnRequest returnRequest) {
        ReturnRequest existing = getReturn(returnId);
        existing.setOrder(returnRequest.getOrder());
        existing.setCustomer(returnRequest.getCustomer());
        existing.setReason(returnRequest.getReason());
        existing.setReturnDate(returnRequest.getReturnDate());
        existing.setStatus(returnRequest.getStatus());
        return returnRequestRepository.save(existing);
    }

    public ReturnRequest updateStatus(Long returnId, ReturnStatus status) {
        ReturnRequest returnRequest = returnRequestRepository.findById(returnId).orElseThrow(() -> new RuntimeException("Return Request not found"));

        returnRequest.setStatus(status);
        ReturnRequest saved = returnRequestRepository.save(returnRequest);

        try {
            User customer = saved.getCustomer();
            if (customer != null) {
                String statusMsg = String.format("Your return request #%d status changed to %s", returnId, status);
                notificationService.sendNotification(customer, statusMsg, com.example.Backend.NotificationRetailAnalysis.Notifications.model.Notification.Category.RETURNS);
            }
        } catch (Exception ignored) {}

        if (status == ReturnStatus.APPROVED) {
            boolean refundAlreadyExists = refundRepository.findByReturnRequest_ReturnId(returnId).isPresent();

            if (!refundAlreadyExists) {
                try {
                    Refund refund = new Refund();
                    refund.setReturnRequest(saved);
                    refund.setRefundMethod(RefundMethod.CASH);
                    refund.setProcessedDate(LocalDate.now());
                    refund.setStatus(RefundStatus.PENDING);

                    double orderTotal = saved.getOrder().getTotalAmount() != null
                            ? saved.getOrder().getTotalAmount()
                            : 0.0;

                    refund.setRefundAmount(orderTotal);
                    refundRepository.save(refund);
                } catch (Exception ignored) {}
            }
        }

        return saved;
    }

    public void deleteReturn(Long returnId) {
        if (!returnRequestRepository.existsById(returnId)) {
            throw new RuntimeException("Return request not found");
        }
        returnRequestRepository.deleteById(returnId);
    }
}