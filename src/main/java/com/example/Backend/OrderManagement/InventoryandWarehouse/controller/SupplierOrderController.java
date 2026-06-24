package com.example.Backend.OrderManagement.InventoryandWarehouse.controller;

import com.example.Backend.OrderManagement.InventoryandWarehouse.Service.SupplierOrderServiceInt;
import com.example.Backend.OrderManagement.InventoryandWarehouse.enums.SupplierOrderStatus;
import com.example.Backend.OrderManagement.InventoryandWarehouse.model.SupplierOrder;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.SupplierOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/supplier-orders")
public class SupplierOrderController {

    @Autowired
    SupplierOrderServiceInt service;

    @PostMapping
    @PreAuthorize("hasAnyRole('InventoryAnalyst','Admin')")
    public SupplierOrder createSupplierOrder(@RequestBody SupplierOrder so) {
        return service.createSupplierOrder(so);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('InventoryAnalyst','Admin')")
    public List<SupplierOrder> getAllSupplierOrders() {
        return service.getAllSupplierOrders();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','Admin')")
    public SupplierOrder getSupplierOrderById(@PathVariable Long id) {
        return service.getSupplierOrderById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','Admin')")
    public SupplierOrder updateSupplierOrder(@PathVariable Long id, @RequestBody SupplierOrder so) {
        return service.updateSupplierOrder(id,so);
    }

    @PatchMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','Admin')")
    public SupplierOrder receiveSupplierOrder(@PathVariable Long id) {
        return service.receiveSupplierOrder(id);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','Admin')")
    public SupplierOrder cancelSupplierOrder(@PathVariable Long id) {
        return service.cancelSupplierOrder(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','Admin')")
    public String deleteSupplierOrder(@PathVariable Long id) {
        return service.deleteSupplierOrder(id);
    }
}
