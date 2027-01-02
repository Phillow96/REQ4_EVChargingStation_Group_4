@EP-6 @CPO
Feature: EP-6 Manage Pricing Rates

  As a CPO
  I want to define and update the Pricing Rates of each Charging Location
  so that I charge correct prices and can react to changing energy costs.

  # @wip - not implemented yet, excluded in RunCucumberTest. Remove the tag when you add the steps.

  Background:
    Given the EV Charging Network "Vienna EV Power" is in operation

  # US-6.1 - Set the Energy Rate per kWh

  @US-6.1 @MVP2
  Scenario: CPO sets the Energy Rates for AC and DC at a Charging Location
    Given the Charging Location "Vienna Central" exists
    When the operator sets the following Pricing Rates for "Vienna Central" valid from "2026-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.35        | 0.05         |
      | DC            | 0.55        | 0.10         |
    And the Customer requests the Pricing Rates of "Vienna Central"
    Then the following Pricing Rates are returned:
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.35        | 0.05         |
      | DC            | 0.55        | 0.10         |

  @US-6.1 @MVP2 @error
  Scenario: A negative Energy Rate is refused
    Given the Charging Location "Vienna Central" exists
    When the operator sets the following Pricing Rates for "Vienna Central" valid from "2026-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | -0.35       | 0.05         |
      | DC            | 0.55        | 0.10         |
    Then an error message "Negative rate is not allowed" is returned

  # US-6.2 - Set the Parking Rate per minute

  @US-6.2 @MVP2
  Scenario: CPO sets the Parking Rates for AC and DC at a Charging Location
    Given the Charging Location "Vienna Central" exists
    When the operator sets the following Pricing Rates for "Vienna Central" valid from "2026-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.35        | 0.08         |
      | DC            | 0.55        | 0.12         |
    And the Customer requests the Pricing Rates of "Vienna Central"
    Then the following Pricing Rates are returned:
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.35        | 0.08         |
      | DC            | 0.55        | 0.12         |

  @US-6.2 @MVP2 @error
  Scenario: A negative Parking Rate is refused
    Given the Charging Location "Vienna Central" exists
    When the operator sets the following Pricing Rates for "Vienna Central" valid from "2026-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.35        | -0.05        |
      | DC            | 0.55        | 0.10         |
    Then an error message "Negative rate is not allowed" is returned

  # US-6.3 - Change the Pricing Rates at any time

  @US-6.3 @MVP2
  Scenario: CPO changes the Pricing Rates of one Charging Location
    Given the Charging Location "Vienna Central" exists
    And "Vienna Central" has the following Pricing Rates valid from "2026-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.35        | 0.05         |
      | DC            | 0.55        | 0.10         |
    When the operator updates Pricing Rates for "Vienna Central" valid from "2026-01-02 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.40        | 0.06         |
      | DC            | 0.60        | 0.12         |
    And the Customer requests the Pricing Rates of "Vienna Central"
    Then the following Pricing Rates are returned:
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.40        | 0.06         |
      | DC            | 0.60        | 0.12         |

  @US-6.3 @MVP2
  Scenario: A change does not affect other Charging Locations
    Given the Charging Location "Vienna Central" exists
    And the Charging Location "Vienna West" exists
    And "Vienna Central" has the following Pricing Rates valid from "2026-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.35        | 0.05         |
      | DC            | 0.55        | 0.10         |
    And "Vienna West" has the following Pricing Rates valid from "2026-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.30        | 0.04         |
      | DC            | 0.50        | 0.09         |
    When the operator updates Pricing Rates for "Vienna Central" valid from "2026-01-02 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.40        | 0.06         |
      | DC            | 0.60        | 0.12         |
    And the Customer requests the Pricing Rates of "Vienna West"
    Then the following Pricing Rates are returned:
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.30        | 0.04         |
      | DC            | 0.50        | 0.09         |

  # US-6.4 - A running Charging Session keeps its Starting Rates (logic: US-3.2)

  @US-6.4 @MVP2 @wip
  Scenario: A running Charging Session keeps its Starting Rates while a new one uses the new Pricing Rates