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
        return this.name;
    }

    public String getChargingMode() {
        return this.chargingMode;
    }

    public ChargingPoint setChargingMode(String chargingMode) {
        if (chargingMode == null ||!chargingMode.equals("AC") && !chargingMode.equals("DC")) {
            throw new ChargingNetworkException("Unknown Charging Mode");
        }
        this.chargingMode = chargingMode;
        return this;
    }

    public String getChargingState() {
        return this.chargingState;
    }

    public ChargingPoint setChargingState(String chargingState) {
        if (chargingState == null ||!chargingState.equals("available")
                && !chargingState.equals("occupied")
                && !chargingState.equals("out of order")) {
            throw new ChargingNetworkException("Unknown Charging State");
        }
        this.chargingState = chargingState;
        return this;
    }

    public String getLocationName() {
        return this.locationName;
    }

    @Override
    public String toString() {
        return "ChargingPoint{name='" + name + "', chargingMode='" + chargingMode + "', chargingState='" + chargingState + "'}";
    }
}
