package org.example;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class TransactionManagerTest {

    @Test
    public void billACChargingSession() {

        EVChargingNetwork network =
                new EVChargingNetwork("Vienna EV Power");

        network.getCustomerManager().registerCustomer("Anna Berger");

        Customer customer =
                network.getCustomerManager().readCustomer("Anna Berger");

        customer.getPrepaidAccount().topUp(20.00);

        network.getChargingLocationManager()
                .createChargingLocation("Vienna Central", "Test Street 1");

        ChargingLocation location = network.getChargingLocationManager()
                .readChargingLocation("Vienna Central");

        network.getChargingPointManager()
                .createChargingPoint("CP-01", "AC", location.getName());

        ChargingPoint point = network.getChargingPointManager()
                .readChargingPoint("CP-01");

        LocalDateTime start = LocalDateTime.of(2027, 1, 2, 10, 0);

        PricingRates rates = new PricingRates(
                "PR-01", start.minusHours(1),
                0.45, 0.65, 0.05, 0.10);

        network.getPricingRatesManager()
                .createPricingRates(location, rates);

        ChargingSession session = new ChargingSession(
                customer, location, point, rates, start);

        session.complete(start.plusMinutes(30), 12.0);

        Transaction transaction = network.getTransactionManager()
                .billChargingSession(session);

        assertThat(transaction.getAmount()).isEqualTo(-6.90);
        assertThat(customer.getPrepaidAccount().getBalance())
                .isEqualTo(13.10);
    }

    @Test
    public void billDCChargingSession() {

        EVChargingNetwork network =
                new EVChargingNetwork("Vienna EV Power");

        network.getCustomerManager().registerCustomer("Anna Berger");

        Customer customer =
                network.getCustomerManager().readCustomer("Anna Berger");

        customer.getPrepaidAccount().topUp(20.00);

        network.getChargingLocationManager()
                .createChargingLocation("Vienna Central", "Test Street 1");

        ChargingLocation location = network.getChargingLocationManager()
                .readChargingLocation("Vienna Central");

        network.getChargingPointManager()
                .createChargingPoint("CP-01", "DC", location.getName());

        ChargingPoint point = network.getChargingPointManager()
                .readChargingPoint("CP-01");

        LocalDateTime start = LocalDateTime.of(2027, 1, 2, 10, 0);

        PricingRates rates = new PricingRates(
                "PR-01", start.minusHours(1),
                0.45, 0.65, 0.05, 0.10);

        network.getPricingRatesManager()
                .createPricingRates(location, rates);

        ChargingSession session = new ChargingSession(
                customer, location, point, rates, start);

        session.complete(start.plusMinutes(20), 20.0);

        Transaction transaction = network.getTransactionManager()
                .billChargingSession(session);

        assertThat(transaction.getAmount()).isEqualTo(-15.00);

        assertThat(customer.getPrepaidAccount().getBalance())
                .isEqualTo(5.00);
    }
}