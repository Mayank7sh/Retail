package com.example.Backend.OrderManagement.OrderManagement.service;

import com.example.Backend.OrderManagement.OrderManagement.enums.ShipmentStatus;
import com.example.Backend.OrderManagement.OrderManagement.model.Shipment;

import java.util.List;

public interface ShipmentServiceInt {
    public Shipment createShipment(Shipment shipment);
    public List<Shipment> getAllShipments();
    public Shipment getShipmentById(Long id);
    public Shipment updateShipment(Long id, Shipment shipment);
    public Shipment updateShipmentStatus(Long id, ShipmentStatus status);
    public void deleteShipment(Long id);
}
