@api
Feature: Posts API
  Read-only checks against a public fake REST API

  @smoke
  Scenario: Fetch a single post
    When I request post 1
    Then the response status is 200
    And the post has a non-empty title
    And the post has a non-empty body

  Scenario Outline: Posts that do not exist return 404
    When I request post <id>
    Then the response status is 404

    Examples:
      | id    |
      | 0     |
      | 101   |
      | 99999 |

  Scenario Outline: A post has its comments
    When I request the comments of post <id>
    Then the response status is 200
    And there are <count> comments

    Examples:
      | id | count |
      | 1  | 5     |
      | 2  | 5     |

  Scenario: The users endpoint lists ten users
    When I request all users
    Then the response status is 200
    And there are 10 users
