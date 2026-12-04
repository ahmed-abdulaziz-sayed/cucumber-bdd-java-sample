package demo;

import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = "demo.steps",
        tags = "not @wip",
        plugin = {"pretty", "html:target/cucumber-report.html", "json:target/cucumber.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"})
public class RegressionRunner extends AbstractRunner {
}
