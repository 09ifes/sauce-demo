@REQ-005 @confirmation
Feature: Order confirmation known defects
  These scenarios assert the correct behaviour and fail until the defects are fixed.
  They are excluded from the regression run. See docs/KNOWN_DEFECTS.md.

  Background:
    Given I am logged in

  @BRV-010 @business-rule @known-defect @DEF-008
  Scenario: BRV-010 A confirmation is not shown when no order was placed
    When I go directly to the order confirmation page
    Then no order confirmation should be displayed
