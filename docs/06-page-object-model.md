# 06 · Page Object Model & design patterns

## 1. The problem
```java
// test 1
driver.findElement(By.id("user-name")).sendKeys("a");
// test 2
driver.findElement(By.id("user-name")).sendKeys("b");
// ... 50 more tests
```
If the developer renames `user-name` to `username`, you have to fix 50 places.

## 2. The solution: Page Object Model (POM)
**One class per page.** The class holds:
- the page's **locators** (private)
- the page's **actions** as methods (public)

Tests never touch locators. When the page changes, you fix **one** class.

```
Test / Step definitions  ──▶  Page Objects  ──▶  WebDriver
 (WHAT to test)               (HOW to do it)
```

## 3. POM with PageFactory (this repo: `LoginPage.java`)
```java
public class LoginPage extends BasePage {

    @FindBy(id = "user-name")          private WebElement usernameBox;
    @FindBy(id = "password")           private WebElement passwordBox;
    @FindBy(id = "login-button")       private WebElement loginButton;
    @FindBy(css = "h3[data-test='error']") private WebElement errorMessage;

    public LoginPage(WebDriver driver) { super(driver); }

    public void loginAs(String user, String pass) {
        type(usernameBox, user);
        type(passwordBox, pass);
        click(loginButton);
    }
    public String getErrorMessage() { return textOf(errorMessage); }
}
```
- `@FindBy` declares a locator. Other forms: `@FindBy(xpath = "...")`, `@FindBy(how = How.CSS, using = "...")`
- `@FindBys` = AND (nested); `@FindAll` = OR
- `PageFactory.initElements(driver, this)` creates **lazy proxies**: the element is only searched for when you use it. Every use searches again, which reduces stale-element errors.
- `List<WebElement>` with `@FindBy` returns an empty list instead of throwing.

### POM without PageFactory (also fine, and often preferred today)
```java
private final By username = By.id("user-name");
public void enterUser(String u) { driver.findElement(username).sendKeys(u); }
```

## 4. BasePage: inheritance in practice
All pages need the same things: the driver, a wait, and safe click/type. Write them once:
```java
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }
    protected void click(WebElement e) { wait.until(ExpectedConditions.elementToBeClickable(e)).click(); }
}
```
OOP concepts used here:
- **Encapsulation**: private locators, public methods
- **Inheritance**: `LoginPage extends BasePage`
- **Abstraction**: steps call `loginAs()` without knowing the locators
- **Polymorphism**: `WebDriver driver = new ChromeDriver()` / `new FirefoxDriver()`

## 5. Fluent pages (method chaining)
Return a page object so calls can chain:
```java
public LoginPage open() { driver.get(url); return this; }
public ProductsPage loginAs(String u, String p) { ...; return new ProductsPage(driver); }

// usage
new LoginPage(driver).open().loginAs("standard_user", "secret_sauce").addToCart("Backpack");
```

## 6. Rules for good page objects
1. No assertions inside page classes. They return data, and the test or step asserts.
2. Name methods after user actions (`loginAs`, `addToCart`), not after clicks (`clickButton3`).
3. Name classes after the page (`LoginPage`, not `class03`).
4. Never call `Thread.sleep` in a page. Use the waits in `BasePage`.
5. Put waits **inside** the page methods so every caller gets them for free.

---

## 7. Design patterns used in frameworks

### Singleton: exactly ONE object
```java
public class JsonHandler {
    private static JsonHandler instance;
    private JsonHandler() {}                         // nobody else can call `new`
    public static JsonHandler getInstance() {
        if (instance == null) instance = new JsonHandler();
        return instance;
    }
}
```
Your `JsonHandler`, `TestdataHandler` and `GenericSteps` use this. ⚠️ A simple singleton is **not thread-safe**. For parallel runs, use ThreadLocal or DI instead.

### Factory: one method decides which object to create
```java
public static WebDriver create(String browser) {
    switch (browser) {
        case "firefox": return new FirefoxDriver();
        case "edge":    return new EdgeDriver();
        default:        return new ChromeDriver();
    }
}
```
→ `DriverFactory.initDriver()`

### ThreadLocal: one copy per thread
```java
private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
DRIVER.set(new ChromeDriver());   // thread A's browser
DRIVER.get();                     // thread A gets ITS browser, thread B gets ITS own
DRIVER.remove();                  // cleanup
```

### Builder: build complex objects step by step
Your `apiAutomation/builders/CreatePetRequestBuilder` does this:
```java
CreatePetRequest pet = new CreatePetRequestBuilder().withName("Tommy").withStatus("available").build();
```

### Dependency Injection: objects are given, not created
Cucumber PicoContainer passes `TestContext` into each step class constructor (note 07).

## ✍️ Practice
1. Create `CartPage` (items list, Checkout button) and `CheckoutPage` (first/last name, zip, Continue).
2. Make `ProductsPage.openCart()` return `new CartPage(driver)`.
3. Rewrite the **Maven** repo's `class03/04/05` names as `LoginPage`, `PinPage`, `HomePage`.
