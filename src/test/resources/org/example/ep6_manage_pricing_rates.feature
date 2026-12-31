@EP-6 @CPO
Feature: EP-6 Manage Pricing Rates

  As a CPO
  I want to define and update the Pricing Rates of each Charging Location
  so that I charge correct prices and can react to changing energy costs.

  # @wip = not implemented yet, excluded in RunCucumberTest. Remove the tag when you add the steps.

  Background:
    Given the EV Charging Network "Vienna EV Power" is in operation

  # US-6.1 - Set the Energy Rate per kWh

  @US-6.1 @MVP2 @wip
  Scenario: CPO sets the Energy Rates for AC and DC at a Charging Location

  @US-6.1 @MVP2 @error @wip
  Scenario: A negative Energy Rate is refused

  # US-6.2 - Set the Parking Rate per minute

  @US-6.2 @MVP2 @wip
  Scenario: CPO sets the Parking Rates for AC and DC at a Charging Location

  @US-6.2 @MVP2 @error @wip
  Scenario: A negative Parking Rate is refused

  # US-6.3 - Change the Pricing Rates at any time

  @US-6.3 @MVP2 @wip
  Scenario: CPO changes the Pricing Rates of one Charging Location

  @US-6.3 @MVP2 @wip
  Scenario: A change does not affect other Charging Locations

  # US-6.4 - A running Charging Session keeps its Starting Rates (logic: US-3.2)

  @US-6.4 @MVP2 @wip
  Scenario: A running Charging Session keeps its Starting Rates while a new one uses the new Pricing Rates
