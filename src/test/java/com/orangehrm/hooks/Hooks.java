package com.orangehrm.hooks;

import com.orangehrm.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/** TASK-006 / AD-006 / AD-008: per-scenario driver lifecycle and failure screenshot. */
public class Hooks {

    @Before
    public void setUp() {
        DriverManager.createDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            // Screenshots are only taken on failure; the password field is masked on the login page.
            if (scenario.isFailed() && DriverManager.hasDriver()) {
                byte[] png = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "failure-" + scenario.getName());
            }
        } catch (RuntimeException e) {
            scenario.log("Failure screenshot could not be captured: " + e.getClass().getSimpleName());
        } finally {
            DriverManager.quitDriver();
        }
    }
}
