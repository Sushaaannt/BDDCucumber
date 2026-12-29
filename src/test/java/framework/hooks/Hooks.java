package framework.hooks;

import framework.driver.DriverFactory;
import framework.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Hooks run around every scenario - like @BeforeMethod/@AfterMethod in TestNG.
 * order: lower number runs first for @Before, last for @After.
 */
public class Hooks {

    private static final Logger LOG = LogManager.getLogger(Hooks.class);

    @Before(order = 0)
    public void startBrowser(Scenario scenario) {
        LOG.info("===== START: {} {}", scenario.getName(), scenario.getSourceTagNames());
        DriverFactory.initDriver();
    }

    @AfterStep
    public void screenshotOnFailedStep(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.attach(ScreenshotUtils.takeScreenshot(), "image/png", "failed-step");
        }
    }

    @After(order = 0)
    public void closeBrowser(Scenario scenario) {
        LOG.info("===== END: {} -> {}", scenario.getName(), scenario.getStatus());
        DriverFactory.quitDriver();
    }
}
