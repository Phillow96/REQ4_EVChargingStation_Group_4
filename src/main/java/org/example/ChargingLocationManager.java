package org.example;

import java.util.List;
import java.util.ArrayList;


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

    /**
     * US-7.2: Determines the operating status of a Charging Location
     * based on the current states of its Charging Points.
     */
    public String readOperatingStatus(String locationName) {

        ChargingLocation location = readChargingLocation(locationName);

        if (location.getChargingPoints().isEmpty()) {
            return "no charging points";
        }

        boolean hasOccupiedPoint = false;

        for (ChargingPoint point : location.getChargingPoints()) {

            // A location is ready for Customers if at least
            // one Charging Point is available.
            if (point.getChargingState().equals("available")) {
                return "available";
            }

            if (point.getChargingState().equals("occupied")) {
                hasOccupiedPoint = true;
            }
        }

        // Distinguish a fully occupied location from a complete outage.
        if (hasOccupiedPoint) {
            return "occupied";
        }

        return "out of order";
    }
}
