package org.example;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

import java.util.HashMap;
import java.util.Map;

/** Steps of ep6_manage_pricing_rates.feature. The Given step is also used by EP-3, EP-4 and EP-7. */
public class Ep6PricingRatesSteps {

    private final TestContext context;

    public Ep6PricingRatesSteps(TestContext context) {
        this.context = context;
    }

    private ChargingLocationManager locations() {
        return context.getNetwork().getChargingLocationManager();
    }

    private PricingRatesManager pricingRates() {
        return context.getNetwork().getPricingRatesManager();
    }

    @Given("{string} has the following Pricing Rates valid from {string}:")
    public void hasTheFollowingPricingRatesValidFrom(String location, String validFrom, DataTable table) {
        Map<String, Map<String, String>> byMode = new HashMap<>();
        for (Map<String, String> row : table.asMaps()) {
            byMode.put(row.get("Charging Mode"), row);
        }
        pricingRates().createPricingRates(
                locations().readChargingLocation(location),
                new PricingRates(
                        "PR-" + location + "-" + validFrom,
                        TestContext.time(validFrom),
                        Double.parseDouble(byMode.get("AC").get("Energy Rate")),
                        Double.parseDouble(byMode.get("DC").get("Energy Rate")),
                        Double.parseDouble(byMode.get("AC").get("Parking Rate")),
                        Double.parseDouble(byMode.get("DC").get("Parking Rate"))));
    }

    @When("the operator sets the following Pricing Rates for {string} valid from {string}:")
    public void setPricingRatesForLocation(String locationName, String validFrom, DataTable table) {
        context.capture(() -> {
            Map<String, Map<String, String>> byMode = new HashMap<>();
            for (Map<String, String> row : table.asMaps()) {
                byMode.put(row.get("Charging Mode"), row);
            }

            ChargingLocation location = locations().readChargingLocation(locationName);
            PricingRates rates = new PricingRates(
                    "PR-" + locationName + "-" + validFrom,
                    TestContext.time(validFrom),
                    Double.parseDouble(byMode.get("AC").get("Energy Rate")),
                    Double.parseDouble(byMode.get("DC").get("Energy Rate")),
                    Double.parseDouble(byMode.get("AC").get("Parking Rate")),
                    Double.parseDouble(byMode.get("DC").get("Parking Rate"))
            );
            pricingRates().createPricingRates(location, rates);
        });
    }

    @When("the operator updates Pricing Rates for {string} valid from {string}:")
    public void updatePricingRatesForLocation(String locationName, String validFrom, DataTable table) {
        context.capture(() -> {
            Map<String, Map<String, String>> byMode = new HashMap<>();
            for (Map<String, String> row : table.asMaps()) {
                byMode.put(row.get("Charging Mode"), row);
            }

            ChargingLocation location = locations().readChargingLocation(locationName);
            pricingRates().updatePricingRates(
                    location,
                    "PR-" + locationName + "-" + validFrom,
                    TestContext.time(validFrom),
                    Double.parseDouble(byMode.get("AC").get("Energy Rate")),
                    Double.parseDouble(byMode.get("DC").get("Energy Rate")),
                    Double.parseDouble(byMode.get("AC").get("Parking Rate")),
                    Double.parseDouble(byMode.get("DC").get("Parking Rate"))
            );
        });
    }
}
