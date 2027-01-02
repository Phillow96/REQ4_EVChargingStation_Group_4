package org.example;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps of ep2_find_charging_location_and_check_charging_state.feature. */
public class Ep2ChargingLocationSteps {

    private final TestContext context;
    private ChargingLocation selectedLocation;
    private List<ChargingLocation> result;
    private List<ChargingPoint> chargingPointResult;
    private String chargingStateResult;
    private PricingRates pricingRatesResult;
    private ChargingLocationDetails locationDetailsResult;

    public Ep2ChargingLocationSteps(TestContext context) {
        this.context = context;
    }

    private ChargingLocationManager locations() {
        return context.getNetwork().getChargingLocationManager();
    }

    private ChargingPointManager points() {
        return context.getNetwork().getChargingPointManager();
    }

    private PricingRatesManager pricingRates() {
        return context.getNetwork().getPricingRatesManager();
    }

    @Given("an EV Charging Network")
    public void createNetwork() {
        context.operateNetwork("Vienna EV Power");
    }

    // US-2.1 - View all Charging Locations

    @Given("the following Charging Locations exist:")
    public void createChargingLocations(DataTable table) {

        for (Map<String, String> row : table.asMaps()) {
            locations().createChargingLocation(
                    row.get("Charging Location"),
                    row.get("Address"));
        }
    }

    @When("the Customer requests all Charging Locations")
    public void requestChargingLocations() {
        result = locations().readChargingLocations();
    }

    @Then("{int} Charging Locations are returned")
    public void checkChargingLocations(int expectedNumber) {
        assertThat(result.size()).isEqualTo(expectedNumber);
    }

    @Then("the Charging Location {string} is returned")
    public void checkChargingLocation(String name) {

        boolean found = false;

        for (ChargingLocation location : result) {
            if (location.getName().equals(name)) {
                found = true;
            }
        }

        assertThat(found).isTrue();
    }

    // US-2.1 - View Charging Points of a Charging Location

    @Given("the Charging Location {string} exists")
    public void createChargingLocation(String name) {
        locations().createChargingLocation(name, "Test Street 1");
        selectedLocation = locations().readChargingLocation(name);
    }

    @Given("the Charging Location has the following Charging Points:")
    public void addChargingPoints(DataTable table) {

        for (Map<String, String> row : table.asMaps()) {
            points().createChargingPoint(
                    row.get("Charging Point"),
                    row.get("Charging Mode"),
                    selectedLocation.getName());
        }
    }

    @When("the Customer requests the Charging Points of {string}")
    public void requestChargingPoints(String name) {
        context.capture(() -> {
            ChargingLocation location = locations().readChargingLocation(name);
            chargingPointResult = points().readChargingPoints(location);
        });
    }

    @Then("{int} Charging Points are returned")
    public void checkChargingPoints(int expectedNumber) {
        assertThat(chargingPointResult.size()).isEqualTo(expectedNumber);
    }

    @Then("the Charging Point {string} with Charging Mode {string} is returned")
    public void checkChargingPoint(String name, String chargingMode) {

        boolean found = false;

        for (ChargingPoint point : chargingPointResult) {
            if (point.getName().equals(name)
                    && point.getChargingMode().equals(chargingMode)) {
                found = true;
            }
        }

        assertThat(found).isTrue();
    }

    // US-2.2 - View the Charging State of a Charging Point

    @Given("the Charging Point {string} has the Charging State {string}")
    public void createChargingPointWithState(String name, String state) {

        locations().createChargingLocation("Vienna Central", "Test Street 1");

        ChargingLocation location =
                locations().readChargingLocation("Vienna Central");

        points().createChargingPoint(name, "AC", location.getName());

        points().updateChargingState(name, state);
    }

    @When("the Customer requests the Charging State of {string}")
    public void requestChargingState(String name) {
        context.capture(() -> {
            chargingStateResult = points().readChargingState(name);
        });
    }

    @Then("the Charging State is {string}")
    public void checkChargingState(String expectedState) {

        assertThat(chargingStateResult).isEqualTo(expectedState);
    }

    // US-2.3 - View Current Pricing Rates

    @Given("the Charging Location has the following Pricing Rates:")
    public void createPricingRates(DataTable table) {

        Map<String, String> ac = null;
        Map<String, String> dc = null;

        for (Map<String, String> row : table.asMaps()) {

            if (row.get("Charging Mode").equals("AC")) {
                ac = row;
            } else if (row.get("Charging Mode").equals("DC")) {
                dc = row;
            }
        }

        assertThat(ac).isNotNull();
        assertThat(dc).isNotNull();

        PricingRates rates = new PricingRates(
                "PR-" + selectedLocation.getName(),
                LocalDateTime.now().minusMinutes(1),
                Double.parseDouble(ac.get("Energy Rate")),
                Double.parseDouble(dc.get("Energy Rate")),
                Double.parseDouble(ac.get("Parking Rate")),
                Double.parseDouble(dc.get("Parking Rate"))
        );

        pricingRates().createPricingRates(selectedLocation, rates);
    }

    @When("the Customer requests the Pricing Rates of {string}")
    public void requestPricingRates(String name) {
        context.capture(() -> {
            ChargingLocation location = locations().readChargingLocation(name);

            pricingRatesResult =
                    pricingRates().getCurrentPricingRates(location);
        });
    }

    @Then("the following Pricing Rates are returned:")
    public void checkPricingRates(DataTable table) {

        assertThat(pricingRatesResult).isNotNull();

        for (Map<String, String> row : table.asMaps()) {

            String mode = row.get("Charging Mode");

            double energyRate =
                    Double.parseDouble(row.get("Energy Rate"));

            double parkingRate =
                    Double.parseDouble(row.get("Parking Rate"));

            if (mode.equals("AC")) {

                assertThat(pricingRatesResult.getAcEnergyRate())
                        .isEqualTo(energyRate);

                assertThat(pricingRatesResult.getAcParkingRate())
                        .isEqualTo(parkingRate);

            } else if (mode.equals("DC")) {

                assertThat(pricingRatesResult.getDcEnergyRate())
                        .isEqualTo(energyRate);

                assertThat(pricingRatesResult.getDcParkingRate())
                        .isEqualTo(parkingRate);

            } else {
                throw new ChargingNetworkException("Unknown Charging Mode");
            }
        }
    }

    @Given("the Charging Location has the following scheduled Pricing Rates:")
    public void createScheduledPricingRates(DataTable table) {

        LocalDateTime now = LocalDateTime.now();

        for (Map<String, String> row : table.asMaps()) {

            PricingRates rates = new PricingRates(
                    row.get("Pricing Rates ID"),
                    now.plusMinutes(
                            Integer.parseInt(row.get("Valid From Offset"))),
                    Double.parseDouble(row.get("AC Energy Rate")),
                    Double.parseDouble(row.get("DC Energy Rate")),
                    Double.parseDouble(row.get("AC Parking Rate")),
                    Double.parseDouble(row.get("DC Parking Rate"))
            );

            pricingRates().createPricingRates(selectedLocation, rates);
        }
    }
// US-2.4 - Filter Charging Points

    @Given("the following Charging Points exist:")
    public void createChargingPointsAcrossLocations(DataTable table) {
        if (selectedLocation == null) {
            locations().createChargingLocation("Vienna Central", "Test Street 1");
            selectedLocation = locations().readChargingLocation("Vienna Central");
        }

        for (Map<String, String> row : table.asMaps()) {
            String locationName = row.get("Charging Location");
            if (locationName == null || locationName.isBlank()) {
                locationName = selectedLocation.getName();
            } else {
                try {
                    locations().readChargingLocation(locationName);
                } catch (ChargingNetworkException ignored) {
                    locations().createChargingLocation(locationName, "Test Street 1");
                }
            }

            String mode = row.get("Charging Mode");
            if (mode == null || mode.isBlank()) {
                mode = "AC";
            }

            String state = row.get("Charging State");
            if (state != null && !state.isBlank()) {
                points().createChargingPointWithState(
                        row.get("Charging Point"),
                        mode,
                        state,
                        locationName);
            } else {
                points().createChargingPoint(
                        row.get("Charging Point"),
                        mode,
                        locationName);
            }
        }
    }

    @When("the Customer filters Charging Points by {string}")
    public void filterChargingPointsBySingleValue(String filterValue) {
        context.capture(() -> {
            if (filterValue.equalsIgnoreCase("AC") || filterValue.equalsIgnoreCase("DC")) {
                chargingPointResult = points().filterChargingPoints(filterValue, null);
            } else {
                chargingPointResult = points().filterChargingPoints(null, filterValue);
            }
        });
    }

    @When("the Customer filters Charging Points by {string} and {string}")
    public void filterChargingPointsByModeAndState(String chargingMode, String chargingState) {
        context.capture(() -> {
            chargingPointResult = points().filterChargingPoints(chargingMode, chargingState);
        });
    }

    @Then("only the Charging Point {string} is returned")
    public void checkOnlyChargingPointReturned(String name) {
        assertThat(chargingPointResult).isNotNull();
        assertThat(chargingPointResult).hasSize(1);
        assertThat(chargingPointResult.get(0).getName()).isEqualTo(name);
    }
    // US-2.6 - View Charging Location Details
    @Given("the Charging Location {string} with Address {string} exists")
    public void createChargingLocationWithAddress(String name, String address) {

        locations().createChargingLocation(name, address);

        selectedLocation = locations().readChargingLocation(name);
    }

    @When("the Customer requests the details of {string}")
    public void requestLocationDetails(String name) {
        context.capture(() -> {
            locationDetailsResult =
                    context.getNetwork().readChargingLocationDetails(name);

            chargingPointResult =
                    locationDetailsResult.getChargingPoints();

            pricingRatesResult =
                    locationDetailsResult.getPricingRates();
        });
    }

    @Then("the Address is {string}")
    public void checkAddress(String expectedAddress) {

        assertThat(locationDetailsResult).isNotNull();

        assertThat(locationDetailsResult.getLocation().getAddress())
                .isEqualTo(expectedAddress);
    }

    // Error Cases

    @Then("an error message {string} is returned")
    public void checkErrorMessage(String expectedMessage) {

        assertThat(context.getRefusalMessage()).isEqualTo(expectedMessage);
    }
}
