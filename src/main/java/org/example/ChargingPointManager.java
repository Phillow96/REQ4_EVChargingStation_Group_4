package org.example;

import java.util.ArrayList;
import java.util.List;

public class ChargingPointManager {
    private final ChargingLocationManager locationManager;
    private final List<ChargingPoint> allChargingPoints;

    public ChargingPointManager(ChargingLocationManager locationManager) {
        this.locationManager = locationManager;
        this.allChargingPoints = new ArrayList<>();
    }

    public void createChargingPoint(String name, String mode, String locationName) {
        ChargingLocation location = locationManager.readChargingLocation(locationName);
        for (ChargingPoint p : allChargingPoints) {
            if (p.getName().equals(name)) {
                throw new IllegalArgumentException("Charging Point already exists");
            }
        }
        ChargingPoint newPoint = new ChargingPoint(name, mode, "available");
        allChargingPoints.add(newPoint);
        location.addChargingPoint(newPoint);
    }

    public void createChargingPointWithState(String name, String mode, String state, String locationName) {
        ChargingLocation location = locationManager.readChargingLocation(locationName);
        for (ChargingPoint p : allChargingPoints) {
            if (p.getName().equals(name)) {
                throw new IllegalArgumentException("Charging Point already exists");
            }
        }
        ChargingPoint newPoint = new ChargingPoint(name, mode, state);
        allChargingPoints.add(newPoint);
        location.addChargingPoint(newPoint);
    }

    public ChargingPoint readChargingPoint(String name) {
        for (ChargingPoint p : allChargingPoints) {
            if (p.getName().equals(name)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Charging Point not found");
    }

    public List<ChargingPoint> readChargingPoints(String locationName) {
        ChargingLocation location = locationManager.readChargingLocation(locationName);
        return location.getChargingPoints();
    }

    public void updateChargingState(String name, String newState) {
        ChargingPoint point = readChargingPoint(name);
        point.setChargingState(newState);
    }
}