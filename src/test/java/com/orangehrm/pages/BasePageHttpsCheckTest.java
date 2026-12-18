package com.orangehrm.pages;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** NFR-002 / AC-008: decision logic of the post-submit scheme check, with no browser or network. */
public class BasePageHttpsCheckTest {

    private static final String HTTPS_URL = "https://opensource-demo.orangehrmlive.com/web/index.php/dashboard/index";
    private static final String HTTP_URL = "http://opensource-demo.orangehrmlive.com/web/index.php/dashboard/index";

    @Test
    public void httpsUrlPassesWithoutOverride() {
        assertTrue(BasePage.satisfiesHttpsRequirement(HTTPS_URL, false));
    }

    @Test
    public void httpUrlFailsWithoutOverride() {
        assertFalse(BasePage.satisfiesHttpsRequirement(HTTP_URL, false));
    }

    @Test
    public void httpUrlIsSkippedWithOverride() {
        assertTrue(BasePage.satisfiesHttpsRequirement(HTTP_URL, true));
    }

    @Test
    public void malformedOrNullUrlFailsWithoutOverride() {
        assertFalse(BasePage.satisfiesHttpsRequirement("not a url", false));
        assertFalse(BasePage.satisfiesHttpsRequirement(null, false));
    }

    @Test
    public void lookalikeSchemeIsNotHttps() {
        assertFalse(BasePage.hasHttpsScheme("httpsx://example.com"));
    }
}
