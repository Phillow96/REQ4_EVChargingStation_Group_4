package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * State shared by all step definition classes of one scenario.
 * cucumber-picocontainer creates one new instance per scenario and passes it to
 * the constructor of every step definition class.
 */
public class TestContext {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private EVChargingNetwork network;
    private String refusalMessage;

    public void operateNetwork(String networkName) {
        network = new EVChargingNetwork(networkName);
        refusalMessage = null;
    }

    public EVChargingNetwork getNetwork() {
        return network;
    }

    /** Runs a request and keeps the message if the EV Charging Network refuses it. */
    public void capture(Runnable request) {
        refusalMessage = null;
        try {
            request.run();
        } catch (ChargingNetworkException exception) {
            refusalMessage = exception.getMessage();
        }
    }

    public String getRefusalMessage() {
        return refusalMessage;
    }

    /** Parses a point in time of a feature file, e.g. "2027-01-04 14:00". */
    public static LocalDateTime time(String text) {
        return LocalDateTime.parse(text, TIME);
    }
}
