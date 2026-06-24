package com.example.Backend.OrderManagement.InventoryandWarehouse.Service;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Location;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface LocationServiceInt {
    public Location createLocation(Location loc);
    public List<Location> getAllLocations();
    Location getLocationById(Long id);
    public Location updateLocation(Long id,Location location);
    public String deleteLocation(Long id);
}
