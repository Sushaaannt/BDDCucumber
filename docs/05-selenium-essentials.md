# 05 · Selenium essentials

Your **selenium** repo has examples for most commands (WebDriver, XPath, list boxes, Actions, pop-ups, frames, web tables, screenshots, scrolling).
This note fills the gaps and gives the "why" behind each one.

---

## 1. How Selenium works (architecture)

```
Your Java test ──(HTTP, W3C WebDriver protocol)──▶ chromedriver ──▶ Chrome browser
   driver.findElement(...)         JSON request              native browser control
```
- **Selenium 4** uses the **W3C** standard protocol, the same for every browser.
- **Selenium Manager** (4.6+) finds or downloads the correct driver for you automatically, so no `System.setProperty("webdriver.chrome.driver", ...)` is needed.
- `WebDriver` is an **interface**; `ChromeDriver`, `FirefoxDriver` and `EdgeDriver` implement it.

## 2. Browser options

```java
ChromeOptions o = new ChromeOptions();
o.addArguments("--headless=new");          // no visible window (CI servers)
o.addArguments("--window-size=1920,1080");
o.addArguments("--incognito");
o.addArguments("--disable-notifications");
o.setAcceptInsecureCerts(true);            // allow bad SSL certificates
o.setPageLoadStrategy(PageLoadStrategy.EAGER); // don't wait for every image
WebDriver driver = new ChromeDriver(o);
```
See the full example in `framework/driver/DriverFactory.java`.

## 3. Locators: priority order

1. `id`: fastest, unique ✅
2. `name`
3. **CSS selector**: fast and readable
4. **XPath**: most powerful (it can use text and walk up to parents)
5. `className`, `tagName`, `linkText`, `partialLinkText`

### CSS selector cheat sheet
| Want | CSS |
|---|---|
| by id | `#login-button` |
| by class | `.inventory_item` |
| tag + attribute | `input[name='user-name']` |
| attribute contains | `a[href*='saucelabs']` |
| starts with / ends with | `[id^='add-to']` / `[id$='backpack']` |
| child / descendant | `div.cart > span` / `div.cart span` |
| nth child | `ul li:nth-child(2)` |
| multiple classes | `.btn.btn_primary` |

### XPath cheat sheet
| Want | XPath |
|---|---|
| by attribute | `//input[@id='password']` |
| exact text | `//button[text()='Login']` |
| contains text | `//h3[contains(text(),'sadface')]` |
| contains attribute | `//a[contains(@href,'cart')]` |
| starts-with | `//input[starts-with(@id,'user')]` |
| AND / OR | `//input[@type='text' and @name='q']` |
| parent | `//span[@class='title']/..` |
| ancestor | `//div[text()='Backpack']/ancestor::div[@class='inventory_item']` |
| following-sibling | `//label[text()='Email']/following-sibling::input` |
| index | `(//button[text()='Add to cart'])[2]` |

**Absolute** XPath (`/html/body/div[2]/...`) breaks the moment the page layout changes. Always prefer **relative** XPath (`//...`).

**Dynamic locator** (used in `ProductsPage.addToCart`):
```java
By add = By.xpath("//div[text()='" + productName + "']/ancestor::div[@class='inventory_item']//button");
```

## 4. findElement vs findElements

| | findElement | findElements |
|---|---|---|
| Returns | one WebElement | `List<WebElement>` |
| Not found | throws `NoSuchElementException` | returns an **empty list** |
| Use for | element must exist | checking if something exists |

```java
boolean present = !driver.findElements(By.id("popup")).isEmpty();
```

## 5. Waits (short version)

Full theory is in [Synchronization Or Waits In Selenium.md](../src/test/java/javaDoc/allCommonMethodsForPractice/Synchronization%20Or%20Waits%20In%20Selenium.md).

```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result")));
wait.until(ExpectedConditions.elementToBeClickable(button)).click();
wait.until(ExpectedConditions.textToBePresentInElement(msg, "Success"));
wait.until(ExpectedConditions.urlContains("inventory"));
wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("spinner")));
wait.until(ExpectedConditions.numberOfWindowsToBe(2));
wait.until(ExpectedConditions.alertIsPresent());
wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("frameName"));
```
**Rules**
- ✅ Use explicit waits.
- ❌ Don't mix implicit and explicit waits (unpredictable timeouts).
- ❌ Avoid `Thread.sleep()`: it's always slow and still flaky.

## 6. WebElement methods
```java
e.click(); e.sendKeys("text"); e.clear(); e.submit();
e.getText(); e.getAttribute("value"); e.getCssValue("color"); e.getTagName();
e.isDisplayed(); e.isEnabled(); e.isSelected();
e.getRect(); e.getSize(); e.getLocation();
e.findElement(By.tagName("span"));       // search INSIDE this element
```

## 7. Dropdowns: the Select class (only works for `<select>` tags)
```java
Select s = new Select(driver.findElement(By.cssSelector("[data-test='product-sort-container']")));
s.selectByVisibleText("Price (low to high)");
s.selectByValue("lohi");
s.selectByIndex(2);
s.getFirstSelectedOption().getText();
s.getOptions();          // all options
s.isMultiple();
```
For custom (div-based) dropdowns: click to open, then click the option (your `HandlingOfCustomizedListbox` examples).

## 8. Actions class: mouse and keyboard
```java
Actions a = new Actions(driver);
a.moveToElement(menu).perform();                 // hover
a.contextClick(element).perform();               // right click
a.doubleClick(element).perform();
a.dragAndDrop(source, target).perform();
a.keyDown(Keys.CONTROL).click(link).keyUp(Keys.CONTROL).perform(); // ctrl+click
a.sendKeys(Keys.ENTER).perform();
a.scrollToElement(footer).perform();             // Selenium 4
```
Always end the chain with `.perform()`.

## 9. JavaScriptExecutor: when normal methods fail
```java
JavascriptExecutor js = (JavascriptExecutor) driver;
js.executeScript("arguments[0].click();", element);              // click hidden/covered element
js.executeScript("arguments[0].scrollIntoView(true);", element);
js.executeScript("window.scrollBy(0, 500)");
js.executeScript("arguments[0].value='hello';", input);          // set value directly
String title = (String) js.executeScript("return document.title;");
js.executeScript("arguments[0].style.border='3px solid red'", element); // highlight
```
⚠️ A JS click skips real user behaviour, so it can hide real bugs. Use it as a last option.

## 10. Frames, windows, alerts

```java
// Frames
driver.switchTo().frame("frameName");       // by name/id
driver.switchTo().frame(0);                 // by index
driver.switchTo().frame(frameElement);      // by WebElement
driver.switchTo().parentFrame();            // one level up
driver.switchTo().defaultContent();         // back to main page

// Windows / tabs
String parent = driver.getWindowHandle();
for (String h : driver.getWindowHandles()) {
    if (!h.equals(parent)) driver.switchTo().window(h);
}
driver.close();                              // close current tab
driver.switchTo().window(parent);
driver.switchTo().newWindow(WindowType.TAB); // Selenium 4: open new tab

// Alerts (JS pop-ups)
Alert alert = wait.until(ExpectedConditions.alertIsPresent());
alert.getText(); alert.accept(); alert.dismiss(); alert.sendKeys("text");
```
`close()` closes the current window; `quit()` closes every window **and** ends the driver session.

## 11. Screenshots
```java
File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
FileHandler.copy(src, new File("screenshots/login.png"));

byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES); // for reports
File elementShot = element.getScreenshotAs(OutputType.FILE);                // Selenium 4: one element
```

## 12. File upload & download
```java
// Upload: send the file path to the <input type="file">, never click it
driver.findElement(By.id("file-upload")).sendKeys(new File("src/test/resources/cv.pdf").getAbsolutePath());

// Download folder (Chrome)
Map<String, Object> prefs = new HashMap<>();
prefs.put("download.default_directory", System.getProperty("user.dir") + "/downloads");
options.setExperimentalOption("prefs", prefs);
```

## 13. Web tables
```java
List<WebElement> rows = driver.findElements(By.xpath("//table[@id='t']/tbody/tr"));
for (WebElement row : rows) {
    List<WebElement> cells = row.findElements(By.tagName("td"));
    System.out.println(cells.get(0).getText() + " | " + cells.get(1).getText());
}
// one cell: row 2, column 3
driver.findElement(By.xpath("//table[@id='t']/tbody/tr[2]/td[3]")).getText();
```

## 14. Selenium 4 extras
```java
// Relative locators
driver.findElement(RelativeLocator.with(By.tagName("input")).below(By.id("user-name")));
// Shadow DOM
SearchContext shadow = driver.findElement(By.cssSelector("my-app")).getShadowRoot();
shadow.findElement(By.cssSelector("button"));
```

## 15. Common exceptions and their fixes

| Exception | Cause | Fix |
|---|---|---|
| NoSuchElementException | wrong locator, or page not loaded yet | check locator; explicit wait |
| TimeoutException | wait condition never became true | longer wait / correct condition |
| StaleElementReferenceException | page re-rendered; old element reference is dead | find the element again |
| ElementClickInterceptedException | another element covers it (loader, banner) | wait for invisibility of the overlay; scroll |
| ElementNotInteractableException | element is hidden/disabled | wait for visible/clickable |
| NoSuchFrameException / NoSuchWindowException | wrong frame/window | check name/handle; wait |
| NoAlertPresentException | no alert open | `alertIsPresent()` wait |
| SessionNotCreatedException | browser/driver version mismatch | let Selenium Manager handle it |

## ✍️ Practice (on https://the-internet.herokuapp.com)
1. `/javascript_alerts`: accept, dismiss and type into each alert.
2. `/windows`: open the new window, read its heading, come back.
3. `/iframe`: type text inside the editor frame.
4. `/upload`: upload a file and verify the uploaded name.
5. `/dynamic_loading/1`: click Start, then wait for "Hello World!" without Thread.sleep.
