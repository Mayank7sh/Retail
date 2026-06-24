package com.example.Backend.OrderManagement.OrderManagement.controller;

import com.example.Backend.OrderManagement.OrderManagement.enums.OrderStatus;
import com.example.Backend.OrderManagement.OrderManagement.model.Order;
import com.example.Backend.OrderManagement.OrderManagement.model.OrderItem;
import com.example.Backend.OrderManagement.OrderManagement.service.OrderItemService;
import com.example.Backend.OrderManagement.OrderManagement.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService service;

    @Autowired
    private OrderItemService orderItemService;

    @PostMapping
    @PreAuthorize("hasAnyRole('Customer','Admin')")
    public Order createOrder(@RequestBody Order order) {
        return service.createOrder(order);
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return service.getAllOrders();
    }

    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id) {
        return service.getOrderById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<Order> getOrdersByCustomer(@PathVariable Integer customerId) {
        return service.getOrdersByCustomer(customerId);
    }

    @GetMapping("/status/{status}")
    public List<Order> getOrdersByStatus(@PathVariable String status) {
        return service.getOrdersByStatus(status);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Ops','Admin')")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @RequestBody Order order) {
        return ResponseEntity.ok(service.updateOrder(id, order));
    }

    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Order confirmOrder(@PathVariable Long id) {
        return service.updateOrderStatus(id, OrderStatus.Confirmed);
    }

    @PatchMapping("/{id}/pack")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Order packOrder(@PathVariable Long id) {
        return service.updateOrderStatus(id, OrderStatus.Packed);
    }

    @PatchMapping("/{id}/ship")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Order shipOrder(@PathVariable Long id) {
        return service.updateOrderStatus(id, OrderStatus.Shipped);
    }

    @PatchMapping("/{id}/deliver")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Order deliverOrder(@PathVariable Long id) {
        return service.updateOrderStatus(id, OrderStatus.Delivered);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Order cancelOrder(@PathVariable Long id) {
        return service.updateOrderStatus(id, OrderStatus.Cancelled);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public String deleteOrder(@PathVariable Long id) {
        service.deleteOrder(id);
        return "Deleted Successfully";
    }

    @GetMapping("/{id}/items")
    public List<OrderItem> getOrderItems(@PathVariable Long id) {
        return orderItemService.getItemsByOrderId(id);
    }
}
