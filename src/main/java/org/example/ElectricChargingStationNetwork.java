package org.example;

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

        // ===================== CREATE =====================
        System.out.println("=== CREATE: 10 Charging Locations, 2 to 5 Charging Points each, 5 Customers ===\n");

        for (String[] site : SITES) {
            locationManager.createChargingLocation(site[0], site[1]);
        }

        for (int s = 0; s < SITES.length; s++) {
            for (int p = 1; p <= POINTS_PER_SITE[s]; p++) {
                pointManager.createChargingPoint(
                        String.format("CP-%02d-%d", s + 1, p),
                        p % 2 == 0 ? "DC" : "AC",
                        SITES[s][0]);
            }
        }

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

        // ================= EP-8: OWNER VIEW =================
        ownerFeatures(customerManager);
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
}