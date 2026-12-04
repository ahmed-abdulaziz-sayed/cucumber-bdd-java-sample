# Cucumber BDD sample (Java + Maven + REST Assured + Selenium)

> **Note:** this is a sample project I wrote to demonstrate test framework structure and practice. It runs against public demo targets only. It is not employer work, not a production deliverable, and contains no proprietary code or data.

Gherkin feature files with Cucumber-JVM step definitions. Two targets: public demo REST APIs ([restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html), [JSONPlaceholder](https://jsonplaceholder.typicode.com)) and the demo shop [saucedemo.com](https://www.saucedemo.com) in the browser.

## What it covers (25 scenarios, 3 tagged `@smoke`)
| Feature file | Tag | What it checks |
|---|---|---|
| `booking_api.feature` | `@api` | create and read back a booking, scenario outline creating three bookings from an example table, update one field, full update (PUT) replacing the booking, delete then 404, delete without a token refused (403), unknown booking (404) |
| `posts_api.feature` | `@api` | fetch a post with a title and body, scenario outline for missing ids (404), scenario outline for a post's comments, users endpoint lists ten users |
| `shop_login.feature` | `@ui` | valid login, logout back to the login page, locked-out user error, invalid-credential outline including empty fields, product list refused without a session, cart badge updates after adding a product |

## Structure
```
src/test/resources/features/     Gherkin scenarios (business wording only)
src/test/resources/testng-*.xml  TestNG suites: smoke (@smoke) and regression (everything except @wip)
src/test/java/demo/steps/        step definitions: BookingSteps (REST Assured), UiSteps (Selenium)
src/test/java/demo/steps/        ApiContext, UiContext (per-scenario state), Hooks (cleanup, failure evidence)
src/test/java/demo/              AbstractRunner (parallel data provider), SmokeRunner, RegressionRunner
pom.xml                          Cucumber 7, TestNG 7, PicoContainer, Allure, REST Assured, Selenium
```

## How it runs
- Cucumber runs through TestNG: `AbstractRunner extends AbstractTestNGCucumberTests` and overrides `scenarios()` with `@DataProvider(parallel = true)`, so every scenario is a TestNG test and scenarios run in parallel (3 threads, set in the suite xml).
- State is not static. Cucumber PicoContainer creates `ApiContext` and `UiContext` per scenario, so each scenario gets its own browser and its own response, which is what makes parallel runs safe.
- Scenario outlines drive the negative login cases and the missing-post cases from example tables.
- On failure the `Hooks` class attaches the last API response (status and body) or a browser screenshot to the Cucumber and Allure reports, and saves screenshots to `target/screenshots/`.

## Run it
Needs JDK 11+, Maven 3.8+ and Google Chrome for the `@ui` scenarios.
```bash
mvn test                                                       # regression suite
mvn test -DsuiteXmlFile=src/test/resources/testng-smoke.xml    # smoke suite
```
Reports: `target/cucumber-report.html`, and Allure results in `target/allure-results/` (open with `allure serve target/allure-results` if you have the Allure CLI).

## CI
GitHub Actions runs the smoke suite, then the regression suite, and uploads the Cucumber HTML report, Allure results and any failure screenshots as an artifact.

## Design notes
- Feature files say what happens, step definitions say how. Steps are reused across scenarios.
- API scenarios clean up the booking they create in an `@After` hook.
- The credentials used are the public demo ones documented by each site.
- Both API services are shared public sandboxes, so an occasional slow response is possible.
