package org.example.Runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions
        (
                features = "src/main/resources/features",
                glue = {"org.example.StepDefinition"},
                plugin = {"pretty",
                        "io.qameta.allure.cucumber8jvm.AllureCucumber8Jvm",
                        "html:target/cucumber.html",
                        "json:target/cucumber.json",
                        "junit:target/cukes.xml",
                        "rerun:target/rerun.txt"}
        )

public class TestRunner extends AbstractTestNGCucumberTests {
}
