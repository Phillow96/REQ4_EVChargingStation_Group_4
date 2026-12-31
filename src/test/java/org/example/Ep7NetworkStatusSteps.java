package org.example;

/** Steps of ep7_monitor_network_operations.feature. */
public class Ep7NetworkStatusSteps {

    private final TestContext context;

    public Ep7NetworkStatusSteps(TestContext context) {
        this.context = context;
    }

    private ChargingLocationManager locations() {
        return context.getNetwork().getChargingLocationManager();
    }

    private ChargingPointManager points() {
        return context.getNetwork().getChargingPointManager();
    }
}
