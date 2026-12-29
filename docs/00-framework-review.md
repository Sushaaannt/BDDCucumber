# 00 · Framework review: what was missing and what was added

I reviewed every Java repo: **Java**, **LogicalPrograms**, **selenium**, **Maven** and **BDDCucumber**.

## 1. What each repo already covers

| Repo | Covers | Missing (now covered in these notes) |
|------|--------|---------------------------------------|
| Java | variables, loops, if/switch, methods, static, constructors, inheritance, access specifiers, basic collections | String/StringBuilder, interfaces & abstract classes, exception handling, enums, generics, Java 8 streams → notes 01, 02 |
| LogicalPrograms | reverse, palindrome, prime, Armstrong, factorial, char count with HashMap | interview Q&A → note 12 |
| selenium | WebDriver, XPath, list boxes, Actions, pop-ups, frames, web tables, screenshots, Excel, scrolling | CSS selectors, waits strategy, JS executor, file upload, browser options, Selenium Grid, exceptions → note 05 |
| Maven | POM pages with PageFactory, Excel data, screenshots on failure | config file, TestNG dependency, relative paths, testng.xml → notes 03, 04, 06 |
| BDDCucumber | Cucumber + JUnit runner, JSON locators, Excel utility, Playwright steps, RestAssured chapters | see the next section |

## 2. Problems found in the BDDCucumber framework (all fixed)

| # | Problem | Why it matters | Fix |
|---|---------|----------------|-----|
| 1 | Surefire only ran `**/*Test.java`, but the runner is `TestRunner` | `mvn test` ran **0 tests** | Surefire now runs `testng.xml` |
| 2 | Step `"user navigates to <url> using chrome broser"` | Typo ("broser"), and `<url>` was not a parameter, so the step never matched | Now `{string}` and the feature passes `"<url>"` |
| 3 | `@After postExecution` called `applicationName.equalsIgnoreCase(...)` | `applicationName` is null → **NullPointerException after every scenario** | `"Replatforming".equalsIgnoreCase(applicationName)` (null-safe) |
| 4 | `throw new Exception()` in the business-component step | The real error was thrown away and the failure had no message | `throw new Exception("Could not run ...", e)` |
| 5 | Hard-coded `/Users/sushaaannt/.../chromedriver` paths and a chromedriver binary in git | Breaks on any other machine; the driver goes out of date | Removed. Selenium Manager downloads the driver itself |
| 6 | Playwright `setExecutablePath(chromedriver)` | Playwright needs a **browser** path, not a driver | Removed; `setChannel("chrome")` is enough |
| 7 | `log4j 1.2.17` dependency | Old, unsupported, known security holes | Removed; everything uses Log4j2 |
| 8 | `log4j2.xml` in `src/main/` | Not on the classpath, so it was never loaded | Moved to `src/main/resources/` |
| 9 | `JsonHandler` used `io.cucumber.core.internal...jackson` | Cucumber's private internal copy can disappear in any upgrade | Uses the real `com.fasterxml.jackson` |
| 10 | `getJsonData("type")` returned `locator` | Wrong value returned | Returns `type` |
| 11 | `FileOperations.addColumn` | `cell` stayed null when the row had cells → NPE | Always creates the next cell |
| 12 | Yellow cell colour used `setFillForegroundColor(pattern)` | Colour never applied | `setFillPattern(SOLID_FOREGROUND)` |
| 13 | Playwright dropdown `waitForSelector(options.toString())` | Waited for a nonsense selector | `waitForElementState(VISIBLE)` + real assertion |
| 14 | `javafaker`, `xlsx-streamer`, `junit-bom` | Unused or abandoned, and they cause version conflicts | Replaced javafaker with `datafaker`; removed the rest |
| 15 | No `.gitignore` for target/logs/.DS_Store | Build junk got committed | Proper `.gitignore` |

## 3. Pieces a real framework needs (were missing, now added)

```
src/main/java/framework/
 ├── config/ConfigReader.java      ← reads config.properties, -D overrides
 ├── driver/DriverFactory.java     ← creates browser, ThreadLocal, chrome/firefox/edge, headless
 ├── pages/BasePage.java           ← common wait/click/type for all pages
 ├── pages/LoginPage.java          ← Page Object
 ├── pages/ProductsPage.java       ← Page Object (lists, Select, dynamic XPath, streams)
 └── utils/ScreenshotUtils.java
src/main/resources/
 ├── config.properties             ← URL, browser, timeouts
 └── log4j2.xml
src/test/java/framework/
 ├── context/TestContext.java      ← shares pages between step classes (PicoContainer DI)
 ├── hooks/Hooks.java              ← open/close browser, screenshot on failure
 ├── steps/LoginSteps.java         ← thin steps: call page + assert
 ├── steps/ProductSteps.java       ← DataTable, {int}, sorting check
 └── runners/
     ├── SauceDemoRunner.java      ← TestNG + parallel scenarios + reports
     └── FailedRerunRunner.java    ← re-runs only failed scenarios
src/test/resources/features/saucedemo/
 ├── login.feature                 ← Background, Scenario Outline, tags
 └── products.feature              ← DataTable, multiple scenarios
testng.xml / testng-rerun.xml      ← suite files (thread count)
.github/workflows/tests.yml        ← CI: runs tests on every push
```

The tests use **https://www.saucedemo.com**, a free site made for automation practice
(user `standard_user`, password `secret_sauce`).

## 4. How one scenario flows through the framework

```
mvn test
  └─ Surefire reads testng.xml
       └─ SauceDemoRunner (TestNG) finds the .feature files
            └─ for each scenario (3 at a time, in parallel):
                 Hooks @Before      → DriverFactory.initDriver()  (ThreadLocal browser)
                 Background         → LoginSteps → TestContext.loginPage().open()
                 When/Then steps    → Page Object methods → explicit waits → assertions
                 Hooks @AfterStep   → screenshot attached if a step failed
                 Hooks @After       → DriverFactory.quitDriver()
            └─ plugins write: report.html, report.json, rerun.txt, allure-results
```

## 5. Old style vs new style (same task)

**Old** (`Maven/class01baseclass`):
```java
System.setProperty("webdriver.chrome.driver", "D:\\New folder\\Maven\\Browsers\\chromedriver.exe");
driver = new ChromeDriver();
driver.manage().timeouts().implicitlyWait(2, TimeUnit.SECONDS);
driver.get("https://...");
```
**New** (`DriverFactory` + `config.properties`):
```java
DriverFactory.initDriver();                       // browser + headless come from config
new LoginPage(DriverFactory.getDriver()).open();  // URL comes from config
```
Why it's better: no machine-specific paths, you can change the browser without touching code, it's safe for parallel runs, and it uses explicit waits only.

## 6. Ideas to try next (practice tasks)
1. Add a `CheckoutPage` and a `checkout.feature` (fill the form, finish the order, check "Thank you for your order!").
2. Add a `@Before("@api")` hook that skips the browser for API scenarios.
3. Read test users from `src/test/resources/testdata/users.json` instead of hard-coding them in features.
4. Add a TestNG `IRetryAnalyzer` (see note 04) and plug it in with a listener.
5. Run on Selenium Grid with Docker (note 10).
