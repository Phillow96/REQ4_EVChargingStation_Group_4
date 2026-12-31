package org.example;

import java.time.LocalDateTime;

/**
 * Main class of the project.
 * Showcases the execution of the business logic independently of the
 * step definitions test code, as required by the Coding Guidelines.
 */
public class ElectricChargingStationNetwork {

    private static final String[][] SITES = {
            {"Vienna Central",      "Am Hauptbahnhof 1, 1100 Wien"},
            {"Vienna Floridsdorf",  "Schlosshofer Strasse 5, 1210 Wien"},
            {"Vienna Simmering",    "Simmeringer Hauptstrasse 96, 1110 Wien"},
            {"Vienna Donaustadt",   "Wagramer Strasse 94, 1220 Wien"},
            {"Vienna Favoriten",    "Favoritenstrasse 210, 1100 Wien"},
            {"Vienna Liesing",      "Breitenfurter Strasse 372, 1230 Wien"},
            {"Vienna Hietzing",     "Hietzinger Hauptstrasse 22, 1130 Wien"},
            {"Vienna Ottakring",    "Thaliastrasse 125, 1160 Wien"},
            {"Vienna Leopoldstadt", "Praterstrasse 60, 1020 Wien"},
            {"Vienna Meidling",     "Meidlinger Hauptstrasse 7, 1120 Wien"}};

    private static final int[] POINTS_PER_SITE = {5, 2, 3, 4, 2, 3, 5, 2, 4, 3};

    private static final String[] CUSTOMERS =
            {"Anna Berger", "Ada Lovelace", "Max Muster", "Tim Messer", "Eva Weiss"};

    public static void main(String[] args) {

        EVChargingNetwork network = new EVChargingNetwork("Vienna EV Power");
        ChargingLocationManager locationManager = network.getChargingLocationManager();
        ChargingPointManager pointManager = network.getChargingPointManager();
        CustomerManager customerManager = network.getCustomerManager();
        PricingRatesManager pricingRatesManager = network.getPricingRatesManager();

        // ===================== CREATE =====================
        System.out.println("=== CREATE: 10 Charging Locations, 2 to 5 Charging Points each, 5 Customers ===\n");

        for (String[] site : SITES) {
            locationManager.createChargingLocation(site[0], site[1]);
        }

        for (int s = 0; s < SITES.length; s++) {
            for(int p = 1; p <= POINTS_PER_SITE[s]; p++){
                pointManager.createChargingPoint(
                        String.format("CP-%02d-%d", s + 1, p),
                        p % 2 == 0 ? "DC" : "AC",
                        SITES[s][0]);
            }
        }

        // Pricing Rates for the first three Charging Locations
        // Vienna Central gets a historic and a current set to show that
        // readChargingLocationDetails always returns the currently valid one
        for (int i = 0; i < 3; i++) {
            pricingRatesManager.createPricingRates(locationManager.readChargingLocation(SITES[i][0]),
                    new PricingRates("PR-" + (i + 1) + "-2026",
                        LocalDateTime.now().minusDays(1),
                        0.49, 0.69, 0.02, 0.05));
        }
        pricingRatesManager.createPricingRates(
                locationManager.readChargingLocation("Vienna Central"),
                new PricingRates("PR-1-2025", LocalDateTime.now().minusYears(1),
                        0.39, 0.59, 0.01, 0.03));


        for (String customer : CUSTOMERS) {
            customerManager.registerCustomer(customer);
        }

        System.out.println(locationManager);
        System.out.println(pointManager);
        System.out.println(customerManager);

        // ====================== READ ======================
        System.out.println("\n=== READ ===");
        System.out.println("Charging Locations: " + locationManager.getNumberOfChargingLocations());
        System.out.println("Customers:          " + customerManager.getRegisteredCustomers());

        System.out.println("\nCharging Points at \"Vienna Central\":");
        for (ChargingPoint point : pointManager.readChargingPoints("Vienna Central")) {
            System.out.println("  " + point);
        }

        System.out.println("\n" + customerManager.readCustomer("Anna Berger"));

        // US-2.6: Charging Location Details including Pricing Rates
        System.out.println("\n--- Charging Location Details (US-2.6) ---");
        ChargingLocationDetails details = network.readChargingLocationDetails("Vienna Central");
        System.out.println(details);
        System.out.println("Address:        " + details.getLocation().getAddress());
        System.out.println("Charging Points:");
        for (ChargingPoint point : details.getChargingPoints()) {
            System.out.println("  " + point);
        }
        PricingRates current = details.getPricingRates();
        System.out.printf("Pricing Rates %s valid from %s%n",
                current.getPricingRatesId(),
                current.getValidFrom().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));

        System.out.printf("  Energy  AC %.2f EUR/kWh | DC %.2f EUR/kWh%n",
                current.getAcEnergyRate(), current.getDcEnergyRate());
        System.out.printf("  Parking AC %.2f EUR/min | DC %.2f EUR/min%n",
                current.getAcParkingRate(), current.getDcParkingRate());

        // ===================== UPDATE =====================
        System.out.println("\n=== UPDATE ===");

        pointManager.updateChargingState("CP-01-1", "occupied");
        pointManager.updateChargingState("CP-01-2", "out of order");
        System.out.println(pointManager.readChargingPoint("CP-01-1"));
        System.out.println(pointManager.readChargingPoint("CP-01-2"));

        locationManager.updateChargingLocation(
                "Vienna Meidling", "Vienna Meidling Nord", "Meidlinger Hauptstrasse 9, 1120 Wien");
        System.out.println(locationManager.readChargingLocation("Vienna Meidling Nord"));

        customerManager.readCustomer("Anna Berger").getPrepaidAccount().topUp(25.00);
        customerManager.readCustomer("Anna Berger").getPrepaidAccount().topUp(17.00);
        System.out.println(customerManager.readCustomer("Anna Berger"));

        // ================ ERROR & EDGE CASES ================
        System.out.println("\n=== ERROR & EDGE CASES ===");

        refused(() -> customerManager.registerCustomer(""));
        refused(() -> customerManager.registerCustomer("Anna Berger"));
        refused(() -> customerManager.readCustomer("Felix Gruber"));
        refused(() -> customerManager.readCustomer("Anna Berger").getPrepaidAccount().topUp(-5.00));
        refused(() -> locationManager.createChargingLocation("Vienna Central", "duplicate"));
        refused(() -> locationManager.readChargingLocation("Vienna Donaupark"));
        refused(() -> pointManager.createChargingPoint("CP-99", "Wireless", "Vienna Central"));
        refused(() -> pointManager.createChargingPoint("CP-98", "AC", "Vienna Donaupark"));
        refused(() -> pointManager.readChargingPoint("CP-99"));
        refused(() -> network.readChargingLocationDetails("Vienna Donapark"));
        refused(() -> network.readChargingLocationDetails("Vienna Ottakring"));
        // ================= EP-8: OWNER VIEW =================
        ownerFeatures(customerManager);

        // EP-7: Demonstrate network monitoring independently of Cucumber.
        monitorNetworkOperations(network);
    }

    // ==========================================
    // EP-8: OWNER CUSTOMER ACCOUNT MANAGEMENT
    // ==========================================

    public static void ownerFeatures(CustomerManager customers) {

        System.out.println();
        System.out.println("=== OWNER CUSTOMER ACCOUNT MANAGEMENT ===");

        // US-8.1: Access registered Prepaid Accounts
        System.out.println();
        System.out.println("US-8.1: Registered Prepaid Accounts");
        System.out.println("Total registered Customers: " + customers.getRegisteredCustomers());

        // US-8.2: See each Customer's current Account Balance
        System.out.println();
        System.out.println("US-8.2: Current Account Balances");
        for (Customer customer : customers.getAllCustomers()) {
            System.out.printf("%-20s | Account Balance: %.2f EUR%n",
                    customer.getName(),
                    customer.getPrepaidAccount().getBalance());
        }

        System.out.println();
        System.out.println("Owner account overview completed.");
    }

    /** Runs a request that is expected to be refused and prints the reason. */
    private static void refused(Runnable request) {
        try {
            request.run();
            System.out.println("  NOT refused - unexpected");
        } catch (ChargingNetworkException exception) {
            System.out.println("  refused: " + exception.getMessage());
        }
    }

    /**
     * EP-7: Demonstrates the CPO's network monitoring functionality
     * independently of the BDD Step Definitions.
     */
    public static void monitorNetworkOperations(EVChargingNetwork network) {

        ChargingLocationManager locations =
                network.getChargingLocationManager();

        ChargingPointManager points =
                network.getChargingPointManager();

        System.out.println("\n=== EP-7: MONITOR NETWORK OPERATIONS ===");

        // US-7.1 - View all locations with current prices and point states.
        System.out.println("\n--- US-7.1: Charging Location Overview ---");

        for (ChargingLocationDetails details :
                network.readChargingLocationOverview()) {

            System.out.println("\n" + details.getLocation());

            PricingRates rates = details.getPricingRates();

            // Locations without valid tariffs remain visible to the CPO.
            if (rates != null) {
                System.out.println(rates);
            } else {
                System.out.println("No valid Pricing Rates configured.");
            }

            for (ChargingPoint point : details.getChargingPoints()) {
                System.out.println("  " + point);
            }
        }

        // US-7.2 - View the operating status of each location.
        System.out.println("\n--- US-7.2: Operating Status ---");

        for (ChargingLocation location : locations.readChargingLocations()) {
            System.out.println(location.getName() + ": "
                    + locations.readOperatingStatus(location.getName()));
        }

        // US-7.3 - Inspect individual Charging Points.
        System.out.println("\n--- US-7.3: Inspect Charging Points ---");

        System.out.println(points.readChargingPoint("CP-01-1"));
        System.out.println(points.readChargingPoint("CP-01-2"));

        // US-7.4 - Identify occupied and out-of-order Charging Points.
        System.out.println("\n--- US-7.4: Occupied Charging Points ---");

        for (ChargingPoint point :
                points.filterChargingPoints(null, "occupied")) {

            System.out.println(point.getLocationName() + ": " + point);
        }

        System.out.println("\n--- US-7.4: Out-of-order Charging Points ---");

        for (ChargingPoint point :
                points.filterChargingPoints(null, "out of order")) {

            System.out.println(point.getLocationName() + ": " + point);
        }

        System.out.println("\nNetwork monitoring completed.");
    }
}