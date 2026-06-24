package com.example.Backend.OrderManagement.OrderManagement.service;

import com.example.Backend.OrderManagement.OrderManagement.enums.OrderStatus;
import com.example.Backend.OrderManagement.OrderManagement.model.Order;

import java.util.List;

public interface OrderServiceInt {
    Order createOrder(Order order);
    List<Order> getAllOrders();
    Order getOrderById(Long id);
    Order updateOrder(Long id, Order order);
    Order updateOrderStatus(Long id, OrderStatus status);
    void deleteOrder(Long id);
    List<Order> getOrdersByCustomer(Integer customerId);
    List<Order> getOrdersByStatus(String status);
}
