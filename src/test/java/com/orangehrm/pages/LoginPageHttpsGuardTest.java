package com.orangehrm.pages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;

/** NFR-002 / AC-007: an http base.url is refused before the browser navigates. No browser or network. */
public class LoginPageHttpsGuardTest {

    private static final String BASE_URL_PROPERTY = "base.url";
    private static final String INSECURE_OVERRIDE_PROPERTY = "allow.insecure.base.url";

    private String previousBaseUrl;
    private String previousOverride;

    @Before
    public void saveAndClearProperties() {
        previousBaseUrl = System.getProperty(BASE_URL_PROPERTY);
        previousOverride = System.getProperty(INSECURE_OVERRIDE_PROPERTY);
        System.clearProperty(INSECURE_OVERRIDE_PROPERTY);
    }

    @After
    public void restoreProperties() {
        restore(BASE_URL_PROPERTY, previousBaseUrl);
        restore(INSECURE_OVERRIDE_PROPERTY, previousOverride);
    }

    private static void restore(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    /** Counts navigation calls; any other WebDriver call fails the test loudly. */
    private static WebDriver recordingDriver(AtomicInteger navigations) {
        return (WebDriver) Proxy.newProxyInstance(LoginPageHttpsGuardTest.class.getClassLoader(),
                new Class<?>[] {WebDriver.class}, (proxy, method, args) -> {
                    if ("get".equals(method.getName())) {
                        navigations.incrementAndGet();
                        return null;
                    }
                    throw new UnsupportedOperationException("unexpected WebDriver call: " + method.getName());
                });
    }

    @Test
    public void httpBaseUrlWithoutOverrideIsRefusedWithZeroNavigations() {
        System.setProperty(BASE_URL_PROPERTY, "http://insecure.example.com/web/index.php/auth/login");
        AtomicInteger navigations = new AtomicInteger();
        try {
            new LoginPage(recordingDriver(navigations)).open();
            fail("expected NFR-002 refusal before navigation");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("NFR-002"));
        }
        assertEquals("AC-007: browser must not navigate to an http base.url", 0, navigations.get());
    }
}
