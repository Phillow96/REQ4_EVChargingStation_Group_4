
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

    public ChargingPointManager createChargingPoint(String name, String mode, String locationName) {
        ChargingLocation location = locationManager.readChargingLocation(locationName);
        for (ChargingPoint p : allChargingPoints) {
            if (p.getName().equals(name)) {
                throw new IllegalArgumentException("Charging Point already exists");
            }
        }
        ChargingPoint newPoint = new ChargingPoint(name, mode, "available");
        allChargingPoints.add(newPoint);
        location.addChargingPoint(name, mode);
        return this;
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
        location.addChargingPoint(name, mode);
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

    public String readChargingState(String name){

        ChargingPoint point = readChargingPoint(name);

        if (point == null) {
            throw new IllegalArgumentException("Unknown Charging Point");
        }

        return point.getChargingState();
    }



    public ChargingPointManager updateChargingState(String name, String state) {

        ChargingPoint point = readChargingPoint(name);
        point.setChargingState(state);

            if (point != null) {
            point.setChargingState(state);
        }

        return this;
    }

    public List<ChargingPoint> readChargingPoints(ChargingLocation location) {

        if (location == null) {
            throw new IllegalArgumentException("Unknown Charging Location");
        }

        return location.getChargingPoints();
    }
}
