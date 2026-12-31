
@EP-8 @Owner
Feature: EP-8 Owner Customer Account Management

  As the Owner of the EV Charging Network
  I want to access registered Prepaid Accounts and view their balances
  so that I can monitor customer accounts and their available prepaid funds.

  # User Stories:
  # US-8.1 Access registered Prepaid Accounts
  # US-8.2 See each customer's current Account Balance
  # CRUD operation: READ

  Background:
    Given the EV Charging Network "Vienna EV Power" is in operation

  # ============== US-8.1 READ ==============

  @US-8.1 @read
  Scenario: Owner accesses registered Prepaid Accounts
    Given the following Customers complete the Registration:
      | Customer     |
      | Anna Berger  |
      | Ada Lovelace |
      | Max Muster   |
      | Tim Messer   |
      | Eva Weiss    |
    When the Owner requests all registered Prepaid Accounts
    Then the Owner receives 5 Prepaid Accounts
    And the Owner can access the Prepaid Account of "Anna Berger"
    And the Owner can access the Prepaid Account of "Eva Weiss"

  # ============== US-8.2 READ ==============

  @US-8.2 @read
  Scenario: Owner views a Customer's current Account Balance
    Given the Customer "Anna Berger" is registered in the EV Charging Network
    And the Customer "Anna Berger" tops up 50.00 EUR
    When the Owner requests the Account Balance of "Anna Berger"
    Then the Owner receives an Account Balance of 50.00 EUR

  @US-8.2 @read
  Scenario: Owner sees an updated Account Balance
    Given the Customer "Ada Lovelace" is registered in the EV Charging Network
    And the Customer "Ada Lovelace" tops up 25.00 EUR
    And the Customer "Ada Lovelace" tops up 17.00 EUR
    When the Owner requests the Account Balance of "Ada Lovelace"
    Then the Owner receives an Account Balance of 42.00 EUR

  # ============== US-8.3 READ ==============

# ============== US-8.3 READ ==============

  @US-8.3 @MVP2 @read @wip
  Scenario: Owner views the Transaction History of a Customer sorted by date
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
    When the Owner requests the Transaction History of "Anna Berger"
    Then the Owner receives the following Transactions:
      | Date             | Type             | Amount |
      | 2027-01-02 09:00 | Top-up           | 20.00  |
      | 2027-01-02 10:00 | Charging Session | -6.90  |

  @US-8.3 @MVP2 @read
  Scenario: Owner views only the Transactions of the selected Customer
    Given the Customer "Anna Berger" is registered in the EV Charging Network
    And the Customer "Ada Lovelace" is registered in the EV Charging Network
    And the Customer "Anna Berger" tops up 10.00 EUR on "2027-01-02 11:00"
    And the Customer "Anna Berger" tops up 20.00 EUR on "2027-01-02 09:00"
    And the Customer "Ada Lovelace" tops up 50.00 EUR on "2027-01-02 10:00"
    When the Owner requests the Transaction History of "Anna Berger"
    Then the Owner receives the following Transactions:
      | Date             | Type   | Amount |
      | 2027-01-02 09:00 | Top-up | 20.00  |
      | 2027-01-02 11:00 | Top-up | 10.00  |

  # ============== US-8.4 READ ==============

# ============== US-8.4 READ ==============

  @US-8.4 @MVP2 @read @wip
  Scenario: Owner inspects the details of a single Charging Session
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
    When the Owner requests Transaction 2 of "Anna Berger"
    Then the following Charging Session details are returned:
      | Charging Location | Vienna Central |
      | Charging Point    | CP-01          |
      | Charging Mode     | AC             |
      | Charging Duration | 30             |
      | Charged Energy    | 12.0           |
      | Charging Costs    | 6.90           |
