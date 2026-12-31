package org.example;

import java.time.LocalDateTime;

/**
 * One entry of the Transaction History (EP-4): a Top-up or a billed Charging Session.
 */
public class Transaction {

    private final LocalDateTime date;
    private final double amount;
    private final ChargingSession chargingSession;
    private final int transactionNumber;

    public Transaction(int transactionNumber, LocalDateTime date, double amount) {
        this(transactionNumber, date, amount, null);
    }

    public Transaction(int transactionNumber, LocalDateTime date, double amount,
                       ChargingSession chargingSession) {
        this.transactionNumber = transactionNumber;
        this.date = date;
        this.amount = amount;
        this.chargingSession = chargingSession;
    }

    public int getTransactionNumber() {
        return this.transactionNumber;
    }

    public LocalDateTime getDate() {
        return this.date;
    }

    public double getAmount() {
        return this.amount;
    }

    public boolean isTopUp() {
        return this.chargingSession == null;
    }

    /** null for a Top-up. */
    public ChargingSession getChargingSession() {
        return this.chargingSession;
    }
}
