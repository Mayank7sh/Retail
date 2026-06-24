package com.example.Backend.OrderManagement.OrderManagement.repository;

import com.example.Backend.OrderManagement.OrderManagement.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem,Long> {
    List<OrderItem> findByOrderOrderId(Long orderId);
}
