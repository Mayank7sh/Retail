package com.example.Backend.OrderManagement.OrderManagement.service;

import com.example.Backend.OrderManagement.OrderManagement.model.OrderItem;

import java.util.List;

public interface OrderItemServiceInt {
    public OrderItem createOrderItem(OrderItem item);
    public List<OrderItem> getAllOrderItems();
    public OrderItem getOrderItemById(Long id);
    public OrderItem updateOrderItem(Long id, OrderItem item);
    public void deleteOrderItem(Long id);
    public List<OrderItem> getItemsByOrderId(Long orderId);
}
