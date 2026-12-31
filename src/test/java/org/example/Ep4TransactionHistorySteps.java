package org.example;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps of ep4_transaction_history.feature. */
public class Ep4TransactionHistorySteps {

    private final TestContext context;
    private List<Transaction> returnedTransactions;

    public Ep4TransactionHistorySteps(TestContext context) {
        this.context = context;
    }

    private TransactionManager transactions() {
        return context.getNetwork().getTransactionManager();
    }

    // US-4.2 - View Transaction History

    @When("the Customer {string} tops up {double} EUR on {string}")
    public void customerTopsUp(String customerName, double amount, String date) {

        transactions().topUp(customerName, amount, TestContext.time(date));
    }

    @When("the Customer {string} requests the Transaction History")
    public void requestTransactionHistory(String customerName) {

        returnedTransactions =
                transactions().readTransactionHistory(customerName);
    }

    @Then("the following Transactions are returned:")
    public void checkTransactionHistory(DataTable table) {

        List<Map<String, String>> rows = table.asMaps();

        assertThat(returnedTransactions).hasSize(rows.size());

        for (int i = 0; i < rows.size(); i++) {

            Map<String, String> row = rows.get(i);
            Transaction transaction = returnedTransactions.get(i);

            assertThat(transaction.getDate())
                    .isEqualTo(TestContext.time(row.get("Date")));

            String type = transaction.isTopUp()
                    ? "Top-up" : "Charging Session";

            assertThat(type).isEqualTo(row.get("Type"));

            assertThat(transaction.getAmount())
                    .isEqualTo(Double.parseDouble(row.get("Amount")));
        }
    }
}
