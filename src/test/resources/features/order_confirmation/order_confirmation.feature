@REQ-005 @confirmation
Feature: Order confirmation
  As a customer
  I want confirmation that my order succeeded
  So that I know it will be delivered

  @CUJ-005 @core-user-journey @smoke
  Scenario: CUJ-005 A user buys end to end, receives confirmation and orders again
    Given I am logged in
    When I add "Sauce Labs Backpack" to the cart
    And I open the cart
    And I click Checkout
    And I submit first name "A", last name "B" and postal code "1"
    Then the overview should list exactly:
      | Sauce Labs Backpack |
    When I cancel at the order overview
    Then I should be on the products page
    And no order confirmation should be displayed
    And the cart badge should show 1
    When I have started checkout
    And I submit first name "A", last name "B" and postal code "1"
    And I finish the order
    Then I should be on the order confirmation page
    And the page title should be "Checkout: Complete!"
    And the order confirmation heading should be "Thank you for your order!"
    And the order confirmation message should be "Your order has been dispatched, and will arrive just as fast as the pony can get there!"
    And the cart badge should be empty
    When I generate the PDF receipt
    Then a valid PDF receipt should be produced
    When I refresh the page
    Then the order confirmation heading should be "Thank you for your order!"
    When I open the cart
    Then the cart should have no items
    When I continue shopping
    And I add "Sauce Labs Onesie" to the cart
    And I have started checkout
    And I submit first name "Zoë", last name "O'Brien" and postal code "SW1A 1AA"
    And I finish the order
    Then the order confirmation heading should be "Thank you for your order!"
    And the cart badge should be empty
    When I choose Back Home
    Then I should be on the products page
    And every product should offer "Add to cart"

  # Scenarios tagged @known-defect fail until the defect is fixed. See docs/KNOWN_DEFECTS.md.
  @BRV-010 @business-rule @known-defect @DEF-008
  Scenario: BRV-010 A confirmation is not shown when no order was placed
    Given I am logged in
    When I go directly to the order confirmation page
    Then no order confirmation should be displayed
