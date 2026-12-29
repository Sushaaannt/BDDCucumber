package framework.pages;

import framework.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for https://www.saucedemo.com/ (a free practice site).
 * Rule: locators + actions of ONE page live in ONE class.
 * Step definitions never use driver.findElement directly.
 */
public class LoginPage extends BasePage {

    @FindBy(id = "user-name")
    private WebElement usernameBox;

    @FindBy(id = "password")
    private WebElement passwordBox;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "h3[data-test='error']")
    private WebElement errorMessage;

    public LoginPage(WebDriver driver) {
        super(driver);   // BasePage constructor sets up wait + PageFactory
    }

    public LoginPage open() {
        driver.get(ConfigReader.get("baseUrl"));
        return this;     // returning the page allows chaining: open().loginAs(...)
    }

    public void loginAs(String username, String password) {
        type(usernameBox, username);
        type(passwordBox, password);
        click(loginButton);
    }

    public String getErrorMessage() {
        return textOf(errorMessage);
    }
}
