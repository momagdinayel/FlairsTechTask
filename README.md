# FlairsTech Task: OrangeHRM user-records automation

[![UI tests](https://github.com/momagdinayel/FlairsTechTask/actions/workflows/tests.yml/badge.svg)](https://github.com/momagdinayel/FlairsTechTask/actions/workflows/tests.yml)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-4.55-43B02A?logo=selenium&logoColor=white)
![Cucumber](https://img.shields.io/badge/Cucumber-8.1-23D96C?logo=cucumber&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-runner-FF7F00)
![Allure](https://img.shields.io/badge/Allure-3.2-orange)

A BDD UI test suite for the [OrangeHRM open-source demo](https://opensource-demo.orangehrmlive.com/). It checks that the **System Users** record count goes up by one when a user is added and returns to the original number when that user is deleted.

It started as a hiring assessment and is kept up to date. The suite runs weekly on GitHub Actions, so a change on the demo site shows up as a failing badge.

## What it covers

| # | Scenario | Checks |
|---|----------|--------|
| 1 | Login with valid data | Redirect to the dashboard and the user menu is visible |
| 2 | Read the number of records | Parses "(N) Records Found" on **Admin → User Management** |
| 3 | Add a new system user | Fills role, status, employee (autocomplete) and credentials, then saves; count = N + 1 |
| 4 | Delete that user | Searches by username, deletes and confirms; count = N |

The scenarios live in [`F01_NumberOfRecords.feature`](src/main/resources/features/F01_NumberOfRecords.feature).

## Tech stack

- **Selenium 4** with **Selenium Manager**, so no driver binaries or WebDriverManager are needed
- **Cucumber 8** (Gherkin) run through **TestNG** (`AbstractTestNGCucumberTests`)
- **Page Object Model**: `P01_LoginPage`, `P02_DashboardPage` and `P03_AdminPage`
- **Explicit waits** (`WebDriverWait` + `ExpectedConditions`) instead of `Thread.sleep`
- Reports: **Allure**, the Cucumber HTML / JSON / JUnit outputs, and **masterthought cucumber-reporting**
- **GitHub Actions** CI with headless Chrome

## Project structure

```
src
├── main
│   ├── java/Pages/                 # Page objects
│   └── resources/features/         # Gherkin feature files
└── test
    └── java/org/example
        ├── Runners/TestRunner.java # Cucumber + TestNG runner and report plugins
        └── StepDefinition/         # Step definitions and browser lifecycle
```

## Run it

You need JDK 21+, Maven 3.9+ and Google Chrome.

```bash
# headed (opens Chrome)
mvn clean verify

# headless, as in CI
mvn clean verify -Dheadless=true
```

## Reports

| Report | Location |
|--------|----------|
| Cucumber HTML (masterthought) | `target/cucumber-html-reports/overview-features.html` |
| Cucumber built-in HTML | `target/cucumber.html` |
| Allure | `allure serve allure-results` (needs the [Allure CLI](https://allurereport.org/docs/install/)) |

On CI, all reports are uploaded as the **test-reports** artifact of each run.

## Notes

- The demo site is shared: other visitors add and delete users at the same time, so the global "(N) Records Found" can change between two steps. The suite still prints that number, but the add/delete assertions count only the test user it creates, whose username is unique per run (`MoMagdi` + a number).
- The test user created in scenario 3 is deleted again in scenario 4.
- Every locator also matches the Spanish UI labels, so the suite works when the demo's language is switched.

## Changelog

- **2026-12**: modernized to Java 21, Selenium 4.55, Cucumber 8.1 and Allure 3.2. WebDriverManager was replaced by Selenium Manager, Edge by Chrome with headless support, and fixed sleeps by explicit waits. Added GitHub Actions CI and stopped committing IDE/report files.
- **2024-04**: first version (assessment submission).
