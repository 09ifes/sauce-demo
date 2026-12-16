@REQ-003 @cart
Feature: Shopping cart
  As a customer
  I want to add and manage items in my cart
  So that I only buy what I need

  Background:
    Given I am logged in

  @CUJ-003 @core-user-journey @smoke
  Scenario: CUJ-003 A user builds, edits, revisits and empties a cart
    Then the cart badge should be empty
    When I add "Sauce Labs Backpack" to the cart
    Then the cart badge should show 1
    When I open the cart
    Then the cart should contain exactly:
      | Sauce Labs Backpack |
    When I continue shopping
    And I add "Sauce Labs Bike Light" to the cart
    And I open "Sauce Labs Bike Light" by its name
    Then the product details should offer Remove
    And the cart badge should show 2
    When I go back to the products
    And I open "Sauce Labs Fleece Jacket" by its name
    And I add the product from its details page
    Then the cart badge should show 3
    When I open the cart
    Then the cart should contain exactly:
      | Sauce Labs Backpack      |
      | Sauce Labs Bike Light    |
      | Sauce Labs Fleece Jacket |
    When I continue shopping
    And I remove "Sauce Labs Backpack" on the products page
    Then the cart badge should show 2
    When I add "Sauce Labs Backpack" to the cart
    And I open the cart
    Then the cart should contain exactly:
      | Sauce Labs Bike Light    |
      | Sauce Labs Fleece Jacket |
      | Sauce Labs Backpack      |
    When I open "Sauce Labs Fleece Jacket" from the cart
    And I remove the product from its details page
    And I open the cart
    Then the cart should contain exactly:
      | Sauce Labs Bike Light |
      | Sauce Labs Backpack   |
    When I refresh the page
    Then the cart should contain exactly:
      | Sauce Labs Bike Light |
      | Sauce Labs Backpack   |
    When I log out
    And I log back in
    And I open the cart
    Then the cart should contain exactly:
      | Sauce Labs Bike Light |
      | Sauce Labs Backpack   |
    When I remove "Sauce Labs Backpack" in the cart
    Then the cart should contain exactly:
      | Sauce Labs Bike Light |
    And the cart badge should show 1
    When I remove "Sauce Labs Bike Light" in the cart
    Then the cart should have no items
    And the cart badge should be empty
    When I continue shopping
    Then every product should offer "Add to cart"

  @BRV-003 @business-rule
  Scenario: BRV-003 Every product is held once with correct data until the cart is reset
    When I add these products, checking the badge after each:
      | Sauce Labs Backpack               |
      | Sauce Labs Bike Light             |
      | Sauce Labs Bolt T-Shirt           |
      | Sauce Labs Fleece Jacket          |
      | Sauce Labs Onesie                 |
      | Test.allTheThings() T-Shirt (Red) |
    Then every product should offer "Remove"
    When I open the cart
    Then each of the 6 cart lines should have quantity 1
    And the cart should show:
      | name                              | price  | description                                                                                                                                                            |
      | Sauce Labs Backpack               | $29.99 | carry.allTheThings() with the sleek, streamlined Sly Pack that melds uncompromising style with unequaled laptop and tablet protection.                                 |
      | Sauce Labs Bike Light             | $9.99  | A red light isn't the desired state in testing but it sure helps when riding your bike at night. Water-resistant with 3 lighting modes, 1 AAA battery included.        |
      | Sauce Labs Bolt T-Shirt           | $15.99 | Get your testing superhero on with the Sauce Labs bolt T-shirt. From American Apparel, 100% ringspun combed cotton, heather gray with red bolt.                        |
      | Sauce Labs Fleece Jacket          | $49.99 | It's not every day that you come across a midweight quarter-zip fleece jacket capable of handling everything from a relaxing day outdoors to a busy day at the office. |
      | Sauce Labs Onesie                 | $7.99  | Rib snap infant onesie for the junior automation engineer in development. Reinforced 3-snap bottom closure, two-needle hemmed sleeved and bottom won't unravel.        |
      | Test.allTheThings() T-Shirt (Red) | $15.99 | This classic Sauce Labs t-shirt is perfect to wear when cozying up to your keyboard to automate a few tests. Super-soft and comfy ringspun combed cotton.              |
    When I reset the app state
    Then the cart badge should be empty
    When I choose All Items from the menu
    And I open the cart
    Then the cart should have no items

  # Scenarios tagged @known-defect fail until the defect is fixed. See docs/KNOWN_DEFECTS.md.
  @BRV-005 @business-rule @known-defect @DEF-002
  Scenario: BRV-005 Reset App State also resets the product buttons
    Given I have added these products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When I reset the app state
    Then the cart badge should be empty
    And every product should offer "Add to cart"

  @BRV-006 @business-rule @known-defect @DEF-003
  Scenario: BRV-006 A cart is not visible to the next user of the browser
    Given I have added these products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    When I log out
    And I log back in as "visual_user"
    Then the cart badge should be empty
