@REQ-002 @catalogue
Feature: Product catalogue
  As a customer
  I want to browse, filter and view accurate product information
  So that I can decide what to buy

  Background:
    Given I am logged in

  @CUJ-002 @core-user-journey @smoke
  Scenario: CUJ-002 A user browses every catalogue view and adds the cheapest product
    Then the page title should be "Products"
    And 6 products should be listed
    When I open "Sauce Labs Backpack" by its name
    Then I should see the details for "Sauce Labs Backpack"
    When I go back to the products
    Then I should be on the products page
    And 6 products should be listed
    When I open "Sauce Labs Onesie" by its image
    Then I should see the details for "Sauce Labs Onesie"
    When I choose All Items from the menu
    Then I should be on the products page
    When I sort products by "Price (low to high)"
    Then the active sort should be "Price (low to high)"
    And the prices should be in this order:
      | $7.99  |
      | $9.99  |
      | $15.99 |
      | $15.99 |
      | $29.99 |
      | $49.99 |
    When I add "Sauce Labs Onesie" to the cart
    Then the cart badge should show 1
    When I open the "Spinner" dynamic catalogue
    Then the spinner should finish and show 6 products
    When I open the "Slider" dynamic catalogue
    And I select the "Sauce Labs Backpack" slide
    Then the "Sauce Labs Backpack" slide should be displayed
    When I open the "Lazy Load" dynamic catalogue
    And I scroll to the end of the catalogue
    Then more than 6 products should be loaded

  @BRV-002 @business-rule
  Scenario: BRV-002 Product information is accurate and sorting follows the rules
    Then each product should match on the products and details pages:
      | name                              | price  | image          | description                                                                                                                                                            |
      | Sauce Labs Backpack               | $29.99 | sauce-backpack | carry.allTheThings() with the sleek, streamlined Sly Pack that melds uncompromising style with unequaled laptop and tablet protection.                                 |
      | Sauce Labs Bike Light             | $9.99  | bike-light     | A red light isn't the desired state in testing but it sure helps when riding your bike at night. Water-resistant with 3 lighting modes, 1 AAA battery included.        |
      | Sauce Labs Bolt T-Shirt           | $15.99 | bolt-shirt     | Get your testing superhero on with the Sauce Labs bolt T-shirt. From American Apparel, 100% ringspun combed cotton, heather gray with red bolt.                        |
      | Sauce Labs Fleece Jacket          | $49.99 | sauce-pullover | It's not every day that you come across a midweight quarter-zip fleece jacket capable of handling everything from a relaxing day outdoors to a busy day at the office. |
      | Sauce Labs Onesie                 | $7.99  | red-onesie     | Rib snap infant onesie for the junior automation engineer in development. Reinforced 3-snap bottom closure, two-needle hemmed sleeved and bottom won't unravel.        |
      | Test.allTheThings() T-Shirt (Red) | $15.99 | red-tatt       | This classic Sauce Labs t-shirt is perfect to wear when cozying up to your keyboard to automate a few tests. Super-soft and comfy ringspun combed cotton.              |
    And the active sort should be "Name (A to Z)"
    And the products should be in this order:
      | Sauce Labs Backpack               |
      | Sauce Labs Bike Light             |
      | Sauce Labs Bolt T-Shirt           |
      | Sauce Labs Fleece Jacket          |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |
    When I add "Sauce Labs Backpack" to the cart
    And I sort products by "Name (Z to A)"
    Then the active sort should be "Name (Z to A)"
    And the products should be in this order:
      | Test.allTheThings() T-Shirt (Red) |
      | Sauce Labs Onesie                 |
      | Sauce Labs Fleece Jacket          |
      | Sauce Labs Bolt T-Shirt           |
      | Sauce Labs Bike Light             |
      | Sauce Labs Backpack               |
    When I sort products by "Price (high to low)"
    Then the active sort should be "Price (high to low)"
    And the prices should be in this order:
      | $49.99 |
      | $29.99 |
      | $15.99 |
      | $15.99 |
      | $9.99  |
      | $7.99  |
    And "Sauce Labs Backpack" should offer "Remove"
    And the cart badge should show 1
    When I sort products by "Name (A to Z)"
    Then the active sort should be "Name (A to Z)"
    And the products should be in this order:
      | Sauce Labs Backpack               |
      | Sauce Labs Bike Light             |
      | Sauce Labs Bolt T-Shirt           |
      | Sauce Labs Fleece Jacket          |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |

  @IDV-002 @input-data-validation
  Scenario: IDV-002 Product IDs are validated and a user can recover from an invalid one
    Then each product ID should show:
      | case          | query   | product                  |
      | just too high | ?id=6   | ITEM NOT FOUND           |
      | negative      | ?id=-1  | ITEM NOT FOUND           |
      | not numeric   | ?id=abc | ITEM NOT FOUND           |
      | empty         | ?id=    | ITEM NOT FOUND           |
      | missing       |         | ITEM NOT FOUND           |
      | lowest valid  | ?id=0   | Sauce Labs Bike Light    |
      | highest valid | ?id=5   | Sauce Labs Fleece Jacket |
    When I request product details with the query "?id=999"
    Then I should see the details for "ITEM NOT FOUND"
    When I go back to the products
    Then 6 products should be listed

  # Scenarios tagged @known-defect fail until the defect is fixed. See docs/KNOWN_DEFECTS.md.
  @EH-003 @error-handling @known-defect @DEF-001
  Scenario: EH-003 A product that does not exist cannot be added to the cart
    When I request product details with the query "?id=999"
    Then I should see the details for "ITEM NOT FOUND"
    And I should not be able to add the product to the cart
