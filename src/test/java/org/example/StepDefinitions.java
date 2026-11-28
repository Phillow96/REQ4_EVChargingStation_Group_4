package org.example;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class StepDefinitions {

    private EVChargingNetwork network;
    private double returnedBalance;
    private String refusalMessage;
    private List<ChargingPoint> lastReturnedPoints;

    // New variables for Owner requirements
    private OwnerAccountSteps ownerAccountSteps;
    private List<Customer> returnedAccounts;

    // Managers
    private ChargingLocationManager manager;
    private ChargingPointManager pointManager;
    private PricingRatesManager pricingRatesManager;

    // Selected objects
    private ChargingLocation selectedLocation;

    // Test results
    private List<ChargingLocation> result;
    private List<ChargingPoint> chargingPointResult;
    private String chargingStateResult;
    private String errorMessage;
    private PricingRates pricingRatesResult;
    private ChargingLocationDetails locationDetailsResult;

    private CustomerManager customers() {
        return network.getCustomerManager();
    }

    private void capture(Runnable request) {
        refusalMessage = null;
        try {
            request.run();
        } catch (ChargingNetworkException exception) {
            refusalMessage = exception.getMessage();
        }
    }


    // ===================== GIVEN =====================
    @Given("the EV Charging Network {string} is in operation")
    public void theEvChargingNetworkIsInOperation(String networkName) {
        network = new EVChargingNetwork(networkName);
        manager = network.getChargingLocationManager();
        pointManager = network.getChargingPointManager();
        pricingRatesManager = network.getPricingRatesManager();
        returnedBalance = 0.0;
        refusalMessage = null;
        errorMessage = null;
        ownerAccountSteps = new OwnerAccountSteps(network.getCustomerManager());
    }

    @Then("the EV Charging Network holds the Customer {string}")
    public void theNetworkHoldsTheCustomer(String name) {
        assertThat(customers().holdsCustomer(name)).isTrue();
    }

    @Then("the Account Balance of the Customer {string} is {double} EUR")
    public void theAccountBalanceOfTheCustomerIs(String name, Double expected) {
        assertThat(customers().readCustomer(name).getPrepaidAccount().getBalance()).isEqualTo(expected);
        returnedBalance = 0.0;
        refusalMessage = null;
        // Initialize Owner functionality
        ownerAccountSteps =
                new OwnerAccountSteps(network.getCustomerManager());
    }

    @Given("the Customer {string} is registered in the EV Charging Network")
    public void theCustomerIsRegisteredInTheNetwork(String name) {
        capture(() -> customers().registerCustomer(name));
    }

    // ===================== WHEN =====================
    @When("the Customer {string} requests the Account Balance")
    public void theCustomerRequestsTheAccountBalance(String name) {
        capture(() -> returnedBalance =
                customers().readCustomer(name).getPrepaidAccount().getBalance());
    }

    @When("the Customer {string} completes the Registration")
    public void theCustomerCompletesTheRegistration(String name) {
        capture(() -> { customers().registerCustomer(name);
        });
    }

    @When("the Customer {string} tops up {double} EUR")
    public void theCustomerTopsUp(String name, Double amount) {
        capture(() ->
                customers().readCustomer(name).getPrepaidAccount().topUp(amount));
                returnedBalance = customers().readCustomer(name).getPrepaidAccount().getBalance();
    }

    @When("the following Customers complete the Registration:")
    public void theFollowingCustomersCompleteTheRegistration(DataTable table) {
        capture(() -> {
            for (Map<String, String> row : table.asMaps()) {
                customers().registerCustomer(row.get("Customer"));
            }
        });
    }


    // ===================== THEN =====================
    @Then("the number of registered Customers is {int}")
    public void theNumberOfRegisteredCustomersIs(int expected) {
        assertThat(customers().getRegisteredCustomers())
                .isEqualTo(expected);
    }


    @Then("an Account Balance of {double} EUR is returned")
    public void anAccountBalanceOfEURIsReturned(double expected) {
        assertEquals(expected, returnedBalance, 0.001);
    }

    @Then("the request is refused with the message {string}")
    public void theRequestIsRefusedWithTheMessage(String expected) {
        assertThat(refusalMessage).isEqualTo(expected);
    }


    // ==========================================
    // NEW: EP-8 OWNER CUSTOMER ACCOUNT MANAGEMENT
    // ==========================================

    // US-8.1: Access registered prepaid accounts

    @When("the Owner requests all registered Prepaid Accounts")
    public void ownerRequestsAllRegisteredPrepaidAccounts() {
        returnedAccounts = ownerAccountSteps.getRegisteredAccounts();
    }

    @Then("the Owner receives {int} Prepaid Accounts")
    public void ownerReceivesPrepaidAccounts(int expected) {
        assertThat(returnedAccounts).hasSize(expected);
    }

    @Then("the Owner can access the Prepaid Account of {string}")
    public void ownerCanAccessPrepaidAccount(String name) {
        assertThat(returnedAccounts)
                .anyMatch(customer ->
                        customer.getName().equals(name)
                                && customer.getPrepaidAccount() != null);
    }

    // US-8.2: See each customer's current account balance

    @When("the Owner requests the Account Balance of {string}")
    public void ownerRequestsAccountBalance(String name) {
        returnedBalance = ownerAccountSteps.getCustomerBalance(name);
    }

    @Then("the Owner receives an Account Balance of {double} EUR")
    public void ownerReceivesAccountBalance(double expected) {
        assertEquals(expected, returnedBalance, 0.001);
    }

    private ChargingLocationManager getLocationManager() {
        return network.getChargingLocationManager();
    }

    private ChargingPointManager getPointManager() {
        return network.getChargingPointManager();
    }

    @When("the CPO adds the Charging Location {string} at {string}")
    public void theCpoAddsTheChargingLocationAt(String name, String address) {
        capture(() -> getLocationManager().createChargingLocation(name, address));
    }

    @Then("the Charging Location {string} exists in the EV Charging Network")
    public void theChargingLocationExistsInTheEVChargingNetwork(String name) {
        ChargingLocation loc = getLocationManager().readChargingLocation(name);
        assertThat(loc).isNotNull();
    }

    @When("the CPO adds the Charging Point {string} with Mode {string} to Charging Location {string}")
    public void theCpoAddsTheChargingPointWithModeToChargingLocation(String pointName, String mode, String locationName) {
        capture(() -> getPointManager().createChargingPoint(pointName, mode, locationName));
    }

    @Then("the Charging Point {string} exists in the Charging Location {string}")
    public void theChargingPointExistsInTheChargingLocation(String pointName, String locationName) {
        ChargingPoint point = getPointManager().readChargingPoint(pointName);
        assertThat(point).isNotNull();
    }

    @When("the following Charging Points are added to Charging Location {string}:")
    public void theFollowingChargingPointsAreAddedToChargingLocation(String locationName, DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String pointName = dataTable.cell(i, 0);
            String mode = dataTable.cell(i, 1);
            getPointManager().createChargingPoint(pointName, mode, locationName);
        }
    }


    @Then("the address of the Charging Location {string} is {string}")
    public void theAddressOfTheChargingLocationIs(String locationName, String expectedAddress) {
        ChargingLocation loc = getLocationManager().readChargingLocation(locationName);
        assertThat(loc.getAddress()).isEqualTo(expectedAddress);
    }

    @Given("the Charging Location {string} at {string} exists in the EV Charging Network")
    public void theChargingLocationAtExistsInTheEVChargingNetwork(String name, String address) {
        getLocationManager().createChargingLocation(name, address);
    }

    @When("the CPO updates the address of the Charging Location {string} to {string}")
    public void theCpoUpdatesTheAddressOfTheChargingLocationTo(String oldName, String newAddress) {
        capture(() -> getLocationManager().updateChargingLocation(oldName, oldName, newAddress));
    }

    @When("the CPO adds the following Charging Locations to the EV Charging Network:")
    public void theCpoAddsTheFollowingChargingLocationsToTheEVChargingNetwork(DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String name = dataTable.cell(i, 0);
            String address = dataTable.cell(i, 1);
            getLocationManager().createChargingLocation(name, address);
        }
    }

    @Then("{int} Charging Locations exist in the EV Charging Network")
    public void chargingLocationsExistInTheEVChargingNetwork(int expectedCount) {
        assertThat(getLocationManager().getLocations()).hasSize(expectedCount);
    }

    @Given("the following Charging Locations exist in the EV Charging Network:")
    public void theFollowingChargingLocationsExistInTheEVChargingNetwork(DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String name = dataTable.cell(i, 0);
            String address = dataTable.cell(i, 1);
            getLocationManager().createChargingLocation(name, address);
        }
    }

    @When("the CPO assigns the following Charging Points to the Charging Locations:")
    public void theCpoAssignsTheFollowingChargingPointsToTheChargingLocations(DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String locationName = dataTable.cell(i, 0);
            String pointName = dataTable.cell(i, 1);
            String mode = dataTable.cell(i, 2);
            getPointManager().createChargingPoint(pointName, mode, locationName);
        }
    }

    @Then("the Charging Location {string} has {int} Charging Points")
    public void theChargingLocationHasChargingPoints(String locationName, int expectedCount) {
        ChargingLocation loc = getLocationManager().readChargingLocation(locationName);
        assertThat(loc.getChargingPoints()).hasSize(expectedCount);
    }

    @When("the CPO assigns the following Charging Points to {string}:")
    public void theCpoAssignsTheFollowingChargingPointsTo(String locationName, DataTable dataTable) {
        for (int i = 1; i < dataTable.height(); i++) {
            String pointName = dataTable.cell(i, 0);
            String mode = dataTable.cell(i, 1);
            getPointManager().createChargingPoint(pointName, mode, locationName);
        }
    }

    @Then("the following Charging Points exist at {string}:")
    public void theFollowingChargingPointsExistAt(String locationName, DataTable dataTable) {
        List<ChargingPoint> points = getPointManager().readChargingPoints(locationName);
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

            // Punkt erstellen (wird standardmäßig "available")
            getPointManager().createChargingPoint(pointName, mode, locationName);

            // Status nachträglich auf den gewünschten Wert (z.B. "occupied", "out of order") setzen
            ChargingPoint cp = getPointManager().readChargingPoint(pointName);
            if (cp != null) {
                assert state != null;
                cp.setChargingState(state);
            }
        }
    }

    @When("the CPO requests the Charging Points of {string}")
    public void theCpoRequestsTheChargingPointsOf(String locationName) {
        lastReturnedPoints = getPointManager().readChargingPoints(locationName);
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
            // Falls deine ChargingPoint-Klasse z.B. getChargingState() statt getState() hat:
            assertThat(found.getChargingState()).isEqualTo(expectedState);
        }
    }

    @When("the CPO assigns Charging Point {string} with Charging Mode {string} to {string}")
    public void theCpoAssignsChargingPointWithChargingModeTo(String pointName, String mode, String locationName) {
        capture(() -> getPointManager().createChargingPoint(pointName, mode, locationName));

    }
    // Epic 2 - Find Charging Location and Check Charging State

    // Background

    @Given("an EV Charging Network")
    public void createNetwork() {
        theEvChargingNetworkIsInOperation("Vienna EV Power");
    }

    // US-2.1 - View all Charging Locations

    @Given("the following Charging Locations exist:")
    public void createChargingLocations(DataTable table) {

        for (Map<String, String> row : table.asMaps()) {
            manager.createChargingLocation(
                    row.get("Charging Location"),
                    row.get("Address"));
        }
    }

    @When("the Customer requests all Charging Locations")
    public void requestChargingLocations() {
        result = manager.readChargingLocations();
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
        manager.createChargingLocation(name, "Test Street 1");
        selectedLocation = manager.readChargingLocation(name);
    }

    @Given("the Charging Location has the following Charging Points:")
    public void addChargingPoints(DataTable table) {

        for (Map<String, String> row : table.asMaps()) {
            pointManager.createChargingPoint(
                    row.get("Charging Point"),
                    row.get("Charging Mode"),
                    selectedLocation.getName());
        }
    }

    @When("the Customer requests the Charging Points of {string}")
    public void requestChargingPoints(String name) {


        try {
            ChargingLocation location = manager.readChargingLocation(name);
            chargingPointResult = pointManager.readChargingPoints(location);
        } catch (ChargingNetworkException e) {
            errorMessage = e.getMessage();
        }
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

        manager.createChargingLocation("Vienna Central", "Test Street 1");

        ChargingLocation location =
                manager.readChargingLocation("Vienna Central");

        pointManager.createChargingPoint(name, "AC", location.getName());

        pointManager.updateChargingState(name, state);
    }

    @When("the Customer requests the Charging State of {string}")
    public void requestChargingState(String name) {

        try {
            chargingStateResult = pointManager.readChargingState(name);
        } catch (ChargingNetworkException e) {
            errorMessage = e.getMessage();
        }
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

        pricingRatesManager.createPricingRates(selectedLocation, rates);
    }

    @When("the Customer requests the Pricing Rates of {string}")
    public void requestPricingRates(String name) {

        ChargingLocation location = manager.readChargingLocation(name);

        try {
            pricingRatesResult =
                    pricingRatesManager.getCurrentPricingRates(location);
        } catch (ChargingNetworkException e) {
            errorMessage = e.getMessage();
        }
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

            pricingRatesManager.createPricingRates(selectedLocation, rates);
        }
    }

    // US-2.6 - View Charging Location Details
    @Given("the Charging Location {string} with Address {string} exists")
    public void createChargingLocationWithAddress(String name, String address) {

        manager.createChargingLocation(name, address);

        selectedLocation = manager.readChargingLocation(name);
    }

    @When("the Customer requests the details of {string}")
    public void requestLocationDetails(String name) {

        try {
            locationDetailsResult =
                    network.readChargingLocationDetails(name);

            chargingPointResult =
                    locationDetailsResult.getChargingPoints();

            pricingRatesResult =
                    locationDetailsResult.getPricingRates();

        } catch (ChargingNetworkException e) {
            errorMessage = e.getMessage();
        }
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

        assertThat(errorMessage).isEqualTo(expectedMessage);
    }
}
