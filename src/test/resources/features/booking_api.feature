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

  Scenario: Update the last name of an existing booking
    Given a booking exists for "Sample" "Tester" with a total price of 99
    When I change its last name to "Patched"
    Then the response status is 200
    And I can fetch the booking and its last name is "Patched"

  Scenario: A deleted booking is no longer found
    Given a booking exists for "Temp" "Record" with a total price of 1
    When I delete the booking
    Then the response status is 201
    And fetching the booking returns status 404
