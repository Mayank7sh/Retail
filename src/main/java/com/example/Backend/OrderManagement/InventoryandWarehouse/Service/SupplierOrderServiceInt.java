package com.example.Backend.OrderManagement.InventoryandWarehouse.Service;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.SupplierOrder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface SupplierOrderServiceInt {
    public SupplierOrder createSupplierOrder(SupplierOrder so);
    public List<SupplierOrder> getAllSupplierOrders();
    public SupplierOrder getSupplierOrderById(Long id);
    public SupplierOrder updateSupplierOrder(Long id, SupplierOrder so);
    public SupplierOrder receiveSupplierOrder(Long id);
    public SupplierOrder cancelSupplierOrder(Long id);
    public String deleteSupplierOrder( Long id);
}
