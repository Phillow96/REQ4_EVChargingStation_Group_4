package org.example;

import java.util.ArrayList;
import java.util.List;

public class ChargingLocationManager {
    private List<ChargingLocation> locations;

    public ChargingLocationManager() {
        this.locations = new ArrayList<>();
    }

    public void createChargingLocation(String name, String address) {
        for (ChargingLocation loc : locations) {
            if (loc.getName().equals(name)) {
                throw new IllegalArgumentException("Charging Location already exists");
            }
        }
        locations.add(new ChargingLocation(name, address));
    }

    public ChargingLocation readChargingLocation(String name) {
        for (ChargingLocation loc : locations) {
            if (loc.getName().equals(name)) {
                return loc;
            }
        }
        throw new IllegalArgumentException("Charging Location not found");
    }

    public void updateChargingLocation(String oldName, String newName, String newAddress) {
        ChargingLocation loc = readChargingLocation(oldName);
        loc.setName(newName);
        loc.setAddress(newAddress);
    }

    public List<ChargingLocation> getLocations() {
        return locations;
    }
}