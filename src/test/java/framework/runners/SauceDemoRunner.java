package framework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestNG runner for the saucedemo features.
 *
 * Run all:          mvn test
 * Run by tag:       mvn test -Dcucumber.filter.tags="@smoke"
 * Watch browser:    mvn test -Dheadless=false
 */
@CucumberOptions(
        features = "src/test/resources/features/saucedemo",
        glue = {"framework.steps", "framework.hooks"},
        tags = "not @wip",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/report.html",
                "json:target/cucumber-reports/report.json",
                "rerun:target/rerun.txt",          // list of failed scenarios
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true
)
public class SauceDemoRunner extends AbstractTestNGCucumberTests {

    /** parallel = true -> scenarios run at the same time (thread count in testng.xml). */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
