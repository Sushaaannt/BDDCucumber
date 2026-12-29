package framework.context;

import framework.driver.DriverFactory;
import framework.pages.LoginPage;
import framework.pages.ProductsPage;

/**
 * Shared state for ONE scenario.
 *
 * cucumber-picocontainer creates a new TestContext for every scenario and
 * passes the SAME object to every step class that asks for it in its
 * constructor (Dependency Injection). So LoginSteps and ProductSteps can
 * share pages/data without static variables.
 */
public class TestContext {

    private LoginPage loginPage;
    private ProductsPage productsPage;

    public LoginPage loginPage() {
        if (loginPage == null) loginPage = new LoginPage(DriverFactory.getDriver());
        return loginPage;
    }

    public ProductsPage productsPage() {
        if (productsPage == null) productsPage = new ProductsPage(DriverFactory.getDriver());
        return productsPage;
    }
}
