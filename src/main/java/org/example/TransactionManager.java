package org.example;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;

/**
 * Manages Top-ups, billing and the Transaction History (EP-4, US-8.3, US-8.4).
 */
public class TransactionManager {

    private final CustomerManager customerManager;
    private final Map<Customer, List<Transaction>> transactionsByCustomer;
    private int nextTransactionNumber = 1;

    public TransactionManager(CustomerManager customerManager) {
        this.customerManager = customerManager;
        this.transactionsByCustomer = new HashMap<>();
    }

    /** Tops up the Prepaid Account and records the Top-up in the Transaction History. */
    public TransactionManager topUp(String customerName,
                                    double amount,
                                    LocalDateTime date) {

        Customer customer = customerManager.readCustomer(customerName);

        customer.getPrepaidAccount().topUp(amount);

        Transaction transaction = new Transaction(
                nextTransactionNumber++, date, amount);

        if (!transactionsByCustomer.containsKey(customer)) {
            transactionsByCustomer.put(customer, new ArrayList<>());
        }

        transactionsByCustomer.get(customer).add(transaction);

        return this;
    }

    /**
     * Calculates the Charging Costs of a completed Charging Session with its Starting Rates,
     * deducts them from the Prepaid Account and records the Transaction.
     */
    public Transaction billChargingSession(ChargingSession session) {

        PricingRates rates = session.getStartingRates();

        double energyRate;
        double parkingRate;

        if (session.getChargingPoint().getChargingMode().equals("AC")) {
            energyRate = rates.getAcEnergyRate();
            parkingRate = rates.getAcParkingRate();
        } else {
            energyRate = rates.getDcEnergyRate();
            parkingRate = rates.getDcParkingRate();
        }

        double energyCosts = session.getChargedEnergy() * energyRate;
        double parkingCosts = session.getChargingDuration() * parkingRate;

        double chargingCosts = Math.round(
                (energyCosts + parkingCosts) * 100.0) / 100.0;

        Customer customer = session.getCustomer();
        customer.getPrepaidAccount().deduct(chargingCosts);

        Transaction transaction = new Transaction(
                nextTransactionNumber++,
                session.getStartedAt(),
                -chargingCosts,
                session);

        if (!transactionsByCustomer.containsKey(customer)) {
            transactionsByCustomer.put(customer, new ArrayList<>());
        }

        transactionsByCustomer.get(customer).add(transaction);

        return transaction;
    }

    /** Returns all Transactions of the Customer, sorted by date. */
    public List<Transaction> readTransactionHistory(String customerName) {

        Customer customer = customerManager.readCustomer(customerName);

        List<Transaction> transactions = new ArrayList<>(
                transactionsByCustomer.getOrDefault(customer, List.of()));

        transactions.sort(Comparator.comparing(Transaction::getDate));

        return transactions;
    }

    public Transaction readTransaction(String customerName, int transactionNumber) {

        for (Transaction transaction : readTransactionHistory(customerName)) {

            if (transaction.getTransactionNumber() == transactionNumber) {
                return transaction;
            }
        }

        throw new ChargingNetworkException("Unknown Transaction");
    }
}
