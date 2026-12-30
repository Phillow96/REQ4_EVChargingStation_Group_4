package org.example;

import io.cucumber.java.en.When;

/** Steps of ep3_charging_session.feature. The two When steps are also used by EP-4, EP-6 and EP-8. */
public class Ep3ChargingSessionSteps {

    private final TestContext context;

    public Ep3ChargingSessionSteps(TestContext context) {
        this.context = context;
    }

    private ChargingSessionManager sessions() {
        return context.getNetwork().getChargingSessionManager();
    }

    @When("the Customer {string} starts a Charging Session at {string} on {string}")
    public void theCustomerStartsAChargingSession(String customer, String chargingPoint, String startedAt) {
        context.capture(() -> sessions().startChargingSession(
                customer, chargingPoint, TestContext.time(startedAt)));
    }

    @When("the Charging Session at {string} is stopped on {string} with {double} kWh")
    public void theChargingSessionIsStopped(String chargingPoint, String endedAt, double chargedEnergy) {
        context.capture(() -> sessions().stopChargingSession(
                chargingPoint, TestContext.time(endedAt), chargedEnergy));
    }
}
