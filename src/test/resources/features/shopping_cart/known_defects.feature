@REQ-003 @cart
Feature: Shopping cart known defects
  These scenarios assert the correct behaviour and fail until the defects are fixed.
  They are excluded from the regression run. See docs/KNOWN_DEFECTS.md.

  Background:
    Given I am logged in
    And I have added these products to the cart:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |

  @BRV-005 @business-rule @known-defect @DEF-002
  Scenario: BRV-005 Reset App State also resets the product buttons
    When I reset the app state
    Then the cart badge should be empty
    And every product should offer "Add to cart"

  @BRV-006 @business-rule @known-defect @DEF-003
  Scenario: BRV-006 A cart is not visible to the next user of the browser
    When I log out
    And I log back in as "visual_user"
    Then the cart badge should be empty
