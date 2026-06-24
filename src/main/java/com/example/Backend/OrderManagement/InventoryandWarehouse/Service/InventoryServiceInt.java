package com.example.Backend.OrderManagement.InventoryandWarehouse.Service;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Inventory;

import java.util.List;

public interface InventoryServiceInt {
    Inventory createInventory(Inventory invent);
    List<Inventory> getAllInventory();
    Inventory getInventorById(Long id);
    List<Inventory> getLowStockItems();
    Inventory updateInventory(Long id, Inventory invent);
    String deleteInventory(Long id);
    List<Inventory> getInventoryByProduct(Long productVariantId);
    List<Inventory> getInventoryByLocation(Long locationId);
}
