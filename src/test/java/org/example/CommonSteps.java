package org.example;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps used by several feature files. */
public class CommonSteps {

    private final TestContext context;

    public CommonSteps(TestContext context) {
        this.context = context;
    }

    @Given("the EV Charging Network {string} is in operation")
    public void theEvChargingNetworkIsInOperation(String networkName) {
        context.operateNetwork(networkName);
    }

    @Then("the request is refused with the message {string}")
    public void theRequestIsRefusedWithTheMessage(String expected) {
        assertThat(context.getRefusalMessage()).isEqualTo(expected);
    }
}
