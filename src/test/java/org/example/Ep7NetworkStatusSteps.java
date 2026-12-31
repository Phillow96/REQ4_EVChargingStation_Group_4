package org.example;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps of ep7_monitor_network_operations.feature. */
public class Ep7NetworkStatusSteps {

    private final TestContext context;
    private List<ChargingPoint> filteredPoints;
    private ChargingPoint inspectedPoint;
    private String operatingStatus;
    private List<ChargingLocationDetails> locationOverview;

    public Ep7NetworkStatusSteps(TestContext context) {
        this.context = context;
    }

    private ChargingLocationManager locations() {
        return context.getNetwork().getChargingLocationManager();
    }

    private ChargingPointManager points() {
        return context.getNetwork().getChargingPointManager();
    }

    // US-7.4 - Identify occupied and out-of-order Charging Points

    @When("the CPO requests all Charging Points with state {string}")
    public void requestChargingPointsByState(String state) {
        // Include both AC and DC Charging Points.
        filteredPoints = points().filterChargingPoints(null, state);
    }

    @Then("the filtered Charging Points are:")
    public void checkFilteredChargingPoints(DataTable table) {
        List<String> expectedNames = table.asList(String.class);

        // Verify that exactly the expected Charging Points are returned.
        assertThat(filteredPoints)
                .extracting(ChargingPoint::getName)
                .containsExactlyInAnyOrderElementsOf(expectedNames);
    }

    // US-7.3 - Inspect an individual Charging Point

    @When("the CPO inspects Charging Point {string}")
    public void inspectChargingPoint(String name) {
        // Capture the error if the requested Charging Point does not exist.
        context.capture(() ->
                inspectedPoint = points().readChargingPoint(name));
    }

    @Then("the inspected Charging Point has Mode {string} and State {string}")
    public void checkInspectedChargingPoint(String mode, String state) {
        assertThat(inspectedPoint).isNotNull();
        assertThat(inspectedPoint.getChargingMode()).isEqualTo(mode);
        assertThat(inspectedPoint.getChargingState()).isEqualTo(state);
    }

    // US-7.2 - Read the operating status of a Charging Location

    @When("the CPO requests the operating status of {string}")
    public void requestOperatingStatus(String locationName) {
        // Capture the error if the Charging Location does not exist.
        context.capture(() ->
                operatingStatus = locations().readOperatingStatus(locationName));
    }

    @Then("the operating status is {string}")
    public void checkOperatingStatus(String expectedStatus) {
        assertThat(operatingStatus).isEqualTo(expectedStatus);
    }

    // US-7.1 - View the Charging Location Overview

    @When("the CPO requests the Charging Location Overview")
    public void requestChargingLocationOverview() {
        locationOverview = context.getNetwork()
                .readChargingLocationOverview();
    }

    @Then("the overview contains exactly the following Charging Locations:")
    public void checkOverviewLocations(DataTable table) {

        assertThat(locationOverview)
                .extracting(details -> details.getLocation().getName())
                .containsExactlyInAnyOrderElementsOf(
                        table.asList(String.class));
    }

    // Find a location within the returned overview.
    private ChargingLocationDetails findOverviewLocation(String name) {

        return locationOverview.stream()
                .filter(details -> details.getLocation().getName().equals(name))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Location missing from overview: " + name));
    }

    @Then("the overview contains the following current Pricing Rates:")
    public void checkOverviewPricingRates(DataTable table) {

        // Verify all four current tariffs for each expected location.
        for (Map<String, String> row : table.asMaps()) {

            PricingRates rates = findOverviewLocation(
                    row.get("Charging Location")).getPricingRates();

            assertThat(rates).isNotNull();

            assertThat(rates.getAcEnergyRate()).isEqualTo(
                    Double.parseDouble(row.get("AC Energy Rate")));

            assertThat(rates.getDcEnergyRate()).isEqualTo(
                    Double.parseDouble(row.get("DC Energy Rate")));

            assertThat(rates.getAcParkingRate()).isEqualTo(
                    Double.parseDouble(row.get("AC Parking Rate")));

            assertThat(rates.getDcParkingRate()).isEqualTo(
                    Double.parseDouble(row.get("DC Parking Rate")));
        }
    }

    @Then("the overview contains the following Charging Points:")
    public void checkOverviewChargingPoints(DataTable table) {

        // Compare the complete set of returned points with the expected table.
        List<List<String>> actualPoints = locationOverview.stream()
                .flatMap(details -> details.getChargingPoints().stream()
                        .map(point -> List.of(
                                details.getLocation().getName(),
                                point.getName(),
                                point.getChargingMode(),
                                point.getChargingState())))
                .toList();

        List<List<String>> expectedPoints = table.asLists(String.class);

        assertThat(actualPoints)
                .containsExactlyInAnyOrderElementsOf(
                        expectedPoints.subList(1, expectedPoints.size()));
    }

    @Then("the overview shows no valid Pricing Rates for {string}")
    public void checkMissingPricingRates(String name) {
        assertThat(findOverviewLocation(name).getPricingRates()).isNull();
    }

    @Then("the Charging Location Overview is empty")
    public void checkEmptyOverview() {
        assertThat(locationOverview).isEmpty();
    }
}