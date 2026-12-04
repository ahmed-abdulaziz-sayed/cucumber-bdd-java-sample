@api
Feature: Posts API
  Read-only checks against a public fake REST API

  @smoke
  Scenario: Fetch a single post
    When I request post 1
    Then the response status is 200
    And the post has a non-empty title

  Scenario Outline: Posts that do not exist return 404
    When I request post <id>
    Then the response status is 404

    Examples:
      | id    |
      | 0     |
      | 101   |
      | 99999 |
