# BDD Cucumber Automation Framework

Java 17 · Selenium 4 · Cucumber 7 · TestNG · Maven · Log4j2 · Allure · RestAssured · Playwright

![UI Tests](https://github.com/Sushaaannt/BDDCucumber/actions/workflows/tests.yml/badge.svg)

## Run
```bash
mvn test                                   # all scenarios, headless, 3 in parallel
mvn test -Dheadless=false                  # watch the browser
mvn test -Dcucumber.filter.tags="@smoke"   # by tag
mvn test -Dbrowser=firefox                 # chrome | firefox | edge
mvn test -DsuiteXmlFile=testng-rerun.xml   # re-run only failed scenarios
```
Report: `target/cucumber-reports/report.html`

## Structure
| Path | What |
|---|---|
| `src/main/java/framework` | config, DriverFactory (ThreadLocal), Page Objects |
| `src/test/java/framework` | hooks, step definitions, TestNG runners, shared TestContext |
| `src/test/resources/features/saucedemo` | Gherkin features (practice site saucedemo.com) |
| `src/test/java/stepdefination`, `generic`, `modules` | original keyword-style framework (JSON locators + reflection) |
| `src/test/java/apiAutomation` | RestAssured API chapters |
| `docs/` | 📚 **[Study guide](docs/README.md)**: theory + examples for every topic |
