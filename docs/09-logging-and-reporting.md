# 09 · Logging & reporting

## 1. Why logging instead of System.out.println?
| println | Logger |
|---|---|
| always prints | levels: turn DEBUG off in CI, on locally |
| console only | console + file + more |
| no time/thread | time, thread, class name automatically |

## 2. Log4j2

**Dependencies** (already in the pom): `log4j-api`, `log4j-core`.
❌ Don't use the old `log4j:log4j:1.2.17`. It's dead and has security holes. This repo removed it.

**Config:** `src/main/resources/log4j2.xml`
```xml
<Configuration status="INFO">
  <Appenders>
    <Console name="Console" target="SYSTEM_OUT">
      <PatternLayout pattern="%d{HH:mm:ss.SSS} [%t] %-5level %logger{36} - %msg%n"/>
    </Console>
    <File name="File" fileName="logs/automation.log">
      <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss} [%t] %-5level %logger{36} - %msg%n"/>
    </File>
  </Appenders>
  <Loggers>
    <Root level="info">
      <AppenderRef ref="Console"/>
      <AppenderRef ref="File"/>
    </Root>
  </Loggers>
</Configuration>
```
Pattern codes: `%d` date · `%t` thread · `%level` · `%logger` class · `%msg` message · `%n` new line.

**Usage**
```java
private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

LOG.info("Starting {} (headless={})", browser, headless);   // {} placeholders
LOG.debug("Locator used: {}", xpath);
LOG.warn("Retrying click");
LOG.error("Login failed", exception);                        // prints the stack trace
```
Levels from most to least detail: `TRACE < DEBUG < INFO < WARN < ERROR < FATAL`.
Setting the level to `info` shows INFO, WARN, ERROR and FATAL.

## 3. Reports in this framework

After `mvn test`:

| Report | Where | Open with |
|---|---|---|
| Cucumber HTML | `target/cucumber-reports/report.html` | any browser |
| Cucumber JSON | `target/cucumber-reports/report.json` | input for other tools (Jenkins plugins) |
| Rerun list | `target/rerun.txt` | `FailedRerunRunner` |
| Allure results | `target/allure-results/` (or `allure-results/`) | `allure serve` |
| TestNG/Surefire | `target/surefire-reports/` | browser |

Screenshots of failed steps are attached **inside** the Cucumber and Allure reports by `Hooks.screenshotOnFailedStep`.

### Allure (nice dashboard)
```bash
brew install allure          # once (Mac)
mvn test
allure serve target/allure-results    # or allure-results, depending on config
```
Shows trends, history, steps, screenshots and timings.

### Extent Reports (popular alternative)
Add `tech.grasshopper:extentreports-cucumber7-adapter` and the plugin
`com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:`, plus an `extent.properties` file.
(Your `GenericSteps.postExecution` already has the Extent code commented out.)

## 4. Screenshot on failure: 3 ways
1. **Cucumber hook** (this repo): `@AfterStep` → `scenario.attach(bytes, "image/png", name)`
2. **TestNG listener**: `onTestFailure(ITestResult)` → save the file
3. **@AfterMethod with ITestResult** (your Maven repo):
```java
@AfterMethod
public void after(ITestResult result) {
    if (result.getStatus() == ITestResult.FAILURE) { captureScreenshot(driver, result.getName()); }
}
```
Name the files with the test name and a timestamp, so screenshots from parallel runs don't overwrite each other.

## ✍️ Practice
1. Change the root level to `debug` and add `LOG.debug` lines in `BasePage.click`.
2. Make one assertion fail on purpose, run, and find the screenshot in `report.html`.
3. Install Allure and open the dashboard.
