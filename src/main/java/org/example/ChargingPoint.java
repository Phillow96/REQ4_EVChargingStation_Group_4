package org.example;

public class ChargingPoint {
    private String name;
    private String chargingMode;
    private String chargingState;
    private String locationName;

    public ChargingPoint(String name, String chargingMode, String locationName) {
        this.name = name;
        setChargingMode(chargingMode);
        this.chargingState = "available";
        this.locationName = locationName;
    }

    public String getName() {
        return name;
    }

    public String getChargingMode() {
        return chargingMode;
    }

    public void setChargingMode(String chargingMode) {
        if (!chargingMode.equals("AC") && !chargingMode.equals("DC")) {
            throw new IllegalArgumentException("Invalid Charging Mode");
        }
        this.chargingMode = chargingMode;
    }

    public String getChargingState() {
        return chargingState;
    }

    public void setChargingState(String chargingState) {
        if (!chargingState.equals("available") && !chargingState.equals("occupied") && !chargingState.equals("out of order")) {
            throw new IllegalArgumentException("Invalid Charging State");
        }
        this.chargingState = chargingState;
    }

    public String getLocationName() {
        return locationName;
    }

    @Override
    public String toString() {
        return "ChargingPoint{name='" + name + "', chargingMode='" + chargingMode + "', chargingState='" + chargingState + "'}";
    }
}
