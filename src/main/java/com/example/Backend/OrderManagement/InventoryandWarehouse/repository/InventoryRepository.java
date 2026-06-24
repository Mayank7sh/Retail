package com.example.Backend.OrderManagement.InventoryandWarehouse.repository;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.*;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByProductVariant_VariantId(Long productVariantId);

    List<Inventory> findByLocation_LocationId(Long locationId);

    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand < i.reorderLevel")
    List<Inventory> findLowStockItems();
}
