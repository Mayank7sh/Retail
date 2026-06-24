package com.example.Backend.OrderManagement.OrderManagement.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.example.Backend.OrderManagement.OrderManagement.enums.ShipmentStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "shipment")
@Data
public class Shipment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shipment_id")
    private Long shipmentId;

    @OneToOne
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @JsonBackReference
    private Order order;


    @Column(name = "tracking_number")
    private String trackingNumber;

    @Column(name = "carrier")
    private String carrier;

    @Column(name = "shipped_date")
    private LocalDate shippedDate;

    @Column(name = "estimated_delivery")
    private LocalDate estimatedDelivery;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ShipmentStatus status;
}
