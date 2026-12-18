package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** TASK-005 / AD-005 / AD-013: explicit-wait helpers and URL checks. No implicit wait is used. */
public abstract class BasePage {

    /** Short poll window for "not displayed" checks so they do not pay the full explicit wait. */
    private static final Duration ABSENCE_CHECK_WINDOW = Duration.ofSeconds(2);

    protected final WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInstance().getExplicitWaitSeconds()));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForTextPresent(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /** True if at least one element for the locator becomes visible within the explicit wait. */
    protected boolean isDisplayed(By locator) {
        try {
            waitForVisible(locator);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Fast absence check: polls only for {@link #ABSENCE_CHECK_WINDOW}. */
    protected boolean isNotDisplayed(By locator) {
        try {
            if (driver.findElements(locator).stream().noneMatch(WebElement::isDisplayed)) {
                return true;
            }
            new WebDriverWait(driver, ABSENCE_CHECK_WINDOW).until(
                    ExpectedConditions.invisibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        } catch (StaleElementReferenceException e) {
            // The element was removed between lookup and check, which means it is no longer displayed.
            return true;
        }
    }

    protected boolean waitForUrlEndingWith(String suffix) {
        try {
            return wait.until(d -> urlEndsWith(suffix));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // AD-013: URL helpers live in the page layer; LoginSteps only calls them.
    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean urlEndsWith(String suffix) {
        String path = pathOf(currentUrl());
        return path != null && path.endsWith(suffix);
    }

    /** NFR-002 / AC-008: true only when the current page URL scheme is exactly https. */
    public boolean isOnHttps() {
        return hasHttpsScheme(currentUrl());
    }

    /** NFR-002 / AC-008: https required after submit unless allow.insecure.base.url=true. */
    public boolean isHttpsRequirementMet() {
        return satisfiesHttpsRequirement(currentUrl(), ConfigReader.getInstance().isInsecureBaseUrlAllowed());
    }

    /** Decision seam for AC-008, unit-testable without a browser. */
    public static boolean satisfiesHttpsRequirement(String url, boolean insecureOverrideEnabled) {
        return insecureOverrideEnabled || hasHttpsScheme(url);
    }

    /** Pure scheme check, exposed as a seam so the AC-008 decision logic is unit-testable without a browser. */
    public static boolean hasHttpsScheme(String url) {
        try {
            return "https".equals(new URI(url).getScheme());
        } catch (URISyntaxException | NullPointerException e) {
            return false;
        }
    }

    private static String pathOf(String url) {
        try {
            return new URI(url).getPath();
        } catch (URISyntaxException | NullPointerException e) {
            return null;
        }
    }
}
