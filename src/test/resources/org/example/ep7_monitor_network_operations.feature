@EP-7 @CPO
Feature: EP-7 Monitor Network Operations

  As a CPO
  I want to monitor the Charging Locations and Charging Points of my EV Charging Network
  so that I can react when a Charging Point cannot be used.

  # @wip = not implemented yet, excluded in RunCucumberTest. Remove the tag when you add the steps.

  Background:
    Given the EV Charging Network "Vienna EV Power" is in operation

  # US-7.1 - View the Charging Location Overview

  @US-7.1 @MVP2 @wip
  Scenario: CPO views all Charging Locations with current Pricing Rates and Charging States

  # US-7.2 - See the operating status of a Charging Location

  @US-7.2 @MVP2 @wip
  Scenario: CPO sees the operating status of a Charging Location

  # US-7.3 - Inspect individual Charging Points

  @US-7.3 @MVP2 @wip
  Scenario: CPO inspects the Charging Mode and Charging State of a Charging Point

  # US-7.4 - Identify occupied and out of order Charging Points

  @US-7.4 @MVP2 @wip
  Scenario: CPO identifies all occupied Charging Points

  @US-7.4 @MVP2 @wip
  Scenario: CPO identifies all out of order Charging Points
