package com.example.Backend.OrderManagement.OrderManagement.controller;

import com.example.Backend.OrderManagement.OrderManagement.enums.ShipmentStatus;
import com.example.Backend.OrderManagement.OrderManagement.repository.ShipmentRepository;
import com.example.Backend.OrderManagement.OrderManagement.model.Shipment;
import com.example.Backend.OrderManagement.OrderManagement.service.ShipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/shipments")
public class ShipmentController {
    @Autowired
    ShipmentService service;
    @PostMapping
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Shipment createShipment(@RequestBody Shipment ship){

        return service.createShipment(ship);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public List<Shipment> getAllShipment(){

        return service.getAllShipments();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Shipment getShipmentById(@PathVariable Long id){

        return service.getShipmentById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Shipment updateShipment(@PathVariable Long id,@RequestBody Shipment ship){
        return service.updateShipment(id,ship);
    }


    @PatchMapping("/{id}/dispatch")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Shipment dispatchShipment(@PathVariable Long id) {
        return service.updateShipmentStatus(id, ShipmentStatus.InTransit);
    }


    @PatchMapping("/{id}/deliver")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Shipment deliverShipment(@PathVariable Long id) {
        return service.updateShipmentStatus(id, ShipmentStatus.Delivered);
    }


    @PatchMapping("/{id}/fail")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Shipment failShipment(@PathVariable Long id) {
        return service.updateShipmentStatus(id, ShipmentStatus.Failed);
    }


    @GetMapping("/track/{trackingNumber}")
    @PreAuthorize("hasAnyRole('Ops','StoreManager','Admin')")
    public Shipment trackShipment(@PathVariable String trackingNumber) {
        return service.trackShipment(trackingNumber);
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Ops')")
    public String deleteShipment(@PathVariable Long id){
        service.deleteShipment(id);
        return "Shipment Deleted Successfully!";
    }
}
