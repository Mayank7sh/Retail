package com.example.Backend.PromotionAndDiscount.returns.service;
import com.example.Backend.PromotionAndDiscount.returns.model.ReturnRequest;
import com.example.Backend.PromotionAndDiscount.returns.model.ReturnStatus;

import java.util.List;

public interface ReturnRequestService {
    ReturnRequest createReturn(ReturnRequest returnRequest);
    ReturnRequest getReturn(Long returnId);
    List<ReturnRequest> getAllReturns();
    ReturnRequest updateReturn(Long returnId, ReturnRequest returnRequest);
    ReturnRequest updateStatus(Long returnId, ReturnStatus status);
    void deleteReturn(Long returnId);

}
