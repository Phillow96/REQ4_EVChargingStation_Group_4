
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
                throw new ChargingNetworkException("Charging Point already exists");
            }
        }
        ChargingPoint newPoint = new ChargingPoint(name, mode, locationName);
        allChargingPoints.add(newPoint);
        location.addChargingPoint(newPoint);
        return this;
    }

    public ChargingPointManager createChargingPoint(String name, String mode, ChargingLocation location) {
        return createChargingPoint(name, mode, location.getName());
    }

    public ChargingPointManager createChargingPointWithState(String name, String mode, String state, String locationName) {
        createChargingPoint(name, mode, locationName);
        readChargingPoint(name).setChargingState(state);
        return this;
    }

    public ChargingPoint readChargingPoint(String name) {
        for (ChargingPoint p : allChargingPoints) {
            if (p.getName().equals(name)) {
                return p;
            }
        }
        throw new ChargingNetworkException("Unknown Charging Point");
    }


    public List<ChargingPoint> readChargingPoints(String locationName) {
        ChargingLocation location = locationManager.readChargingLocation(locationName);
        return location.getChargingPoints();

    }

    public String readChargingState(String name){

        ChargingPoint point = readChargingPoint(name);

        if (point == null) {
            throw new ChargingNetworkException("Unknown Charging Point");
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
            throw new ChargingNetworkException("Unknown Charging Location");
        }

        return location.getChargingPoints();
    }

    /** Returns matching Charging Points of all Charging Locations; null means "any". */
    public List<ChargingPoint> filterChargingPoints(String chargingMode, String chargingState) {
        boolean filterByMode = chargingMode != null && !chargingMode.isBlank();
        boolean filterByState = chargingState != null && !chargingState.isBlank();

        if (filterByMode && !chargingMode.equals("AC") && !chargingMode.equals("DC")) {
            throw new ChargingNetworkException("Unknown Charging Mode");
        }
        if (filterByState
                && !chargingState.equals("available")
                && !chargingState.equals("occupied")
                && !chargingState.equals("out of order")) {
            throw new ChargingNetworkException("Unknown Charging State");
        }

        List<ChargingPoint> result = new ArrayList<>();
        for (ChargingPoint point : allChargingPoints) {
            if (filterByMode && !chargingMode.equals(point.getChargingMode())) {
                continue;
            }
            if (filterByState && !chargingState.equals(point.getChargingState())) {
                continue;
            }
            result.add(point);
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder(
                "ChargingPointManager [" + allChargingPoints.size() + " Charging Points]");
        for (ChargingPoint point : allChargingPoints) {
            text.append("\n ").append(point);
        }
        return text.toString();
    }
}
