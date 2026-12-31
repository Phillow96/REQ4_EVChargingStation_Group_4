package org.example;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.datatable.DataTable;

import java.util.Map;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Steps of ep8_owner_customer_accounts.feature. */
public class Ep8OwnerAccountSteps {

    private final TestContext context;
    private List<Customer> returnedAccounts;
    private double returnedBalance;
    private List<Transaction> returnedTransactions;

    public Ep8OwnerAccountSteps(TestContext context) {
        this.context = context;
    }

    private CustomerManager customers() {
        return context.getNetwork().getCustomerManager();
    }

    // US-8.1: Access registered prepaid accounts

    @When("the Owner requests all registered Prepaid Accounts")
    public void ownerRequestsAllRegisteredPrepaidAccounts() {
        returnedAccounts = customers().getAllCustomers();
    }

    @Then("the Owner receives {int} Prepaid Accounts")
    public void ownerReceivesPrepaidAccounts(int expected) {
        assertThat(returnedAccounts).hasSize(expected);
    }

    @Then("the Owner can access the Prepaid Account of {string}")
    public void ownerCanAccessPrepaidAccount(String name) {
        assertThat(returnedAccounts)
                .anyMatch(customer ->
                        customer.getName().equals(name)
                                && customer.getPrepaidAccount() != null);
    }

    // US-8.2: See each customer's current account balance

    @When("the Owner requests the Account Balance of {string}")
    public void ownerRequestsAccountBalance(String name) {
        returnedBalance = customers().readCustomer(name).getPrepaidAccount().getBalance();
    }

    @Then("the Owner receives an Account Balance of {double} EUR")
    public void ownerReceivesAccountBalance(double expected) {
        assertEquals(expected, returnedBalance, 0.001);
    }

    // US-8.3: View the Transaction History of a Customer

    @When("the Owner requests the Transaction History of {string}")
    public void ownerRequestsTransactionHistory(String customerName) {

        returnedTransactions = context.getNetwork()
                .getTransactionManager()
                .readTransactionHistory(customerName);
    }

    @Then("the Owner receives the following Transactions:")
    public void ownerReceivesTransactions(DataTable table) {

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
