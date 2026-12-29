package framework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * Re-runs ONLY the scenarios that failed last time (read from target/rerun.txt).
 * Use:  mvn test -DsuiteXmlFile=testng-rerun.xml
 */
@CucumberOptions(
        features = "@target/rerun.txt",
        glue = {"framework.steps", "framework.hooks"},
        plugin = {"pretty", "html:target/cucumber-reports/rerun-report.html"},
        monochrome = true
)
public class FailedRerunRunner extends AbstractTestNGCucumberTests {
}
