@EP-4 @Customer
Feature: EP-4 Transaction History

  As a Customer
  I want to see all Top-ups and Charging Sessions of my Prepaid Account
  so that I can understand how my Account Balance was spent.

  # @wip = not implemented yet, excluded in RunCucumberTest. Remove the tag when you add the steps.

  Background:
    Given the EV Charging Network "Vienna EV Power" is in operation

  # US-4.1 - Deduct the Charging Costs

  @US-4.1 @MVP2 @wip
  Scenario: Charging Costs of an AC Charging Session are deducted from the Account Balance
    Given the Customer "Anna Berger" is registered in the EV Charging Network
    And the Customer "Anna Berger" tops up 20.00 EUR
    And the Charging Location "Vienna Central" at "Test Street 1" exists in the EV Charging Network
    And the CPO adds the Charging Point "CP-01" with Mode "AC" to Charging Location "Vienna Central"
    And "Vienna Central" has the following Pricing Rates valid from "2027-01-02 09:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.45        | 0.05         |
      | DC            | 0.65        | 0.10         |
    When the Customer "Anna Berger" starts a Charging Session at "CP-01" on "2027-01-02 10:00"
    And the Charging Session at "CP-01" is stopped on "2027-01-02 10:30" with 12.0 kWh
    Then the Account Balance of the Customer "Anna Berger" is 13.10 EUR

  @US-4.1 @MVP2 @wip
  Scenario: Charging Costs of a DC Charging Session are deducted from the Account Balance
    Given the Customer "Anna Berger" is registered in the EV Charging Network
    And the Customer "Anna Berger" tops up 20.00 EUR
    And the Charging Location "Vienna Central" at "Test Street 1" exists in the EV Charging Network
    And the CPO adds the Charging Point "CP-01" with Mode "DC" to Charging Location "Vienna Central"
    And "Vienna Central" has the following Pricing Rates valid from "2027-01-02 09:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.45        | 0.05         |
      | DC            | 0.65        | 0.10         |
    When the Customer "Anna Berger" starts a Charging Session at "CP-01" on "2027-01-02 10:00"
    And the Charging Session at "CP-01" is stopped on "2027-01-02 10:20" with 20.0 kWh
    Then the Account Balance of the Customer "Anna Berger" is 5.00 EUR

  # US-4.2 - View the Transaction History

  @US-4.2 @MVP2 @wip
  Scenario: Customer views Top-ups and Charging Sessions sorted by date with the Account Balance
    Given the Customer "Anna Berger" is registered in the EV Charging Network
    And the Customer "Anna Berger" tops up 20.00 EUR on "2027-01-02 09:00"
    And the Charging Location "Vienna Central" at "Test Street 1" exists in the EV Charging Network
    And the CPO adds the Charging Point "CP-01" with Mode "AC" to Charging Location "Vienna Central"
    And "Vienna Central" has the following Pricing Rates valid from "2027-01-02 08:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.45        | 0.05         |
      | DC            | 0.65        | 0.10         |
    And the Customer "Anna Berger" starts a Charging Session at "CP-01" on "2027-01-02 10:00"
    And the Charging Session at "CP-01" is stopped on "2027-01-02 10:30" with 12.0 kWh
    And the Customer "Anna Berger" tops up 10.00 EUR on "2027-01-02 11:00"
    When the Customer "Anna Berger" requests the Transaction History
    Then the following Transactions are returned:
      | Date             | Type             | Amount |
      | 2027-01-02 09:00 | Top-up           | 20.00  |
      | 2027-01-02 10:00 | Charging Session | -6.90  |
      | 2027-01-02 11:00 | Top-up           | 10.00  |
    And the Account Balance of the Customer "Anna Berger" is 23.10 EUR

  @US-4.2 @MVP2
  Scenario: Customer views multiple Top-ups sorted by date
    Given the Customer "Anna Berger" is registered in the EV Charging Network
    And the Customer "Anna Berger" tops up 10.00 EUR on "2027-01-02 11:00"
    And the Customer "Anna Berger" tops up 20.00 EUR on "2027-01-02 09:00"
    When the Customer "Anna Berger" requests the Transaction History
    Then the following Transactions are returned:
      | Date             | Type   | Amount |
      | 2027-01-02 09:00 | Top-up | 20.00  |
      | 2027-01-02 11:00 | Top-up | 10.00  |
    And the Account Balance of the Customer "Anna Berger" is 30.00 EUR

  @US-4.2 @MVP2 @wip
  Scenario: Transaction History of a new Customer is empty

  @US-4.2 @MVP2 @error @wip
  Scenario: Transaction History of an unknown Customer is refused
