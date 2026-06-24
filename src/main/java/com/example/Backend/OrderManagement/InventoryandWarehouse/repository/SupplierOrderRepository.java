package com.example.Backend.OrderManagement.InventoryandWarehouse.repository;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.SupplierOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierOrderRepository extends JpaRepository<SupplierOrder,Long> {
}
