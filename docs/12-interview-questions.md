# 12 · Interview questions (short answers)

## Java
1. **JDK vs JRE vs JVM?** JVM runs bytecode; JRE = JVM + libraries (to run programs); JDK = JRE + compiler and tools (to develop).
2. **Why is String immutable?** Security, thread safety, and the String pool can reuse the same object.
3. **`==` vs `equals()`?** `==` compares references; `equals()` compares content.
4. **String vs StringBuilder vs StringBuffer?** Immutable / mutable and fast / mutable and synchronized.
5. **Overloading vs overriding?** Same name with different parameters (compile time) / same signature in a child class (runtime).
6. **Abstract class vs interface?** Abstract classes can hold state and constructors, and you extend only one; interfaces are contracts, and a class can implement many.
7. **`final`, `finally`, `finalize`?** Constant, no override or extend / a block that always runs after try / an old GC hook (deprecated).
8. **Checked vs unchecked exceptions?** Checked must be handled at compile time (IOException); unchecked extend RuntimeException (NPE).
9. **`throw` vs `throws`?** `throw` throws an exception; `throws` declares one in the method signature.
10. **ArrayList vs LinkedList?** ArrayList has fast get(i); LinkedList has fast add/remove at the ends.
11. **HashMap vs Hashtable vs ConcurrentHashMap?** Not synchronized and allows one null key / synchronized and old / thread-safe and fast.
12. **HashSet vs TreeSet?** No order / sorted.
13. **How does HashMap work?** It uses `hashCode()` to pick a bucket and `equals()` to find the key inside the bucket.
14. **Static vs instance?** Static belongs to the class (one copy); instance members belong to each object.
15. **Can we override a static method?** No. It's hidden, not overridden.
16. **What is a constructor? Can it be private?** It initialises an object; yes, private constructors are used for Singleton and utility classes.
17. **`this` vs `super`?** The current object / the parent class.
18. **What is a lambda / stream?** A short anonymous function / a pipeline to filter and map collections.
19. **Comparable vs Comparator?** Natural order inside the class (`compareTo`) / an external custom order (`compare`).
20. **What is autoboxing?** Automatic conversion between int and Integer.

## Selenium
21. **Selenium components?** WebDriver, Grid, IDE.
22. **What changed in Selenium 4?** W3C protocol, relative locators, new window/tab, element screenshots, Selenium Manager, CDP access.
23. **findElement vs findElements?** One element, throws if missing / a list, empty if missing.
24. **Locator priority?** id → name → CSS → XPath.
25. **Absolute vs relative XPath?** `/html/body/...` (fragile) vs `//tag[@attr]` (robust).
26. **XPath axes you use?** parent, ancestor, following-sibling, preceding-sibling, child, descendant.
27. **Implicit vs explicit vs fluent wait?** Global for findElement / one condition for one element / explicit with a custom polling interval and ignored exceptions.
28. **Why avoid Thread.sleep?** It always waits the full time, so it's slow and still flaky.
29. **close() vs quit()?** Closes the current window / closes all windows and ends the session.
30. **How do you handle dropdowns?** The `Select` class for `<select>`; click-and-click for custom dropdowns.
31. **How do you handle frames?** `switchTo().frame(name|index|element)`, then `defaultContent()`.
32. **How do you handle multiple windows?** `getWindowHandles()`, loop, `switchTo().window(handle)`.
33. **How do you handle alerts?** `switchTo().alert()` → accept/dismiss/getText/sendKeys.
34. **Mouse hover / drag-drop / right click?** The `Actions` class + `.perform()`.
35. **When do you use JavaScriptExecutor?** Hidden or covered elements, scrolling, reading page values.
36. **StaleElementReferenceException?** The DOM changed. Find the element again, wait, or use PageFactory proxies.
37. **ElementClickInterceptedException?** Another element covers the target. Wait for the overlay to disappear, or scroll.
38. **How do you take a screenshot?** `((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE)`.
39. **How do you upload a file?** `sendKeys(absolutePath)` on `<input type=file>`.
40. **Headless mode?** `options.addArguments("--headless=new")`. Used in CI.
41. **Can Selenium automate captcha or OTP?** No. Disable it in the test environment, or read the OTP through an API or database.
42. **How do you find broken links?** Collect `href`s and send HTTP requests (HttpURLConnection/RestAssured); a code ≥ 400 means broken.

## TestNG
43. **Annotation order?** BeforeSuite → BeforeTest → BeforeClass → BeforeMethod → Test → AfterMethod → AfterClass → AfterTest → AfterSuite.
44. **Hard vs soft assert?** Stops at the first failure / collects failures and needs `assertAll()`.
45. **How do you run tests in parallel?** `parallel="methods|classes|tests"` + `thread-count`, with a ThreadLocal driver.
46. **DataProvider vs @Parameters?** Many data rows from code / single values from testng.xml.
47. **How do you re-run failed tests?** `IRetryAnalyzer`, or run `testng-failed.xml`.
48. **What are listeners?** Classes that react to events (`ITestListener.onTestFailure`) for screenshots and logs.
49. **What do priority and dependsOnMethods do?** Set execution order / skip a test when its dependency fails.

## Cucumber / BDD
50. **What is BDD?** Behaviour described in plain-English Gherkin that everyone can read.
51. **Gherkin keywords?** Feature, Background, Scenario, Scenario Outline, Examples, Given/When/Then/And/But.
52. **Scenario Outline vs DataTable?** Repeats the whole scenario per row / gives a table to one step.
53. **What is glue?** The packages where Cucumber looks for steps and hooks.
54. **What are hooks?** @Before/@After/@BeforeStep/@AfterStep: setup, teardown and screenshots.
55. **How do you run specific scenarios?** Tags: `-Dcucumber.filter.tags="@smoke and not @wip"`.
56. **What is dryRun?** It checks that every step has a definition without running anything.
57. **How do you share data between step classes?** Dependency injection (PicoContainer) with a context class.
58. **How do you re-run failed scenarios?** The `rerun:target/rerun.txt` plugin + a runner with `features="@target/rerun.txt"`.

## Framework & tools
59. **Explain your framework.** *(Use this answer.)* Maven + Java 17 + Selenium 4 + Cucumber 7 + TestNG. Page Object Model with a BasePage; a DriverFactory with ThreadLocal for parallel runs; ConfigReader for environment settings; hooks for setup/teardown and screenshots; JSON/Excel/properties for data; Log4j2 logging; Cucumber HTML + Allure reports; GitHub Actions running headless on every push; RestAssured for API tests.
60. **What is POM? Why use it?** One class per page holds its locators and actions. It's reusable and easy to maintain.
61. **PageFactory?** `@FindBy` + `initElements`, which creates lazy element proxies.
62. **Maven lifecycle?** validate, compile, test, package, verify, install, deploy.
63. **Maven vs TestNG?** Maven is a build tool (dependencies, running) / TestNG is a test framework (annotations, assertions).
64. **Dependency scope test?** Only available to `src/test`.
65. **How do you handle different environments?** Properties per environment + `-Denv=qa` or Maven profiles.
66. **How do you keep passwords safe?** Environment variables or CI secrets, never committed to git.
67. **What is CI/CD?** Automatic build and test on every change (GitHub Actions, Jenkins).
68. **Selenium Grid?** A hub plus nodes, used to run tests on many browsers and machines through `RemoteWebDriver`.

## Logical programs to practise (from your LogicalPrograms repo)
Reverse a string or number, palindrome, prime, Armstrong number, factorial, count characters with a HashMap, reverse each word, find duplicates in an array, second-largest number, swap two numbers without a third variable, Fibonacci, remove whitespace, count vowels.
