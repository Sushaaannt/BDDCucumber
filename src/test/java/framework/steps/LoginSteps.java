package framework.steps;

import framework.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions = glue between plain-English Gherkin and Java.
 * Keep them THIN: no locators here, only calls to page objects + assertions.
 */
public class LoginSteps {

    private final TestContext context;

    // PicoContainer sees this constructor and injects the scenario's TestContext
    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is on the login page")
    public void theUserIsOnTheLoginPage() {
        context.loginPage().open();
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsIn(String username, String password) {
        context.loginPage().loginAs(username, password);
    }

    @Then("the error message {string} is shown")
    public void theErrorMessageIsShown(String expected) {
        Assert.assertEquals(context.loginPage().getErrorMessage(), expected);
    }
}
