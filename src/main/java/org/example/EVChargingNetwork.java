package org.example;

import java.util.List;
import java.util.ArrayList;

public class EVChargingNetwork {

    private String networkName;
    private CustomerManager customerManager;
    private ChargingLocationManager chargingLocationManager;
    private ChargingPointManager chargingPointManager;
    private PricingRatesManager pricingRatesManager;
    private TransactionManager transactionManager;
    private ChargingSessionManager chargingSessionManager;

    public EVChargingNetwork (String networkName){
        this.networkName = networkName;
        this.customerManager = new CustomerManager();
        this.chargingLocationManager = new ChargingLocationManager();
        this.chargingPointManager =
                new ChargingPointManager(this.chargingLocationManager);
        this.pricingRatesManager = new PricingRatesManager();
        this.transactionManager = new TransactionManager(this.customerManager);
        this.chargingSessionManager = new ChargingSessionManager(
                this.customerManager, this.chargingLocationManager,
                this.chargingPointManager, this.pricingRatesManager,
                this.transactionManager);
    }

    public CustomerManager getCustomerManager(){
        return this.customerManager;
    }

    public ChargingLocationManager getChargingLocationManager() {
        return this.chargingLocationManager;
    }

    public ChargingPointManager getChargingPointManager() {
        return this.chargingPointManager;
    }

    public PricingRatesManager getPricingRatesManager() {
        return this.pricingRatesManager;
    }

    public TransactionManager getTransactionManager() {
        return this.transactionManager;
    }

    public ChargingSessionManager getChargingSessionManager() {
        return this.chargingSessionManager;
    }

    public ChargingLocationDetails readChargingLocationDetails(String name) {

        ChargingLocation location =
                chargingLocationManager.readChargingLocation(name);

        List<ChargingPoint> chargingPoints =
                chargingPointManager.readChargingPoints(location);

        PricingRates rates =
                pricingRatesManager.getCurrentPricingRates(location);

        return new ChargingLocationDetails(
                location, chargingPoints, rates);
    }

    /**
     * US-7.1: Provides an overview of all Charging Locations,
     * including their current Pricing Rates and Charging Points.
     */
    public List<ChargingLocationDetails> readChargingLocationOverview() {

        List<ChargingLocationDetails> overview = new ArrayList<>();

        for (ChargingLocation location :
                chargingLocationManager.readChargingLocations()) {

            List<ChargingPoint> chargingPoints =
                    chargingPointManager.readChargingPoints(location);

            // Include locations without currently valid Pricing Rates.
            PricingRates rates = pricingRatesManager
                    .findCurrentPricingRates(location)
                    .orElse(null);

            overview.add(new ChargingLocationDetails(
                    location, chargingPoints, rates));
        }

        return overview;
    }

    public String getNetworkName() {
        return this.networkName;
    }


    @Override
    public String toString() {
        return "EV Charging Network [" + networkName + "]"
                + "\n" + chargingLocationManager
                + "\n" + chargingPointManager
                + "\n" + customerManager;
    }
}
