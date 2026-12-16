@REQ-004 @checkout
Feature: Checkout known defects
  These scenarios assert the correct behaviour and fail until the defects are fixed.
  They are excluded from the regression run. See docs/KNOWN_DEFECTS.md.

  Background:
    Given I am logged in

  @BRV-007 @business-rule @known-defect @DEF-004
  Scenario: BRV-007 Checkout cannot start with an empty cart
    When I open the cart
    Then the cart should have no items
    When I click Checkout
    Then I should remain on the cart page

  @BRV-008 @business-rule @known-defect @DEF-005
  Scenario: BRV-008 The overview cannot be reached without customer information
    When I add "Sauce Labs Backpack" to the cart
    And I go directly to the checkout overview page
    Then I should be on the checkout information page

  @BRV-009 @business-rule @known-defect @DEF-007
  Scenario: BRV-009 The item total is displayed to two decimal places
    Given I have added these products to the cart:
      | Sauce Labs Bike Light    |
      | Sauce Labs Fleece Jacket |
    And I have reached the order overview
    Then the item total should display exactly "$59.98"

  # [space] in an example stands for a space, because Gherkin trims table cells.
  @IDV-004 @input-data-validation @known-defect @DEF-006
  Scenario Outline: IDV-004 A <field> made only of spaces is rejected
    Given I have added these products to the cart:
      | Sauce Labs Backpack |
    And I have started checkout
    When I submit first name "<first>", last name "<last>" and postal code "<postcode>"
    Then I should remain on the checkout information page

    Examples:
      | field       | first   | last    | postcode |
      | first name  | [space] | Tester  | 12345    |
      | last name   | Alex    | [space] | 12345    |
      | postal code | Alex    | Tester  | [space]  |
