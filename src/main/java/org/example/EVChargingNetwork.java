package org.example;

import org.example.CustomerManager;

public class EVChargingNetwork {
    private final String name;
    private final ChargingLocationManager chargingLocationManager;
    private final ChargingPointManager chargingPointManager;
    private final CustomerManager customerManager;

    private static EVChargingNetwork instance;

    public EVChargingNetwork(String name) {
        this.name = name;
        this.chargingLocationManager = new ChargingLocationManager();
        this.chargingPointManager = new ChargingPointManager(this.chargingLocationManager);
        this.customerManager = new CustomerManager();
        instance = this; // Instanz für Step-Definitionen festhalten
    }

    public static EVChargingNetwork getInstance() {
        return instance;
    }

    public String getNetworkName() {
        return name;
    }

    public void setName(String name1) {
        name1 = name;
    }

    public ChargingLocationManager getChargingLocationManager() {
        return chargingLocationManager;
    }

    public ChargingPointManager getChargingPointManager() {
        return chargingPointManager;
    }

    public CustomerManager getCustomerManager() {
        return customerManager;
    }
}