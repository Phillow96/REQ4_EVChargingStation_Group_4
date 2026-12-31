package org.example;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps of set-up-ev-charging-network.feature. */
public class Ep5NetworkSetupSteps {

    private final TestContext context;
    private List<ChargingPoint> lastReturnedPoints;

    public Ep5NetworkSetupSteps(TestContext context) {
        this.context = context;
    }

    private ChargingLocationManager locations() {
        return context.getNetwork().getChargingLocationManager();
    }

    private ChargingPointManager points() {
        return context.getNetwork().getChargingPointManager();
    }

    @When("the CPO adds the Charging Location {string} at {string}")
    public void theCpoAddsTheChargingLocationAt(String name, String address) {
        context.capture(() -> locations().createChargingLocation(name, address));
    }

    @Then("the Charging Location {string} exists in the EV Charging Network")
    public void theChargingLocationExistsInTheEVChargingNetwork(String name) {
        ChargingLocation loc = locations().readChargingLocation(name);
        assertThat(loc).isNotNull();
    }

    @When("the CPO adds the Charging Point {string} with Mode {string} to Charging Location {string}")
    public void theCpoAddsTheChargingPointWithModeToChargingLocation(String pointName, String mode, String locationName) {
        context.capture(() -> points().createChargingPoint(pointName, mode, locationName));
    }

    @Then("the Charging Point {string} exists in the Charging Location {string}")
    public void theChargingPointExistsInTheChargingLocation(String pointName, String locationName) {
        ChargingPoint point = points().readChargingPoint(pointName);
        assertThat(point).isNotNull();
    }

    @When("the following Charging Points are added to Charging Location {string}:")
    public void theFollowingChargingPointsAreAddedToChargingLocation(String locationName, DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String pointName = dataTable.cell(i, 0);
            String mode = dataTable.cell(i, 1);
            points().createChargingPoint(pointName, mode, locationName);
        }
    }


    @Then("the address of the Charging Location {string} is {string}")
    public void theAddressOfTheChargingLocationIs(String locationName, String expectedAddress) {
        ChargingLocation loc = locations().readChargingLocation(locationName);
        assertThat(loc.getAddress()).isEqualTo(expectedAddress);
    }

    @Given("the Charging Location {string} at {string} exists in the EV Charging Network")
    public void theChargingLocationAtExistsInTheEVChargingNetwork(String name, String address) {
        locations().createChargingLocation(name, address);
    }

    @When("the CPO updates the address of the Charging Location {string} to {string}")
    public void theCpoUpdatesTheAddressOfTheChargingLocationTo(String oldName, String newAddress) {
        context.capture(() -> locations().updateChargingLocation(oldName, oldName, newAddress));
    }

    @When("the CPO adds the following Charging Locations to the EV Charging Network:")
    public void theCpoAddsTheFollowingChargingLocationsToTheEVChargingNetwork(DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String name = dataTable.cell(i, 0);
            String address = dataTable.cell(i, 1);
            locations().createChargingLocation(name, address);
        }
    }

    @Then("{int} Charging Locations exist in the EV Charging Network")
    public void chargingLocationsExistInTheEVChargingNetwork(int expectedCount) {
        assertThat(locations().getLocations()).hasSize(expectedCount);
    }

    @Given("the following Charging Locations exist in the EV Charging Network:")
    public void theFollowingChargingLocationsExistInTheEVChargingNetwork(DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String name = dataTable.cell(i, 0);
            String address = dataTable.cell(i, 1);
            locations().createChargingLocation(name, address);
        }
    }

    @When("the CPO assigns the following Charging Points to the Charging Locations:")
    public void theCpoAssignsTheFollowingChargingPointsToTheChargingLocations(DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String locationName = dataTable.cell(i, 0);
            String pointName = dataTable.cell(i, 1);
            String mode = dataTable.cell(i, 2);
            points().createChargingPoint(pointName, mode, locationName);
        }
    }

    @Then("the Charging Location {string} has {int} Charging Points")
    public void theChargingLocationHasChargingPoints(String locationName, int expectedCount) {
        ChargingLocation loc = locations().readChargingLocation(locationName);
        assertThat(loc.getChargingPoints()).hasSize(expectedCount);
    }

    @When("the CPO assigns the following Charging Points to {string}:")
    public void theCpoAssignsTheFollowingChargingPointsTo(String locationName, DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String pointName = dataTable.cell(i, 0);
            String mode = dataTable.cell(i, 1);
            points().createChargingPoint(pointName, mode, locationName);
        }
    }

    @Then("the following Charging Points exist at {string}:")
    public void theFollowingChargingPointsExistAt(String locationName, DataTable dataTable) {
        List<ChargingPoint> points = points().readChargingPoints(locationName);
        for (int i = 1; i < dataTable.height(); i++) {
            String expectedPointName = dataTable.cell(i, 0);
            String expectedMode = dataTable.cell(i, 1);

            ChargingPoint found = points.stream()
                    .filter(p -> p.getName().equals(expectedPointName))
                    .findFirst()
                    .orElse(null);

            assertThat(found).isNotNull();
            assertThat(found.getChargingMode()).isEqualTo(expectedMode);
        }
    }

    @And("{string} has the following Charging Points:")
    public void hasTheFollowingChargingPoints(String locationName, DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String pointName = dataTable.cell(i, 0);
            String mode = dataTable.cell(i, 1);
            String state = dataTable.cell(i, 2);

            points().createChargingPointWithState(pointName, mode, state, locationName);
        }
    }

    @When("the CPO requests the Charging Points of {string}")
    public void theCpoRequestsTheChargingPointsOf(String locationName) {
        lastReturnedPoints = points().readChargingPoints(locationName);
    }

    @Then("the following Charging Points are returned:")
    public void theFollowingChargingPointsAreReturned(DataTable dataTable) {
        assertThat(lastReturnedPoints).isNotNull();
        for (int i = 1; i < dataTable.height(); i++) {
            String expectedPointName = dataTable.cell(i, 0);
            String expectedMode = dataTable.cell(i, 1);
            String expectedState = dataTable.cell(i, 2);

            ChargingPoint found = lastReturnedPoints.stream()
                    .filter(p -> p.getName().equals(expectedPointName))
                    .findFirst()
                    .orElse(null);

            assertThat(found).isNotNull();
            assertThat(found.getChargingMode()).isEqualTo(expectedMode);
            assertThat(found.getChargingState()).isEqualTo(expectedState);
        }
    }

    @When("the CPO assigns Charging Point {string} with Charging Mode {string} to {string}")
    public void theCpoAssignsChargingPointWithChargingModeTo(String pointName, String mode, String locationName) {
        context.capture(() -> points().createChargingPoint(pointName, mode, locationName));

    }
}
