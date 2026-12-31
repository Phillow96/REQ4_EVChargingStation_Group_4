
package org.example;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PricingRatesManager {

    private Map<ChargingLocation, List<PricingRates>> pricingRates;

    public PricingRatesManager() {
        this.pricingRates = new HashMap<>();
    }

    public PricingRatesManager createPricingRates(
            ChargingLocation location, PricingRates rates) {

        if (location == null) {
            throw new ChargingNetworkException("Unknown Charging Location");
        }

        if (!pricingRates.containsKey(location)) {
            pricingRates.put(location, new ArrayList<>());
        }

        pricingRates.get(location).add(rates);

        return this;
    }

    public PricingRates getCurrentPricingRates(ChargingLocation location) {

        return getPricingRatesAt(location, LocalDateTime.now());
    }

    public PricingRates getPricingRatesAt(
            ChargingLocation location, LocalDateTime date) {

        return findPricingRatesAt(location, date)
                .orElseThrow(() ->
                        new ChargingNetworkException("No valid Pricing Rates"));
    }

    /**
     * US-7.1: Allows the CPO to monitor locations
     * even if no valid Pricing Rates are configured.
     */
    public Optional<PricingRates> findCurrentPricingRates(
            ChargingLocation location) {

        return findPricingRatesAt(location, LocalDateTime.now());
    }

    /**
     * Shared pricing logic: Selects the most recent rates
     * that are valid at the requested time.
     */
    private Optional<PricingRates> findPricingRatesAt(
            ChargingLocation location, LocalDateTime date) {

        if (location == null) {
            throw new ChargingNetworkException("Unknown Charging Location");
        }

        List<PricingRates> rates = pricingRates.get(location);
        PricingRates validRates = null;

        if (rates != null) {
            for (PricingRates rate : rates) {

                if (!rate.getValidFrom().isAfter(date)) {

                    if (validRates == null
                            || rate.getValidFrom().isAfter(validRates.getValidFrom())) {

                        validRates = rate;
                    }
                }
            }
        }

        return Optional.ofNullable(validRates);
    }

    @Override
    public String toString() {
        return this.pricingRates.toString();
    }
}
