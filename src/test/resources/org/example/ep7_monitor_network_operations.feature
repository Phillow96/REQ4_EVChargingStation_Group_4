@EP-7 @CPO
Feature: EP-7 Monitor Network Operations

  As a CPO
  I want to monitor the Charging Locations and Charging Points of my EV Charging Network
  so that I can react when a Charging Point cannot be used.

  # @wip = not implemented yet, excluded in RunCucumberTest. Remove the tag when you add the steps.

  Background:
    Given the EV Charging Network "Vienna EV Power" is in operation

  # US-7.1 - View the Charging Location Overview


  @US-7.1 @MVP2
  Scenario: CPO views all Charging Locations with current Pricing Rates and Charging States
    Given the following Charging Locations exist:
      | Charging Location  | Address       |
      | Vienna Central     | Test Street 1 |
      | Vienna Floridsdorf | Test Street 2 |
    And "Vienna Central" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-01          | AC            | available      |
      | CP-02          | DC            | occupied       |
    And "Vienna Floridsdorf" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-03          | AC            | out of order   |
      | CP-04          | DC            | available      |
    And "Vienna Central" has the following Pricing Rates valid from "2020-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.30        | 0.01         |
      | DC            | 0.50        | 0.02         |
    And "Vienna Central" has the following Pricing Rates valid from "2025-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.49        | 0.02         |
      | DC            | 0.69        | 0.05         |
    And "Vienna Central" has the following Pricing Rates valid from "2099-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.99        | 0.10         |
      | DC            | 1.29        | 0.15         |
    And "Vienna Floridsdorf" has the following Pricing Rates valid from "2025-01-01 00:00":
      | Charging Mode | Energy Rate | Parking Rate |
      | AC            | 0.39        | 0.01         |
      | DC            | 0.59        | 0.03         |

    When the CPO requests the Charging Location Overview
    Then the overview contains exactly the following Charging Locations:
      | Vienna Central     |
      | Vienna Floridsdorf |
    And the overview contains the following current Pricing Rates:
      | Charging Location  | AC Energy Rate | DC Energy Rate | AC Parking Rate | DC Parking Rate |
      | Vienna Central     | 0.49           | 0.69           | 0.02            | 0.05            |
      | Vienna Floridsdorf | 0.39           | 0.59           | 0.01            | 0.03            |
    And the overview contains the following Charging Points:
      | Charging Location  | Charging Point | Charging Mode | Charging State |
      | Vienna Central     | CP-01          | AC            | available      |
      | Vienna Central     | CP-02          | DC            | occupied       |
      | Vienna Floridsdorf | CP-03          | AC            | out of order   |
      | Vienna Floridsdorf | CP-04          | DC            | available      |

  @US-7.1 @MVP2 @edge
  Scenario: CPO views a Charging Location without valid Pricing Rates
    Given the Charging Location "Vienna Central" exists

    And "Vienna Central" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-01          | AC            | available      |
    When the CPO requests the Charging Location Overview
    Then the overview contains exactly the following Charging Locations:
      | Vienna Central |
    And the overview shows no valid Pricing Rates for "Vienna Central"
    And the overview contains the following Charging Points:
      | Charging Location | Charging Point | Charging Mode | Charging State |
      | Vienna Central    | CP-01          | AC            | available      |

  @US-7.1 @MVP2 @edge
  Scenario: CPO views an empty Charging Network
    When the CPO requests the Charging Location Overview
    Then the Charging Location Overview is empty

  # US-7.2 - See the operating status of a Charging Location

  @US-7.2 @MVP2
  Scenario Outline: CPO sees the operating status of a Charging Location
    Given the Charging Location "Vienna Central" exists
    And "Vienna Central" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-01          | AC            | <State1>       |
      | CP-02          | DC            | <State2>       |

    When the CPO requests the operating status of "Vienna Central"
    Then the operating status is "<Status>"

    Examples:
      | State1       | State2       | Status       |
      | available    | occupied     | available    |
      | occupied     | available    | available    |
      | available    | out of order | available    |
      | occupied     | occupied     | occupied     |
      | occupied     | out of order | occupied     |
      | out of order | out of order | out of order |

  @US-7.2 @MVP2 @edge
  Scenario: CPO inspects a Charging Location without Charging Points
    Given the Charging Location "Vienna Central" exists
    When the CPO requests the operating status of "Vienna Central"
    Then the operating status is "no charging points"

  @US-7.2 @MVP2 @error
  Scenario: CPO requests the status of an unknown Charging Location

    When the CPO requests the operating status of "Unknown Location"
    Then the request is refused with the message "Unknown Charging Location"

  # US-7.3 - Inspect individual Charging Points

  @US-7.3 @MVP2
  Scenario Outline: CPO inspects an individual Charging Point
    Given the Charging Location "Vienna Central" exists
    And "Vienna Central" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-01          | AC            | available      |
      | CP-02          | DC            | occupied       |
      | CP-03          | AC            | out of order   |

    When the CPO inspects Charging Point "<Point>"
    Then the inspected Charging Point has Mode "<Mode>" and State "<State>"

    Examples:
      | Point | Mode | State        |
      | CP-01 | AC   | available    |
      | CP-02 | DC   | occupied     |
      | CP-03 | AC   | out of order |

  @US-7.3 @MVP2 @error
  Scenario: CPO inspects an unknown Charging Point

    When the CPO inspects Charging Point "CP-99"
    Then the request is refused with the message "Unknown Charging Point"

  # US-7.4 - Identify occupied and out of order Charging Points

  @US-7.4 @MVP2
  Scenario: CPO identifies all occupied Charging Points
    Given the following Charging Locations exist:
      | Charging Location  | Address       |
      | Vienna Central     | Test Street 1 |
      | Vienna Floridsdorf | Test Street 2 |
    And "Vienna Central" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-01          | AC            | occupied       |
      | CP-02          | DC            | available      |
    And "Vienna Floridsdorf" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-03          | DC            | occupied       |
      | CP-04          | AC            | out of order   |

    When the CPO requests all Charging Points with state "occupied"
    Then the filtered Charging Points are:
      | CP-01 |
      | CP-03 |

  @US-7.4 @MVP2
  Scenario: CPO identifies all out of order Charging Points
    Given the following Charging Locations exist:
      | Charging Location  | Address       |
      | Vienna Central     | Test Street 1 |
      | Vienna Floridsdorf | Test Street 2 |
    And "Vienna Central" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-01          | AC            | out of order   |
      | CP-02          | DC            | available      |
    And "Vienna Floridsdorf" has the following Charging Points:
      | Charging Point | Charging Mode | Charging State |
      | CP-03          | DC            | out of order   |
      | CP-04          | AC            | occupied       |

    When the CPO requests all Charging Points with state "out of order"
    Then the filtered Charging Points are:
      | CP-01 |
      | CP-03 |
