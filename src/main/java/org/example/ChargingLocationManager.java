package org.example;

import java.util.List;
import java.util.ArrayList;
import java.util.List;


public class ChargingLocationManager {

    private ArrayList<ChargingLocation> chargingLocations;

    public ChargingLocationManager() {
        this.chargingLocations = new ArrayList<>();
    }

    public ChargingLocationManager createChargingLocation(String name, String address) {
        for (ChargingLocation loc : chargingLocations) {
            if (loc.getName().equals(name)) {
                throw new ChargingNetworkException("Charging Location already exists");
            }
        }
        chargingLocations.add(new ChargingLocation(name, address));
        return this;
    }


    public List<ChargingLocation> readChargingLocations() {
        return this.chargingLocations;
    }

    public int getNumberOfChargingLocations() {
        return this.chargingLocations.size();
    }

    public ChargingLocation readChargingLocation(String name) {
        for (ChargingLocation loc : chargingLocations) {
            if (loc.getName().equals(name)) {
                return loc;
            }
        }
        throw new ChargingNetworkException("Unknown Charging Location");
    }

    public ChargingLocationManager updateChargingLocation(String oldName, String newName, String newAddress) {
        ChargingLocation loc = readChargingLocation(oldName);
        loc.setName(newName);
        loc.setAddress(newAddress);
        return this;
    }

    @Override
    public String toString() {
        return this.chargingLocations.toString();
    }

    public List<ChargingLocation> getLocations() {
        return this.chargingLocations;
    }
}
