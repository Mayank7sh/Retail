package com.example.Backend.OrderManagement.InventoryandWarehouse.Service;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Location;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.LocationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class LocationService implements LocationServiceInt{
    private final LocationRepository repository;

    public LocationService(LocationRepository repository) {
        this.repository = repository;
    }
    @Override
    public Location createLocation(Location loc) {
        return repository.save(loc);
    }

    @Override
    public List<Location> getAllLocations() {
        return repository.findAll();
    }

    @Override
    public Location getLocationById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Location updateLocation(Long id, Location location) {
        location.setLocationId(id);
        return repository.save(location);
    }

    @Override
    public String deleteLocation(Long id) {
        repository.deleteById(id);
        return "Location Deleted!";
    }
}
