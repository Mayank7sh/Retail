package com.example.Backend.OrderManagement.InventoryandWarehouse.controller;

import com.example.Backend.OrderManagement.InventoryandWarehouse.Service.LocationServiceInt;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.LocationRepository;
import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/location")
public class LocationController {
    @Autowired
    LocationServiceInt service;
    @PostMapping
    @PreAuthorize("hasAnyRole('StoreManager','Admin')")
    public Location createLocation(@RequestBody Location location){
        return service.createLocation(location);
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('StoreManager','Admin')")
    public List<Location> getAllLocations(){
        return service.getAllLocations();
    }
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('StoreManager','Admin')")
    public Location getLocationById(@PathVariable Long id){
        return service.getLocationById(id);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('StoreManager','Admin')")
    public Location updateLocation(@PathVariable Long id,@RequestBody Location location){
        return service.updateLocation(id,location);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('StoreManager','Admin')")
    public String deleteLocation(@PathVariable Long id){
        return service.deleteLocation(id);
    }
}
