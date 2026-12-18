package com.orangehrm.pages;

import org.openqa.selenium.WebDriver;

/** TASK-009 / AD-013: FR-001 post-login URL verification. Only the suffix is asserted (prefix Not Found). */
public class DashboardPage extends BasePage {

    private static final String DASHBOARD_URL_SUFFIX = "/dashboard/index";

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    /** FR-001 / AC-001: waits for the URL to end in /dashboard/index. */
    public boolean isDashboardUrlDisplayed() {
        return waitForUrlEndingWith(DASHBOARD_URL_SUFFIX);
    }
}
