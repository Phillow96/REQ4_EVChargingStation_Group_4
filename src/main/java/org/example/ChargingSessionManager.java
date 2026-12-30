package org.example;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages all Charging Sessions (EP-3).
 * Points in time are always passed in, never taken from LocalDateTime.now().
 */
public class ChargingSessionManager {

    private final CustomerManager customerManager;
    private final ChargingLocationManager chargingLocationManager;
    private final ChargingPointManager chargingPointManager;
    private final PricingRatesManager pricingRatesManager;
    private final TransactionManager transactionManager;
    private final List<ChargingSession> chargingSessions;

    public ChargingSessionManager(CustomerManager customerManager,
                                  ChargingLocationManager chargingLocationManager,
                                  ChargingPointManager chargingPointManager,
                                  PricingRatesManager pricingRatesManager,
                                  TransactionManager transactionManager) {
        this.customerManager = customerManager;
        this.chargingLocationManager = chargingLocationManager;
        this.chargingPointManager = chargingPointManager;
        this.pricingRatesManager = pricingRatesManager;
        this.transactionManager = transactionManager;
        this.chargingSessions = new ArrayList<>();
    }

    /**
     * Starts a Charging Session with the Pricing Rates valid at startedAt
     * and sets the Charging Point to "occupied".
     */
    public ChargingSession startChargingSession(String customerName,
                                                String chargingPointName,
                                                LocalDateTime startedAt) {
        throw new UnsupportedOperationException("TODO US-3.1, US-3.2");
    }

    /**
     * Ends the active Charging Session at the Charging Point, sets the Charging Point
     * to "available" and hands the session to TransactionManager.billChargingSession().
     */
    public ChargingSession stopChargingSession(String chargingPointName,
                                               LocalDateTime endedAt,
                                               double chargedEnergy) {
        throw new UnsupportedOperationException("TODO US-3.3");
    }

    /** Returns the active Charging Session at the Charging Point. */
    public ChargingSession readActiveChargingSession(String chargingPointName) {
        throw new UnsupportedOperationException("TODO US-3.1");
    }

    @Override
    public String toString() {
        return "ChargingSessionManager [" + chargingSessions.size() + " Charging Sessions]";
    }
}
