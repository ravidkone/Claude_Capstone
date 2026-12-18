package com.orangehrm.runner;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/** TASK-007 / AD-003. Filter by tag with -Dcucumber.filter.tags="@TS_LOG_001". Reports: DR-009 (Proposed). */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.orangehrm.stepdefinitions", "com.orangehrm.hooks"},
        plugin = {
                "pretty",
                "json:target/cucumber-reports/cucumber.json",
                "html:target/cucumber-reports/cucumber.html"
        })
public class TestRunner {
}
