# Cucumber BDD sample (Java + Maven + REST Assured + Selenium)

> **Note:** this is a sample project I wrote to demonstrate test framework structure and practice. It runs against public demo targets only. It is not employer work, not a production deliverable, and contains no proprietary code or data.

Gherkin feature files with Cucumber-JVM step definitions. Two targets: public demo REST APIs ([restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html), [JSONPlaceholder](https://jsonplaceholder.typicode.com)) and the demo shop [saucedemo.com](https://www.saucedemo.com) in the browser.

## What it covers
| Feature file | Tag | What it checks |
|---|---|---|
| `booking_api.feature` | `@api` | create, update and delete a booking, read it back |
| `posts_api.feature` | `@api` | fetch a post, scenario outline for missing ids (404) |
| `shop_login.feature` | `@ui` | valid login, locked-out user error |

## Structure
```
src/test/resources/features/     Gherkin scenarios (business wording only)
src/test/java/demo/steps/        step definitions: BookingSteps (REST Assured), UiSteps (Selenium), Hooks
src/test/java/demo/RunCucumberTest.java   JUnit Platform suite entry point
pom.xml                          Cucumber 7, JUnit 5, REST Assured, Selenium
```

## Run it
Needs JDK 11+, Maven 3.8+ and Google Chrome for the `@ui` scenarios.
```bash
mvn test                              # everything
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@api"
```
HTML report: `target/cucumber-report.html`.

## Design notes
- Feature files say what happens, step definitions say how. Steps are reused across scenarios.
- API scenarios clean up the booking they create in an `@After` hook.
- The credentials used are the public demo ones documented by each site.
- Both API services are shared public sandboxes, so an occasional slow response is possible.
