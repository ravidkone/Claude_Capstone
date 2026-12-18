package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

/** Login page object (TASK-008, TASK-010, TASK-017, TASK-019). All login-page locators live here only. */
public class LoginPage extends BasePage {

    private static final String LOGIN_URL_SUFFIX = "/auth/login";

    // Locators confirmed against the live login DOM on 2026-12-18.
    private static final By USERNAME_INPUT = By.name("username");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_ALERT_TEXT = By.cssSelector(".oxd-alert-content-text");
    private static final By FORGOT_PASSWORD_LINK = By.cssSelector(".orangehrm-login-forgot-header");
    private static final By BRANDING_LOGO = By.cssSelector(".orangehrm-login-branding img");
    private static final By FOOTER_COPYRIGHT = By.cssSelector(".orangehrm-login-footer .orangehrm-copyright");
    private static final By SOCIAL_LINKS = By.cssSelector(".orangehrm-login-footer-sm a");

    /**
     * FR-004 / AD-012: authentication loading-indicator locator. Not Found: on 2026-12-18 the live DOM was
     * inspected at the confirmed base.url during valid and invalid submits. The login form is a full-page POST
     * with redirect and no spinner exists on the login page during the request. The only spinner seen
     * (.oxd-loading-spinner, class orangehrm-dashboard-widget-loader) belongs to dashboard widgets after the
     * redirect, so it is not an authentication-request indicator and is deliberately not used. Not from requirements.
     */
    private static final Optional<By> AUTHENTICATION_INDICATOR = Optional.empty();

    public static final String INDICATOR_NOT_OBSERVED_LOCATOR_NOT_FOUND = "not observed (locator Not Found)";
    public static final String INDICATOR_OBSERVED = "observed";
    public static final String INDICATOR_NOT_OBSERVED = "not observed";

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the confirmed base.url. getBaseUrl() fails closed first (NFR-002 / AC-007), so no navigation
     * happens for a non-https URL. TASK-017 (DR-007, Proposed): fail fast with a clear message when unreachable.
     */
    public void open() {
        String baseUrl = ConfigReader.getInstance().getBaseUrl();
        try {
            driver.get(baseUrl);
        } catch (WebDriverException e) {
            throw new IllegalStateException("Login page could not be loaded within page.load.timeout: " + baseUrl, e);
        }
        waitForVisible(USERNAME_INPUT);
    }

    public void enterUsername(String username) {
        WebElement field = waitForVisible(USERNAME_INPUT);
        field.clear();
        field.sendKeys(username);
    }

    public void enterPassword(String password) {
        WebElement field = waitForVisible(PASSWORD_INPUT);
        field.clear();
        field.sendKeys(password);
    }

    public void clickLogin() {
        waitForClickable(LOGIN_BUTTON).click();
    }

    public void submitWithEnterKey() {
        waitForVisible(PASSWORD_INPUT).sendKeys(Keys.ENTER);
    }

    /** FR-005 / AC-005: waits for the error alert and returns its text, or null if none appears. */
    public String getInvalidCredentialsMessage() {
        return isDisplayed(ERROR_ALERT_TEXT) ? driver.findElement(ERROR_ALERT_TEXT).getText().trim() : null;
    }

    /** FR-005 / AC-005: still on the login page after submit. */
    public boolean isLoginPageDisplayed() {
        return waitForUrlEndingWith(LOGIN_URL_SUFFIX);
    }

    /** FR-006 / AC-006: waits for the "Required" message under the field. Null if none appears. */
    public String getUsernameRequiredMessage() {
        return requiredMessageFor("username");
    }

    public String getPasswordRequiredMessage() {
        return requiredMessageFor("password");
    }

    public boolean isUsernameRequiredMessageAbsent() {
        return isNotDisplayed(requiredMessageLocator("username"));
    }

    public boolean isPasswordRequiredMessageAbsent() {
        return isNotDisplayed(requiredMessageLocator("password"));
    }

    private String requiredMessageFor(String inputName) {
        By locator = requiredMessageLocator(inputName);
        return isDisplayed(locator) ? driver.findElement(locator).getText().trim() : null;
    }

    private static By requiredMessageLocator(String inputName) {
        return By.xpath("//input[@name='" + inputName + "']/ancestor::div[contains(@class,'oxd-input-group')][1]"
                + "//span[contains(@class,'oxd-input-field-error-message')]");
    }

    // FR-002 / AC-002 (TASK-010): presence and visibility only. DR-005 (Proposed): no target/asset checks.
    public boolean isBrandingLogoDisplayed() {
        return isDisplayed(BRANDING_LOGO);
    }

    public boolean isUsernameInputDisplayed() {
        return isDisplayed(USERNAME_INPUT);
    }

    public boolean isPasswordInputDisplayed() {
        return isDisplayed(PASSWORD_INPUT);
    }

    /** DR-004 (Proposed): only checks that a placeholder exists; exact "Username" text is not asserted. */
    public boolean hasUsernamePlaceholder() {
        return hasNonEmptyAttribute(waitForVisible(USERNAME_INPUT), "placeholder");
    }

    public boolean hasPasswordPlaceholder() {
        return hasNonEmptyAttribute(waitForVisible(PASSWORD_INPUT), "placeholder");
    }

    public boolean isLoginButtonDisplayed() {
        return isDisplayed(LOGIN_BUTTON);
    }

    public boolean isForgotPasswordLinkDisplayed() {
        return isDisplayed(FORGOT_PASSWORD_LINK);
    }

    public boolean isFooterCopyrightDisplayed() {
        return isDisplayed(FOOTER_COPYRIGHT) && hasNonEmptyText(driver.findElement(FOOTER_COPYRIGHT));
    }

    public boolean isAnySocialLinkDisplayed() {
        return isDisplayed(SOCIAL_LINKS);
    }

    /** FR-003 / AC-003 / AD-010: the Password input type attribute. */
    public String getPasswordInputType() {
        return waitForVisible(PASSWORD_INPUT).getAttribute("type");
    }

    /**
     * FR-004 / AC-004 / AD-012: best-effort, never throws and never fails a scenario. Reports
     * "observed", "not observed", or "not observed (locator Not Found)" when no indicator locator is known.
     */
    public String observeAuthenticationIndicator() {
        if (AUTHENTICATION_INDICATOR.isEmpty()) {
            return INDICATOR_NOT_OBSERVED_LOCATOR_NOT_FOUND;
        }
        try {
            boolean shown = driver.findElements(AUTHENTICATION_INDICATOR.get()).stream()
                    .anyMatch(WebElement::isDisplayed);
            return shown ? INDICATOR_OBSERVED : INDICATOR_NOT_OBSERVED;
        } catch (RuntimeException e) {
            return INDICATOR_NOT_OBSERVED;
        }
    }

    private static boolean hasNonEmptyAttribute(WebElement element, String attribute) {
        String value = element.getAttribute(attribute);
        return value != null && !value.trim().isEmpty();
    }

    private static boolean hasNonEmptyText(WebElement element) {
        return !element.getText().trim().isEmpty();
    }
}
