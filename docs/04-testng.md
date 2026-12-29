# 04 · TestNG

TestNG = **Test** **N**ext **G**eneration. It's a testing framework that decides which methods are tests, the order they run in, and pass/fail.
Your **Maven** repo already uses `@BeforeClass`, `@BeforeMethod`, `@Test`, `@AfterMethod` and `ITestResult`.

---

## 1. Annotations and their order

```
@BeforeSuite      once before everything
 @BeforeTest      before each <test> in testng.xml
  @BeforeClass    once per class
   @BeforeMethod  before EVERY @Test
     @Test
   @AfterMethod   after EVERY @Test
  @AfterClass
 @AfterTest
@AfterSuite
```

```java
public class LoginTest {
    WebDriver driver;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.get("https://www.saucedemo.com/");
    }

    @Test
    public void validLogin() {
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();
        Assert.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }

    @AfterMethod
    public void tearDown() { driver.quit(); }
}
```

## 2. @Test attributes

```java
@Test(priority = 1)                          // lower runs first (default 0)
@Test(enabled = false)                       // skip
@Test(groups = {"smoke", "regression"})
@Test(dependsOnMethods = "validLogin")       // skipped if validLogin fails
@Test(invocationCount = 3)                   // run 3 times
@Test(timeOut = 5000)                        // fail if it takes > 5 s
@Test(expectedExceptions = ArithmeticException.class)
@Test(description = "Login with valid user")
@Test(retryAnalyzer = RetryAnalyzer.class)
```
Without priority, tests run in **alphabetical** order of method name.

## 3. Assertions

### Hard assert: stops the test at the first failure
```java
Assert.assertEquals(actual, expected, "Title mismatch");
Assert.assertTrue(element.isDisplayed());
Assert.assertFalse(list.isEmpty());
Assert.assertNotNull(driver);
Assert.fail("Should not reach here");
```
⚠️ In TestNG the order is `assertEquals(actual, expected)`. JUnit uses the opposite order (expected, actual).

### Soft assert: checks everything, reports at the end
```java
SoftAssert soft = new SoftAssert();
soft.assertEquals(title, "Products");
soft.assertTrue(cartIcon.isDisplayed());
soft.assertEquals(count, 6);
soft.assertAll();   // ← REQUIRED, otherwise failures are ignored!
```

## 4. testng.xml: the suite file

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Regression" parallel="methods" thread-count="3">
    <parameter name="browser" value="chrome"/>
    <test name="Login tests">
        <groups>
            <run><include name="smoke"/><exclude name="broken"/></run>
        </groups>
        <classes>
            <class name="tests.LoginTest"/>
            <class name="tests.CartTest">
                <methods><include name="addToCart"/></methods>
            </class>
        </classes>
    </test>
</suite>
```
Using a parameter:
```java
@Parameters("browser")
@BeforeMethod
public void setUp(String browser) { ... }
```

## 5. DataProvider: data-driven tests

```java
@DataProvider(name = "badLogins")
public Object[][] badLogins() {
    return new Object[][] {
        {"locked_out_user", "secret_sauce", "locked out"},
        {"standard_user",   "wrong",        "do not match"},
    };
}

@Test(dataProvider = "badLogins")
public void loginFails(String user, String pass, String error) {
    // runs once per row
}
```
`@DataProvider(parallel = true)` runs the rows at the same time. That's exactly how `SauceDemoRunner` runs Cucumber scenarios in parallel:
```java
@Override
@DataProvider(parallel = true)
public Object[][] scenarios() { return super.scenarios(); }
```
Thread count comes from `data-provider-thread-count="3"` in `testng.xml`.

## 6. Parallel execution

`parallel=` in testng.xml can be `methods`, `classes`, `tests` or `instances`.
Each thread needs its **own** WebDriver, which is why `DriverFactory` uses `ThreadLocal` (note 10).

## 7. Listeners: react to test events

```java
public class TestListener implements ITestListener {
    @Override public void onTestStart(ITestResult r)   { System.out.println("START " + r.getName()); }
    @Override public void onTestSuccess(ITestResult r) { System.out.println("PASS "  + r.getName()); }
    @Override public void onTestFailure(ITestResult r) {
        System.out.println("FAIL " + r.getName() + " → " + r.getThrowable());
        // take a screenshot here
    }
}
```
Attach it in either of two ways:
```java
@Listeners(TestListener.class)
public class LoginTest { }
```
```xml
<listeners><listener class-name="listeners.TestListener"/></listeners>
```

## 8. Retry flaky tests

```java
public class RetryAnalyzer implements IRetryAnalyzer {
    private int count = 0;
    private static final int MAX = 2;

    @Override
    public boolean retry(ITestResult result) {
        if (count < MAX) { count++; return true; }   // true = run again
        return false;
    }
}

@Test(retryAnalyzer = RetryAnalyzer.class)
public void sometimesFlaky() { }
```
To apply it to every test automatically, implement `IAnnotationTransformer` and call `annotation.setRetryAnalyzer(RetryAnalyzer.class)`.
For Cucumber, this repo uses a different approach: the `rerun` plugin plus `FailedRerunRunner` (note 07).

## 9. TestNG vs JUnit (quick)

| | TestNG | JUnit 4 | JUnit 5 |
|---|---|---|---|
| Before each | @BeforeMethod | @Before | @BeforeEach |
| Before class | @BeforeClass | @BeforeClass (static) | @BeforeAll (static) |
| Data driven | @DataProvider | Parameterized runner | @ParameterizedTest |
| Groups | groups | @Category | @Tag |
| Suite XML | yes | no | no |
| Parallel | built in | limited | config |

## 10. Reports
After `mvn test`, TestNG writes `target/surefire-reports/index.html` and `emailable-report.html`.
`test-output/` is the Eclipse plugin's output folder. Don't commit it (your Maven and selenium repos did).

## ✍️ Practice
1. Write a `LoginTest` with a DataProvider of 3 users against saucedemo.
2. Add a listener that prints the time each test took (`r.getEndMillis() - r.getStartMillis()`).
3. Make one test depend on another, fail the first one, and see the second get skipped.
