@REQ-001 @authentication
Feature: Authentication and access control
  As the store owner
  I want only authenticated users to reach the store
  So that customer sessions and protected pages are safe

  @CUJ-001 @core-user-journey @smoke
  Scenario: CUJ-001 A user logs in, keeps the session, logs out and logs back in
    Given I am on the login page
    Then the password field should mask its value
    When I log in as "standard_user" with the valid password
    Then I should be on the products page
    And the page title should be "Products"
    When I refresh the page
    Then I should be on the products page
    And the page title should be "Products"
    When I log out
    Then I should be on the login page
    And I should not see any protected content
    When I press the browser Back button
    Then I should not see any protected content
    And I should see the error "Epic sadface: You can only access '/inventory.html' when you are logged in."
    When I go directly to the cart page
    Then I should not see any protected content
    When I log back in
    Then I should be on the products page

  @BRV-001 @business-rule
  Scenario: BRV-001 Protected pages are only open to active accounts
    Given I am not logged in
    Then each of these pages should be blocked:
      | page                 | path                            |
      | products             | /inventory.html                 |
      | product details      | /inventory-item.html            |
      | cart                 | /cart.html                      |
      | checkout information | /checkout-step-one.html         |
      | checkout overview    | /checkout-step-two.html         |
      | order confirmation   | /checkout-complete.html         |
      | lazy load catalogue  | /dynamic-catalog-lazy-load.html |
      | spinner catalogue    | /dynamic-catalog-spinner.html   |
      | slider catalogue     | /dynamic-catalog-slider.html    |
    And each of these accounts should be able to log in and out:
      | standard_user |
      | problem_user  |
      | error_user    |
      | visual_user   |

  # [space] stands for a space, because Gherkin trims table cells.
  @IDV-001 @input-data-validation
  Scenario: IDV-001 Login rejects missing and invalid credentials
    Given I am on the login page
    Then each of these login attempts should be rejected:
      | case                  | username             | password            | error                                                                     |
      | both are empty        |                      |                     | Epic sadface: Username is required                                        |
      | username is empty     |                      | secret_sauce        | Epic sadface: Username is required                                        |
      | password is empty     | standard_user        |                     | Epic sadface: Password is required                                        |
      | an unknown username   | unknown_user         | secret_sauce        | Epic sadface: Username and password do not match any user in this service |
      | a wrong password      | standard_user        | wrong_password      | Epic sadface: Username and password do not match any user in this service |
      | a wrong-case username | STANDARD_USER        | secret_sauce        | Epic sadface: Username and password do not match any user in this service |
      | a wrong-case password | standard_user        | SECRET_SAUCE        | Epic sadface: Username and password do not match any user in this service |
      | a padded username     | [space]standard_user | secret_sauce        | Epic sadface: Username and password do not match any user in this service |
      | a padded password     | standard_user        | secret_sauce[space] | Epic sadface: Username and password do not match any user in this service |

  @EH-001 @error-handling
  Scenario: EH-001 A user recovers from lockout, bad credentials, expiry and a slow response
    Given I am on the login page
    When I log in as "locked_out_user" with the valid password
    Then I should see the error "Epic sadface: Sorry, this user has been locked out."
    And I should remain on the login page
    When I dismiss the error
    Then no error should be displayed
    When I go directly to the products page
    Then I should not see any protected content
    When I log in with username "standard_user" and password "wrong_password"
    Then I should see the error "Epic sadface: Username and password do not match any user in this service"
    When I log in as "standard_user" with the valid password
    Then I should be on the products page
    When my session has expired
    And I open the cart
    Then I should not see any protected content
    And I should see the error "Epic sadface: You can only access '/cart.html' when you are logged in."
    When I log in as "performance_glitch_user" with the valid password
    Then the page title should be "Products"
    And 6 products should be listed
