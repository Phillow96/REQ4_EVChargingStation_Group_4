@EP-3 @Customer
Feature: EP-3 Charging Session

  As a Customer
  I want to start and stop a Charging Session at a Charging Point
  so that I can charge my electric vehicle at the Starting Rates.

  # @wip = not implemented yet, excluded in RunCucumberTest. Remove the tag when you add the steps.

  Background:
    Given the EV Charging Network "Vienna EV Power" is in operation

  # US-3.1 - Start a Charging Session

  @US-3.1 @MVP2 @wip
  Scenario: Customer starts a Charging Session at an available Charging Point

  @US-3.1 @MVP2 @error @wip
  Scenario: Start without a positive Account Balance is refused

  @US-3.1 @MVP2 @error @wip
  Scenario: Start at an occupied Charging Point is refused

  @US-3.1 @MVP2 @error @wip
  Scenario: Start at an out of order Charging Point is refused

  # US-3.3 - Stop an active Charging Session

  @US-3.3 @MVP2 @wip
  Scenario: Customer stops an active Charging Session

  @US-3.3 @MVP2 @error @wip
  Scenario: Stop without an active Charging Session is refused

  # US-3.2 - Starting Rates apply for the whole Charging Session

  @US-3.2 @MVP2 @wip
  Scenario: A change of the Pricing Rates does not affect a running Charging Session
