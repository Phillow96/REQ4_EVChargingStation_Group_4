package org.example;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Manages Top-ups, billing and the Transaction History (EP-4, US-8.3, US-8.4).
 */
public class TransactionManager {

    private final CustomerManager customerManager;

    public TransactionManager(CustomerManager customerManager) {
        this.customerManager = customerManager;
    }

    /** Tops up the Prepaid Account and records the Top-up in the Transaction History. */
    public TransactionManager topUp(String customerName, double amount, LocalDateTime date) {
        throw new UnsupportedOperationException("TODO US-4.2");
    }

    /**
     * Calculates the Charging Costs of a completed Charging Session with its Starting Rates,
     * deducts them from the Prepaid Account and records the Transaction.
     */
    public Transaction billChargingSession(ChargingSession session) {
        throw new UnsupportedOperationException("TODO US-4.1");
    }

    /** Returns all Transactions of the Customer, sorted by date. */
    public List<Transaction> readTransactionHistory(String customerName) {
        throw new UnsupportedOperationException("TODO US-4.2, US-8.3");
    }
}
