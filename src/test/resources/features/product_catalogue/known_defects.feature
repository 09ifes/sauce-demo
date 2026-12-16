@REQ-002 @catalogue
Feature: Product catalogue known defects
  These scenarios assert the correct behaviour and fail until the defects are fixed.
  They are excluded from the regression run. See docs/KNOWN_DEFECTS.md.

  Background:
    Given I am logged in

  @EH-003 @error-handling @known-defect @DEF-001
  Scenario: EH-003 A product that does not exist cannot be purchased
    When I request product details with the query "?id=999"
    Then I should see the details for "ITEM NOT FOUND"
    And I should not be able to add the product to the cart
