@ui
Feature: Shop login
  Browser checks against a public demo shop

  @smoke
  Scenario: A valid user sees the product list
    Given I open the shop login page
    When I log in as "standard_user" with password "secret_sauce"
    Then I see the "Products" page

  Scenario: A valid user can log out
    Given I open the shop login page
    When I log in as "standard_user" with password "secret_sauce"
    Then I see the "Products" page
    When I log out
    Then I see the login page

  Scenario: A locked out user sees an error
    Given I open the shop login page
    When I log in as "locked_out_user" with password "secret_sauce"
    Then I see an error containing "locked out"

  Scenario Outline: Invalid credentials are rejected
    Given I open the shop login page
    When I log in as "<user>" with password "<password>"
    Then I see an error containing "<message>"

    Examples:
      | user          | password     | message               |
      | standard_user | wrong_pass   | do not match          |
      | not_a_user    | secret_sauce | do not match          |
      | standard_user |              | Password is required  |
      |               | secret_sauce | Username is required  |

  Scenario: The product list cannot be opened without logging in
    Given I open the shop login page
    When I open the product list directly
    Then I see an error containing "when you are logged in"

  Scenario: Adding a product updates the cart badge
    Given I open the shop login page
    When I log in as "standard_user" with password "secret_sauce"
    Then I see the "Products" page
    When I add "Sauce Labs Backpack" to the cart
    Then the cart badge shows 1
