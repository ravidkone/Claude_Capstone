package com.orangehrm.stepdefinitions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.orangehrm.config.ConfigReader;
import com.orangehrm.driver.DriverManager;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Step bindings for login.feature. No Selenium calls: all interaction goes through the page layer (AD-001, AD-013). */
public class LoginSteps {

    private Scenario scenario;

    @Before
    public void captureScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    private LoginPage loginPage() {
        return new LoginPage(DriverManager.getDriver());
    }

    private DashboardPage dashboardPage() {
        return new DashboardPage(DriverManager.getDriver());
    }

    @Given("the OrangeHRM login page is displayed")
    public void theLoginPageIsDisplayed() {
        loginPage().open();
    }

    // FR-001 / AC-001: credentials come from ConfigReader and are never logged (AD-009).
    @When("the user enters the configured valid credentials")
    public void theUserEntersTheConfiguredValidCredentials() {
        ConfigReader config = ConfigReader.getInstance();
        LoginPage page = loginPage();
        page.enterUsername(config.getValidUsername());
        page.enterPassword(config.getValidPassword());
    }

    // FR-005 / AC-005: invalid values are feature-file test data (AD-009).
    @When("the user enters username {string} and password {string}")
    public void theUserEntersUsernameAndPassword(String username, String password) {
        LoginPage page = loginPage();
        page.enterUsername(username);
        page.enterPassword(password);
    }

    @When("the user enters only the username {string}")
    public void theUserEntersOnlyTheUsername(String username) {
        loginPage().enterUsername(username);
    }

    @When("the user enters only the password {string}")
    public void theUserEntersOnlyThePassword(String password) {
        loginPage().enterPassword(password);
    }

    @When("the user clicks the Login button")
    public void theUserClicksTheLoginButton() {
        loginPage().clickLogin();
    }

    @When("the user presses the Enter key")
    public void theUserPressesTheEnterKey() {
        loginPage().submitWithEnterKey();
    }

    // FR-004 / AC-004 / AD-012: best-effort; the outcome is logged and never asserted.
    @When("the authentication loading indicator outcome is recorded")
    public void theAuthenticationIndicatorOutcomeIsRecorded() {
        scenario.log("FR-004 authentication loading indicator: " + loginPage().observeAuthenticationIndicator());
    }

    @Then("the Dashboard page is displayed")
    public void theDashboardPageIsDisplayed() {
        DashboardPage page = dashboardPage();
        assertTrue("Expected the URL to end with /dashboard/index (FR-001 / AC-001) but was " + page.currentUrl(),
                page.isDashboardUrlDisplayed());
    }

    // NFR-002 / AC-008: the page after submit must be served over https unless the override is set.
    @Then("the page after submit is served over https")
    public void thePageAfterSubmitIsServedOverHttps() {
        assertTrue("NFR-002 / AC-008: page after submit is not https: " + loginPage().currentUrl(),
                loginPage().isHttpsRequirementMet());
    }

    @Then("the user stays on the login page")
    public void theUserStaysOnTheLoginPage() {
        assertTrue("Expected to remain on the login page (FR-005 / AC-005) but was " + loginPage().currentUrl(),
                loginPage().isLoginPageDisplayed());
    }

    @Then("the error message {string} is displayed")
    public void theErrorMessageIsDisplayed(String expected) {
        assertEquals(expected, loginPage().getInvalidCredentialsMessage());
    }

    @Then("{string} is displayed under the Username field")
    public void requiredIsDisplayedUnderUsername(String expected) {
        assertEquals(expected, loginPage().getUsernameRequiredMessage());
    }

    @Then("{string} is displayed under the Password field")
    public void requiredIsDisplayedUnderPassword(String expected) {
        assertEquals(expected, loginPage().getPasswordRequiredMessage());
    }

    @Then("no {string} message is displayed under the Username field")
    public void noMessageUnderUsername(String message) {
        assertTrue("Unexpected '" + message + "' under Username (FR-006 / AC-006)",
                loginPage().isUsernameRequiredMessageAbsent());
    }

    @Then("no {string} message is displayed under the Password field")
    public void noMessageUnderPassword(String message) {
        assertTrue("Unexpected '" + message + "' under Password (FR-006 / AC-006)",
                loginPage().isPasswordRequiredMessageAbsent());
    }

    // FR-003 / AC-003 / AD-010
    @Then("the Password field masks the entered characters")
    public void thePasswordFieldMasksTheEnteredCharacters() {
        assertEquals("password", loginPage().getPasswordInputType());
    }

    // FR-002 / AC-002: presence and visibility only (DR-004, DR-005).
    @Then("the login page shows the logo, Username and Password fields with placeholders, the Login button, "
            + "the Forgot your password link, and the footer with copyright and social links")
    public void theLoginPageShowsItsCoreElements() {
        LoginPage page = loginPage();
        assertTrue("logo", page.isBrandingLogoDisplayed());
        assertTrue("Username input", page.isUsernameInputDisplayed());
        assertTrue("Username placeholder", page.hasUsernamePlaceholder());
        assertTrue("Password input", page.isPasswordInputDisplayed());
        assertTrue("Password placeholder", page.hasPasswordPlaceholder());
        assertTrue("Login button", page.isLoginButtonDisplayed());
        assertTrue("Forgot your password? link", page.isForgotPasswordLinkDisplayed());
        assertTrue("footer copyright", page.isFooterCopyrightDisplayed());
        assertTrue("social link", page.isAnySocialLinkDisplayed());
    }
}
