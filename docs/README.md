# 📚 Automation Testing Study Guide

These are simple notes, each with theory and runnable examples. Read them in order: every file builds on the one before it.
Most examples come from the code in **this repo**, so you can open the real file and see it working.

| # | Topic | What you will learn |
|---|-------|---------------------|
| 00 | [Framework review](00-framework-review.md) | What was missing in my projects, what was fixed, how this framework works end to end |
| 01 | [Core Java essentials](01-java-core-essentials.md) | String, arrays, static/final, abstract vs interface, exceptions, enums |
| 02 | [Collections, generics, streams](02-java-collections-and-streams.md) | List/Set/Map, generics, lambdas, Stream API, Optional |
| 03 | [Maven](03-maven.md) | pom.xml, dependencies, scopes, lifecycle, plugins, command line |
| 04 | [TestNG](04-testng.md) | Annotations, assertions, groups, DataProvider, parallel, listeners, retry |
| 05 | [Selenium essentials](05-selenium-essentials.md) | Architecture, locators, waits, actions, JS, frames, windows, alerts |
| 06 | [Page Object Model & design patterns](06-page-object-model.md) | POM, PageFactory, BasePage, Singleton, Factory, ThreadLocal |
| 07 | [Cucumber BDD](07-cucumber-bdd.md) | Gherkin, step definitions, data tables, hooks, tags, runners, DI |
| 08 | [Data-driven testing](08-data-driven-testing.md) | properties, Excel (Apache POI), JSON, DataProvider, fake data |
| 09 | [Logging & reporting](09-logging-and-reporting.md) | Log4j2, Cucumber HTML report, Allure, screenshots |
| 10 | [Parallel runs, CI & Git](10-parallel-ci-git.md) | ThreadLocal, Selenium Grid, GitHub Actions, everyday git |
| 11 | [API testing with RestAssured](11-api-testing-restassured.md) | given/when/then, status codes, JSON, POJOs, schema |
| 12 | [Interview questions](12-interview-questions.md) | 60+ common questions with short answers |

### Notes I wrote earlier (still useful)
- [OOPs concepts](../src/test/java/javaDoc/allCommonMethodsForPractice/OOPs%20concept.md)
- [Collection Framework](../src/test/java/javaDoc/allCommonMethodsForPractice/Collection%20Framework.md)
- [ArrayList methods](../src/test/java/javaDoc/allCommonMethodsForPractice/arraylistMethods.md)
- [Waits in Selenium](../src/test/java/javaDoc/allCommonMethodsForPractice/Synchronization%20Or%20Waits%20In%20Selenium.md)
- [Constructors](../src/test/java/javaDoc/constructors/constructorTypes.md)
- API chapters: [1](../src/test/java/apiAutomation/Chapter01/Stage1.md) · [2](../src/test/java/apiAutomation/Chapter02/Stage2.md) · [3](../src/test/java/apiAutomation/Chapter03/stage3.md) · [4](../src/test/java/apiAutomation/Chapter04/Stage4.md) · [5](../src/test/java/apiAutomation/Chapter05/Stage5.md)

### Quick start
```bash
mvn test                                   # run every scenario (headless Chrome)
mvn test -Dheadless=false                  # watch the browser
mvn test -Dcucumber.filter.tags="@smoke"   # only smoke tests
mvn test -Dbrowser=firefox                 # another browser
open target/cucumber-reports/report.html   # see the report (Mac)
```

> **Study tip:** for each topic, read the note, open the matching class in `src/test/java/framework` or `src/main/java/framework`, change one thing, and run `mvn test` to see what happens.
