package org.example;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Business domain object "Charging Session" (EP-3).
 * Holds the Starting Rates, i.e. the Pricing Rates valid when the session began.
 * They are never replaced (US-3.2, US-6.4).
 */
public class ChargingSession {

    private final Customer customer;
    private final ChargingLocation chargingLocation;
    private final ChargingPoint chargingPoint;
    private final PricingRates startingRates;
    private final LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private double chargedEnergy;

    public ChargingSession(Customer customer,
                           ChargingLocation chargingLocation,
                           ChargingPoint chargingPoint,
                           PricingRates startingRates,
                           LocalDateTime startedAt) {
        this.customer = customer;
        this.chargingLocation = chargingLocation;
        this.chargingPoint = chargingPoint;
        this.startingRates = startingRates;
        this.startedAt = startedAt;
    }

    public ChargingSession complete(LocalDateTime endedAt, double chargedEnergy) {
        this.endedAt = endedAt;
        this.chargedEnergy = chargedEnergy;
        return this;
    }

    public boolean isActive() {
        return this.endedAt == null;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public ChargingLocation getChargingLocation() {
        return this.chargingLocation;
    }

    public ChargingPoint getChargingPoint() {
        return this.chargingPoint;
    }

    public PricingRates getStartingRates() {
        return this.startingRates;
    }

    public LocalDateTime getStartedAt() {
        return this.startedAt;
    }

    /** null while the Charging Session is active. */
    public LocalDateTime getEndedAt() {
        return this.endedAt;
    }

    /** Charged Energy in kWh. */
    public double getChargedEnergy() {
        return this.chargedEnergy;
    }

    /** Charging Duration in minutes, 0 while the Charging Session is active. */
    public long getChargingDuration() {
        return isActive() ? 0 : Duration.between(startedAt, endedAt).toMinutes();
    }

    @Override
    public String toString() {
        return "Charging Session [Customer=" + customer.getName()
                + ", Charging Location=" + chargingLocation.getName()
                + ", Charging Point=" + chargingPoint.getName()
                + ", started=" + startedAt
                + ", " + (isActive() ? "active" : "ended=" + endedAt) + "]";
    }
}
