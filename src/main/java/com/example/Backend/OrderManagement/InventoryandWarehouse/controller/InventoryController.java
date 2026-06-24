package com.example.Backend.OrderManagement.InventoryandWarehouse.controller;

import com.example.Backend.OrderManagement.InventoryandWarehouse.Service.InventoryServiceInt;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.InventoryRepository;
import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Inventory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    @Autowired
    InventoryServiceInt service;
    @PostMapping
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public Inventory createInventory(@RequestBody Inventory invent){

        return service.createInventory(invent);
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public List<Inventory> getAllInventory(){
        return service.getAllInventory();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public Inventory getInventorById(@PathVariable Long id){
        return service.getInventorById(id);
    }
    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public List<Inventory> getLowStockItems(){
        return service.getLowStockItems();
    }
    @GetMapping("/product/{productVariantId}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public List<Inventory> getInventoryByProduct(
            @PathVariable Long productVariantId) {

        return service.getInventoryByProduct(productVariantId);
    }

    @GetMapping("/location/{locationId}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public List<Inventory> getInventoryByLocation(
            @PathVariable Long locationId) {

        return service.getInventoryByLocation(locationId);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public Inventory updateInventory(@PathVariable Long id, @RequestBody Inventory invent){
        return service.updateInventory(id,invent);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('InventoryAnalyst','StoreManager','Admin')")
    public String deleteInventory(@PathVariable Long id){
        return service.deleteInventory(id);
    }
}
