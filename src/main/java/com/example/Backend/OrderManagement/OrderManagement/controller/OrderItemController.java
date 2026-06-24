package com.example.Backend.OrderManagement.OrderManagement.controller;

import com.example.Backend.OrderManagement.OrderManagement.model.OrderItem;
import com.example.Backend.OrderManagement.OrderManagement.service.OrderItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order-items")
public class OrderItemController {
    @Autowired
    OrderItemService service;
    @PostMapping
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public OrderItem createOrderItem(@Valid @RequestBody OrderItem oi){
        return service.createOrderItem(oi);
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public List<OrderItem> getAllOrderItem(){

        return  service.getAllOrderItems();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public OrderItem getOrderItemById(@PathVariable Long id){

        return service.getOrderItemById(id);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public OrderItem updateOrderItem(@PathVariable Long id, @RequestBody OrderItem oi){
        return service.updateOrderItem(id,oi);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public String deleteOrderItem(@PathVariable Long id){
        service.deleteOrderItem(id);
        return "OrderItem Deleted Successfully!";
    }
}
