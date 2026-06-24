package com.example.Backend.OrderManagement.OrderManagement.repository;

import com.example.Backend.OrderManagement.OrderManagement.model.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentRepository extends JpaRepository<Shipment,Long> {
    Shipment findByTrackingNumber(String trackingNumber);
}
