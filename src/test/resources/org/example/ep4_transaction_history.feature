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

  @US-4.1 @MVP2 @wip
  Scenario: Charging Costs of a DC Charging Session are deducted from the Account Balance

  # US-4.2 - View the Transaction History

  @US-4.2 @MVP2 @wip
  Scenario: Customer views Top-ups and Charging Sessions sorted by date with the Account Balance

  @US-4.2 @MVP2 @wip
  Scenario: Transaction History of a new Customer is empty

  @US-4.2 @MVP2 @error @wip
  Scenario: Transaction History of an unknown Customer is refused
