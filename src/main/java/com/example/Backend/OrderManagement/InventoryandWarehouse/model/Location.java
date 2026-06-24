package com.example.Backend.OrderManagement.InventoryandWarehouse.model;

import com.example.Backend.OrderManagement.InventoryandWarehouse.enums.LocationStatus;
import com.example.Backend.OrderManagement.InventoryandWarehouse.enums.LocationType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name="location")
@Data
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Long locationId;

    @Column(name = "location_name", nullable = false)
    private String locationName;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private LocationType type;

    @Column(name = "city", nullable = false)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LocationStatus status;
}
