package org.example;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Steps of ep1_registration_and_prepaid_account.feature. */
public class Ep1RegistrationSteps {

    private final TestContext context;
    private double returnedBalance;

    public Ep1RegistrationSteps(TestContext context) {
        this.context = context;
    }

    private CustomerManager customers() {
        return context.getNetwork().getCustomerManager();
    }

    @Then("the EV Charging Network holds the Customer {string}")
    public void theNetworkHoldsTheCustomer(String name) {
        assertThat(customers().holdsCustomer(name)).isTrue();
    }

    @Then("the Account Balance of the Customer {string} is {double} EUR")
    public void theAccountBalanceOfTheCustomerIs(String name, Double expected) {
        assertThat(customers().readCustomer(name).getPrepaidAccount().getBalance()).isEqualTo(expected);

    }

    @Given("the Customer {string} is registered in the EV Charging Network")
    public void theCustomerIsRegisteredInTheNetwork(String name) {
        context.capture(() -> customers().registerCustomer(name));
    }

    // ===================== WHEN =====================
    @When("the Customer {string} requests the Account Balance")
    public void theCustomerRequestsTheAccountBalance(String name) {
        context.capture(() -> returnedBalance =
                customers().readCustomer(name).getPrepaidAccount().getBalance());
    }

    @When("the Customer {string} completes the Registration")
    public void theCustomerCompletesTheRegistration(String name) {
        context.capture(() -> { customers().registerCustomer(name);
        });
    }

    @When("the Customer {string} tops up {double} EUR")
    public void theCustomerTopsUp(String name, Double amount) {

        context.capture(() ->
                context.getNetwork().getTransactionManager()
                        .topUp(name, amount,
                                TestContext.time("2027-01-02 09:00")));

        returnedBalance = customers().readCustomer(name)
                .getPrepaidAccount().getBalance();
    }

    @When("the following Customers complete the Registration:")
    public void theFollowingCustomersCompleteTheRegistration(DataTable table) {
        context.capture(() -> {
            for (Map<String, String> row : table.asMaps()) {
                customers().registerCustomer(row.get("Customer"));
            }
        });
    }

    @Then("the number of registered Customers is {int}")
    public void theNumberOfRegisteredCustomersIs(int expected) {
        assertThat(customers().getRegisteredCustomers())
                .isEqualTo(expected);
    }


    @Then("an Account Balance of {double} EUR is returned")
    public void anAccountBalanceOfEURIsReturned(double expected) {
        assertEquals(expected, returnedBalance, 0.001);
    }
}
