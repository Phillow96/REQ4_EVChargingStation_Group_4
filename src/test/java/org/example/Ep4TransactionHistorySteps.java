package org.example;

/** Steps of ep4_transaction_history.feature. */
public class Ep4TransactionHistorySteps {

    private final TestContext context;

    public Ep4TransactionHistorySteps(TestContext context) {
        this.context = context;
    }

    private TransactionManager transactions() {
        return context.getNetwork().getTransactionManager();
    }
}
