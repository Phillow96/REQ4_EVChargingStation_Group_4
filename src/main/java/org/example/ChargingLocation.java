
package org.example;

import java.util.ArrayList;

public class ChargingLocation {

    private String name;
    private String address;
    private ArrayList<ChargingPoint> chargingPoints;

    public ChargingLocation(String name, String address) {
        this.name = name;
        this.address = address;
        this.chargingPoints = new ArrayList<>();
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public ArrayList<ChargingPoint> getChargingPoints() {
        return this.chargingPoints;
    }

    public ChargingLocation addChargingPoint(ChargingPoint point) {
        this.chargingPoints.add(point);
        return this;
    }

    @Override
    public String toString() {
        return this.name + " - " + this.address;
    }
}
