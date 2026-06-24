package com.example.Backend.OrderManagement.InventoryandWarehouse.Service;

import com.example.Backend.OrderManagement.InventoryandWarehouse.enums.SupplierOrderStatus;
import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Inventory;
import com.example.Backend.OrderManagement.InventoryandWarehouse.model.SupplierOrder;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.InventoryRepository;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.SupplierOrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierOrderService implements SupplierOrderServiceInt {

    private final SupplierOrderRepository repository;
    private final InventoryRepository inventoryRepository;

    public SupplierOrderService(SupplierOrderRepository repository, InventoryRepository inventoryRepository) {
        this.repository = repository;
        this.inventoryRepository = inventoryRepository;
    }

    public SupplierOrder createSupplierOrder(SupplierOrder so) {
        return repository.save(so);
    }

    public List<SupplierOrder> getAllSupplierOrders() {
        return repository.findAll();
    }

    public SupplierOrder getSupplierOrderById(Long id) {
        return repository.findById(id).orElse(null);
    }

    /**
     * Updates a supplier order.
     * Checks the EXISTING order's status (not the incoming payload) — previously this was a bug
     * where the new object's status was checked, making the guard always pass or always fail
     * depending on what the caller sent.
     */
    public SupplierOrder updateSupplierOrder(Long id, SupplierOrder so) {
        SupplierOrder existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier Order not found"));

        if (existing.getStatus() == SupplierOrderStatus.Received) {
            throw new RuntimeException("Cannot update a supplier order that has already been received");
        }

        so.setSupplierOrderId(id);   // ensure we update the correct record
        return repository.save(so);
    }

    public SupplierOrder receiveSupplierOrder(Long id) {
        SupplierOrder so = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier Order not found"));
        if (so.getStatus() == SupplierOrderStatus.Received) {
            throw new RuntimeException("Already received");
        }
        Inventory inventory = inventoryRepository
                .findByProductVariant_VariantId(so.getProductVariant().getVariantId())
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Inventory not found for this variant"));
        inventory.setQuantityOnHand(inventory.getQuantityOnHand() + so.getQuantityOrdered());
        inventoryRepository.save(inventory);
        so.setStatus(SupplierOrderStatus.Received);
        return repository.save(so);
    }

    public SupplierOrder cancelSupplierOrder(Long id) {
        SupplierOrder so = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier Order not found"));
        if (so.getStatus() == SupplierOrderStatus.Received) {
            throw new RuntimeException("Received order cannot be cancelled");
        }
        so.setStatus(SupplierOrderStatus.Cancelled);
        return repository.save(so);
    }

    public String deleteSupplierOrder(Long id) {
        repository.deleteById(id);
        return "Deleted Successfully";
    }
}
