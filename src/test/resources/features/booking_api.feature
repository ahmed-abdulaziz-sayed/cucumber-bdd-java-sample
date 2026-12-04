@api
Feature: Booking API
  As a QA engineer verifying the booking service
  I want the CRUD endpoints to behave as documented
  So that clients can rely on them

  Background:
    Given I am authenticated against the booking service

  @smoke
  Scenario: Create a booking and read it back
    When I create a booking for "Sample" "Tester" with a total price of 150
    Then the response status is 200
    And I can fetch the booking and its first name is "Sample"

  Scenario Outline: Bookings are created from different data
    When I create a booking for "<first>" "<last>" with a total price of <price>
    Then the response status is 200
    And I can fetch the booking and its first name is "<first>"
    And the booking's total price is <price>

    Examples:
      | first   | last     | price |
      | Sample  | Minimum  | 0     |
      | Sample  | Premium  | 999   |
      | Chloé   | Núñez    | 99    |

  Scenario: Update the last name of an existing booking
    Given a booking exists for "Sample" "Tester" with a total price of 99
    When I change its last name to "Patched"
    Then the response status is 200
    And I can fetch the booking and its last name is "Patched"

  Scenario: A full update replaces the booking
    Given a booking exists for "Sample" "Tester" with a total price of 99
    When I replace the booking with "Replaced" "Guest" at a total price of 250
    Then the response status is 200
    And I can fetch the booking and its first name is "Replaced"

  Scenario: A deleted booking is no longer found
    Given a booking exists for "Temp" "Record" with a total price of 1
    When I delete the booking
    Then the response status is 201
    And fetching the booking returns status 404

  Scenario: Deleting without a token is refused
    Given a booking exists for "Sample" "Tester" with a total price of 10
    When I try to delete the booking without a token
    Then the response status is 403
    And fetching the booking returns status 200

  Scenario: An unknown booking is not found
    When I request booking 99999999
    Then the response status is 404
