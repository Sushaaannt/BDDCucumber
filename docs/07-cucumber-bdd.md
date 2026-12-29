# 07 · Cucumber BDD

## 1. What is BDD?
**Behaviour-Driven Development** means writing tests in plain English that the business, developers and testers all understand.
Cucumber reads those English files (`.feature`) and runs the matching Java methods (**step definitions**).

```
login.feature (English)  ──matches──▶  LoginSteps.java (Java)  ──calls──▶  LoginPage.java (Selenium)
```

## 2. Gherkin keywords

```gherkin
@login                                  # tag (for filtering)
Feature: Login to Swag Labs             # one feature per file
  As a shopper                          # free description
  I want to log in
  So that I can buy products

  Background:                           # runs before EVERY scenario in this file
    Given the user is on the login page

  @smoke
  Scenario: Successful login
    Given ...    # precondition / setup
    When  ...    # action
    Then  ...    # expected result
    And   ...    # continue previous type
    But   ...    # negative continuation
```
`Given/When/Then/And/But` are all the same to Cucumber. They only exist to make the file readable.

## 3. Step definitions and parameters

```java
@When("the user logs in with username {string} and password {string}")
public void theUserLogsIn(String username, String password) { ... }

@Then("the cart badge shows {int}")
public void theCartBadgeShows(int expected) { ... }
```
| Expression | Matches | Java type |
|---|---|---|
| `{string}` | `"text"` or `'text'` | String |
| `{int}` | `42` | int |
| `{double}` / `{float}` | `3.5` | double |
| `{word}` | one word without quotes | String |
| `{}` | anything | String/Object |

You can also use **regular expressions** (old style):
```java
@Given("^user switches to application \"([^\"]*)\"$")
```

**Missing step?** Run the test and Cucumber prints a ready-made snippet to copy.
**Duplicate step text** in two classes → `DuplicateStepDefinitionException`.

## 4. Scenario Outline + Examples
The same steps run once per row:
```gherkin
Scenario Outline: Login is rejected for bad credentials
  When the user logs in with username "<username>" and password "<password>"
  Then the error message "<message>" is shown

  Examples:
    | username        | password     | message                              |
    | locked_out_user | secret_sauce | Epic sadface: Sorry, this user ...   |
    | standard_user   | wrong_pass   | Epic sadface: Username and password… |
```
`<username>` is replaced with the value from each row. Put quotes around it if the step uses `{string}`.
The old step `user navigates to <url> using chrome broser` didn't do this, so it never matched (note 00, bug #2).

## 5. Data Tables: pass a table into ONE step
```gherkin
Then the following products are listed:
  | Sauce Labs Backpack     |
  | Sauce Labs Bike Light   |
```
```java
@Then("the following products are listed:")
public void productsListed(DataTable table) {
    List<String> names = table.asList();
}
```
Other shapes:
```gherkin
| username      | password     |
| standard_user | secret_sauce |
```
```java
List<Map<String, String>> rows = table.asMaps();   // [{username=standard_user, password=secret_sauce}]
Map<String, String> kv = table.asMap();            // 2 columns, no header → key/value
List<List<String>> raw = table.asLists();
```
**Outline vs DataTable:** an Outline repeats the **whole scenario**; a DataTable gives data to **one step**.

## 6. Hooks
```java
@Before            // before every scenario
@Before("@ui")     // only scenarios tagged @ui
@After             // after every scenario (even failed ones)
@BeforeStep / @AfterStep
@BeforeAll / @AfterAll   // static methods, once per run
```
```java
@AfterStep
public void screenshotOnFailedStep(Scenario scenario) {
    if (scenario.isFailed()) {
        scenario.attach(ScreenshotUtils.takeScreenshot(), "image/png", "failed-step");
    }
}
```
`order`: for `@Before` the lower number runs first; for `@After` the higher number runs first.
Useful `Scenario` methods: `getName()`, `getSourceTagNames()`, `isFailed()`, `getStatus()`, `attach()`, `log()`.

## 7. Tags: choose what to run
```bash
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@smoke or @regression"
mvn test -Dcucumber.filter.tags="@regression and not @wip"
```
A tag on the Feature applies to every scenario in it. A tag on `Examples:` applies only to those rows.

## 8. Runners

### JUnit 4 runner (your original `helper/TestRunner`)
```java
@RunWith(Cucumber.class)
@CucumberOptions(features = "src/test/resources/features", glue = "stepdefination", tags = "@tag1")
public class TestRunner { }
```

### TestNG runner (new `SauceDemoRunner`): supports parallel runs
```java
@CucumberOptions(
    features = "src/test/resources/features/saucedemo",
    glue = {"framework.steps", "framework.hooks"},
    tags = "not @wip",
    plugin = {"pretty", "html:target/cucumber-reports/report.html",
              "json:target/cucumber-reports/report.json", "rerun:target/rerun.txt"},
    monochrome = true
)
public class SauceDemoRunner extends AbstractTestNGCucumberTests {
    @Override @DataProvider(parallel = true)
    public Object[][] scenarios() { return super.scenarios(); }
}
```

| Option | Meaning |
|---|---|
| features | folder/file of `.feature` files |
| glue | packages with steps **and** hooks |
| tags | filter |
| plugin | reports (pretty, html, json, junit, rerun, allure) |
| dryRun = true | only checks that every step has a definition; no browser opens |
| monochrome | readable console output |

### Re-run failed scenarios
The `rerun:target/rerun.txt` plugin writes the failed scenarios to a file, and `FailedRerunRunner` (`features = "@target/rerun.txt"`) runs only those:
```bash
mvn test                                   # some fail → target/rerun.txt
mvn test -DsuiteXmlFile=testng-rerun.xml   # retry only them
```

## 9. Sharing state between step classes (Dependency Injection)
Problem: `LoginSteps` logs in, and `ProductSteps` needs the same browser and pages.
❌ `static` variables break when scenarios run in parallel.
✅ **cucumber-picocontainer**: add the dependency, then ask for a shared object in the constructor:
```java
public class LoginSteps {
    private final TestContext context;
    public LoginSteps(TestContext context) { this.context = context; }
}
public class ProductSteps {
    private final TestContext context;
    public ProductSteps(TestContext context) { this.context = context; }  // SAME object
}
```
Cucumber creates a **new** TestContext for every scenario, so scenarios never leak data into each other.

## 10. Your "business component" approach (GenericSteps)
Your original framework calls Java methods by name using **reflection**:
```gherkin
Given user calls business component "sampleMethod" from location "Page1"
```
```java
Object obj = Class.forName("modules." + className).getDeclaredConstructor().newInstance();
obj.getClass().getMethod(methodName).invoke(obj);
```
- ✅ Pros: you can add new methods without writing new steps (a keyword-driven style).
- ❌ Cons: no compile-time checking (a typo only fails at runtime), and the feature files become less readable for business users.

Both styles are valid. Interviewers like to hear that you know the trade-off.

## 11. Best practices
1. One behaviour per scenario; aim for under ~8 steps.
2. Write steps from the user's view ("logs in"), not the UI's ("clicks button id=login").
3. Keep step definitions thin; logic goes in pages and utils.
4. Use Background only for steps **every** scenario really needs.
5. Don't make scenarios depend on each other. Each one must run alone and in any order.

## ✍️ Practice
1. Write `checkout.feature` with a DataTable of first name, last name and zip, using `table.asMap()`.
2. Add `@Before("@products")` that logs in automatically, then remove the Background.
3. Run with `dryRun = true` after adding a new step, and read the snippet Cucumber prints.
