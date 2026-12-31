package org.example;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TransactionManagerTest {

    @Test
    public void billACChargingSession() {

        EVChargingNetwork network =
                new EVChargingNetwork("Vienna EV Power");

        network.getCustomerManager().registerCustomer("Anna Berger");

        Customer customer =
                network.getCustomerManager().readCustomer("Anna Berger");

        network.getTransactionManager().topUp(
        "Anna Berger", 20.00,
        LocalDateTime.of(2027, 1, 2, 9, 0));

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

        List<Transaction> history = network.getTransactionManager()
                .readTransactionHistory("Anna Berger");

        assertThat(history).hasSize(2);
        assertThat(history.get(0).isTopUp()).isTrue();
        assertThat(history.get(0).getAmount()).isEqualTo(20.00);
        assertThat(history.get(1).isTopUp()).isFalse();
        assertThat(history.get(1).getAmount()).isEqualTo(-6.90);

        Transaction selectedTransaction = network.getTransactionManager()
                .readTransaction("Anna Berger", 2);

        assertThat(selectedTransaction.getTransactionNumber()).isEqualTo(2);
        assertThat(selectedTransaction.isTopUp()).isFalse();

        ChargingSession selectedSession = selectedTransaction.getChargingSession();

        assertThat(selectedSession.getChargingLocation().getName())
                .isEqualTo("Vienna Central");

        assertThat(selectedSession.getChargingPoint().getName())
                .isEqualTo("CP-01");

        assertThat(selectedSession.getChargingPoint().getChargingMode())
                .isEqualTo("AC");

        assertThat(selectedSession.getChargingDuration()).isEqualTo(30L);
        assertThat(selectedSession.getChargedEnergy()).isEqualTo(12.0);
        assertThat(selectedTransaction.getAmount()).isEqualTo(-6.90);
    }

    @Test
    public void billDCChargingSession() {

        EVChargingNetwork network =
                new EVChargingNetwork("Vienna EV Power");

        network.getCustomerManager().registerCustomer("Anna Berger");

        Customer customer =
                network.getCustomerManager().readCustomer("Anna Berger");

        network.getTransactionManager().topUp(
        "Anna Berger", 20.00,
        LocalDateTime.of(2027, 1, 2, 9, 0));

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

    @Test
    public void readTransactionHistorySortedByDate() {

        EVChargingNetwork network =
                new EVChargingNetwork("Vienna EV Power");

        network.getCustomerManager().registerCustomer("Anna Berger");

        LocalDateTime firstDate =
                LocalDateTime.of(2027, 1, 2, 9, 0);

        LocalDateTime secondDate =
                LocalDateTime.of(2027, 1, 2, 11, 0);

        network.getTransactionManager()
                .topUp("Anna Berger", 10.00, secondDate);

        network.getTransactionManager()
                .topUp("Anna Berger", 20.00, firstDate);

        List<Transaction> history = network.getTransactionManager()
                .readTransactionHistory("Anna Berger");

        assertThat(history).hasSize(2);
        assertThat(history.get(0).getDate()).isEqualTo(firstDate);
        assertThat(history.get(0).getAmount()).isEqualTo(20.00);
        assertThat(history.get(1).getDate()).isEqualTo(secondDate);
        assertThat(history.get(1).getAmount()).isEqualTo(10.00);

        assertThat(network.getCustomerManager()
                .readCustomer("Anna Berger")
                .getPrepaidAccount().getBalance()).isEqualTo(30.00);
    }
}