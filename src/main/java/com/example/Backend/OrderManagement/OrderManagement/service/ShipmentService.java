package com.example.Backend.OrderManagement.OrderManagement.service;

import com.example.Backend.OrderManagement.OrderManagement.enums.OrderStatus;
import com.example.Backend.OrderManagement.OrderManagement.enums.ShipmentStatus;
import com.example.Backend.OrderManagement.OrderManagement.model.Order;
import com.example.Backend.OrderManagement.OrderManagement.model.Shipment;
import com.example.Backend.OrderManagement.OrderManagement.repository.OrderRepository;
import com.example.Backend.OrderManagement.OrderManagement.repository.ShipmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShipmentService implements ShipmentServiceInt{
    private final ShipmentRepository repository;
    private final OrderRepository orderRepository;

    public ShipmentService(ShipmentRepository repository, OrderRepository orderRepository) {
        this.repository = repository;
        this.orderRepository = orderRepository;
    }
    public Shipment createShipment(Shipment shipment) {

        Order order = orderRepository.findById(
                        shipment.getOrder().getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Order must contain items
        if(order.getItems() == null || order.getItems().isEmpty()) {
            throw new RuntimeException("Cannot create shipment for empty order");
        }

        // Shipment should not already exist
        if(order.getShipment() != null) {
            throw new RuntimeException("Shipment already exists for this order");
        }

        // Optional: order should be confirmed/packed before shipment
        if(order.getStatus() != OrderStatus.Packed &&
                order.getStatus() != OrderStatus.Confirmed) {
            throw new RuntimeException("Order must be confirmed or packed before shipment");
        }

        shipment.setOrder(order);

        Shipment savedShipment = repository.save(shipment);

        // Automatically move order to shipped state
        order.setStatus(OrderStatus.Shipped);
        orderRepository.save(order);

        return savedShipment;
    }


    public List<Shipment> getAllShipments() {
        return repository.findAll();
    }

    public Shipment getShipmentById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Shipment not found"));
    }
    public Shipment updateShipment(Long id, Shipment shipment) {
        getShipmentById(id);
        shipment.setShipmentId(id);
        return repository.save(shipment);
    }
    public Shipment updateShipmentStatus(Long id, ShipmentStatus status) {
        Shipment shipment = getShipmentById(id);
        shipment.setStatus(status);
        if(status == ShipmentStatus.Delivered) {
            Order order = shipment.getOrder();
            order.setStatus(OrderStatus.Delivered);
            orderRepository.save(order);
        }
        return repository.save(shipment);
    }

    public void deleteShipment(Long id) {
        Shipment shipment = getShipmentById(id);
        repository.delete(shipment);
    }
    public Shipment trackShipment(String trackingNumber) {
        return repository.findByTrackingNumber(trackingNumber);
    }
}