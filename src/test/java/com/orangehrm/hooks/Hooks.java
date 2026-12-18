package com.orangehrm.hooks;

import com.orangehrm.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** TASK-006 / AD-006 / AD-008: per-scenario driver lifecycle and failure screenshot. */
public class Hooks {

    @Before
    public void setUp() {
        DriverManager.createDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        finish(scenario.isFailed(), scenario.getName(), DriverManager.hasDriver() ? DriverManager.getDriver() : null,
                new ScenarioReport() {
                    @Override
                    public void attach(byte[] data, String mediaType, String name) {
                        scenario.attach(data, mediaType, name);
                    }

                    @Override
                    public void log(String message) {
                        scenario.log(message);
                    }
                }, DriverManager::quitDriver);
    }

    /** Narrow view of Scenario so the failure path is unit-testable without a Cucumber runtime (TASK-006). */
    interface ScenarioReport {
        void attach(byte[] data, String mediaType, String name);

        void log(String message);
    }

    /** Screenshot only on failure (the password field is masked on the login page); the driver is always quit. */
    static void finish(boolean failed, String scenarioName, WebDriver driver, ScenarioReport report, Runnable quit) {
        try {
            if (failed && driver != null) {
                byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                report.attach(png, "image/png", "failure-" + scenarioName);
            }
        } catch (RuntimeException e) {
            report.log("Failure screenshot could not be captured: " + e.getClass().getSimpleName());
        } finally {
            quit.run();
        }
    }
}
