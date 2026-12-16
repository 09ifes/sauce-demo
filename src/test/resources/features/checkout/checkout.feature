@REQ-004 @checkout
Feature: Checkout
  As a customer
  I want a validated and accurate checkout
  So that I can complete my purchase at the correct price

  Background:
    Given I am logged in

  @CUJ-004 @core-user-journey @smoke
  Scenario: CUJ-004 A user cancels, edits and completes a multi-product checkout
    When I add these products, checking the badge after each:
      | Sauce Labs Backpack               |
      | Sauce Labs Bike Light             |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |
    And I open the cart
    And I click Checkout
    Then I should be on the checkout information page
    When I cancel at customer information
    Then I should be on the cart page
    And the cart should contain exactly:
      | Sauce Labs Backpack               |
      | Sauce Labs Bike Light             |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |
    When I click Checkout
    And I submit valid customer information
    Then the overview should list exactly:
      | Sauce Labs Backpack               |
      | Sauce Labs Bike Light             |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |
    And the payment information should be "SauceCard #31337"
    And the shipping information should be "Free Pony Express Delivery!"
    And the item total should be "$63.96", tax "$5.12" and total "$69.08"
    When I cancel at the order overview
    Then I should be on the products page
    And the cart badge should show 4
    When I remove "Sauce Labs Backpack" on the products page
    And I have reached the order overview
    Then the overview should list exactly:
      | Sauce Labs Bike Light             |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |
    And the item total should be "$33.97", tax "$2.72" and total "$36.69"
    When I finish the order
    Then I should be on the order confirmation page

  # The order of addition in the full cart matters: some orders trigger DEF-007, which BRV-009 covers.
  @BRV-004 @business-rule
  Scenario: BRV-004 Totals include 8% tax for each product and for a full cart
    Then each product bought on its own should have these totals:
      | product                           | item total | tax   | total  |
      | Sauce Labs Backpack               | $29.99     | $2.40 | $32.39 |
      | Sauce Labs Bike Light             | $9.99      | $0.80 | $10.79 |
      | Sauce Labs Bolt T-Shirt           | $15.99     | $1.28 | $17.27 |
      | Sauce Labs Fleece Jacket          | $49.99     | $4.00 | $53.99 |
      | Sauce Labs Onesie                 | $7.99      | $0.64 | $8.63  |
      | Test.allTheThings() T-Shirt (Red) | $15.99     | $1.28 | $17.27 |
    When I add these products, checking the badge after each:
      | Sauce Labs Bike Light             |
      | Sauce Labs Bolt T-Shirt           |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |
      | Sauce Labs Backpack               |
      | Sauce Labs Fleece Jacket          |
    And I have reached the order overview
    Then the totals should equal the line prices plus 8% tax

  @IDV-003 @input-data-validation
  Scenario: IDV-003 Customer details are validated
    When I add "Sauce Labs Backpack" to the cart
    And I have started checkout
    Then each of these customer details should be rejected:
      | case                         | first | last   | postcode | error                          |
      | every field is empty         |       |        |          | Error: First Name is required  |
      | first name is empty          |       | Tester | 12345    | Error: First Name is required  |
      | last name is empty           | Alex  |        | 12345    | Error: Last Name is required   |
      | postal code is empty         | Alex  | Tester |          | Error: Postal Code is required |
      | only first name is completed | Alex  |        |          | Error: Last Name is required   |
    And each of these customer details should be accepted:
      | case                   | first                                              | last        | postcode   |
      | single characters      | A                                                  | B           | 1          |
      | an apostrophe          | Sinead                                             | O'Brien     | D02 X285   |
      | a hyphen               | Mary-Jane                                          | Smith-Jones | 90210-1234 |
      | accented characters    | Zoë                                                | Muñoz       | 28013      |
      | a non-Latin script     | 太郎                                               | 山田        | 100-0001   |
      | a fifty character name | Abcdefghijklmnopqrstuvwxyzabcdefghijklmnopqrstuvwx | Tester      | SW1A 1AA   |

  @EH-002 @error-handling
  Scenario: EH-002 A user dismisses and corrects checkout errors
    When I add "Sauce Labs Backpack" to the cart
    And I have started checkout
    And I submit first name "", last name "" and postal code ""
    Then I should see the error "Error: First Name is required"
    When I dismiss the error
    Then no error should be displayed
    When I submit first name "Alex", last name "Tester" and postal code ""
    Then I should see the error "Error: Postal Code is required"
    When I submit first name "Alexandra", last name "Tester" and postal code "12345"
    Then I should be on the checkout overview page
