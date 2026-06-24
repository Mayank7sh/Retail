package com.example.Backend.OrderManagement.InventoryandWarehouse.Service;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Inventory;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryService implements InventoryServiceInt {

    private final InventoryRepository repository;

    public InventoryService(InventoryRepository repository) {
        this.repository = repository;
    }

    public Inventory createInventory(Inventory invent) {
        if (invent.getQuantityOnHand() < 0) {
            throw new RuntimeException("Quantity cannot be negative");
        }
        if (invent.getQuantityReserved() > invent.getQuantityOnHand()) {
            throw new RuntimeException("Reserved quantity cannot exceed available quantity");
        }
        return repository.save(invent);
    }

    public List<Inventory> getAllInventory() {
        return repository.findAll();
    }

    public Inventory getInventorById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public List<Inventory> getLowStockItems() {
        return repository.findLowStockItems();
    }

    public Inventory updateInventory(Long id, Inventory invent) {
        invent.setInventoryId(id);
        return repository.save(invent);
    }

    public String deleteInventory(Long id) {
        repository.deleteById(id);
        return "Deleted Successfully!";
    }

    public List<Inventory> getInventoryByProduct(Long productVariantId) {
        return repository.findByProductVariant_VariantId(productVariantId);
    }

    public List<Inventory> getInventoryByLocation(Long locationId) {
        return repository.findByLocation_LocationId(locationId);
    }
}
