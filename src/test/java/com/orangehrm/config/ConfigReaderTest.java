package com.orangehrm.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.junit.Test;

/** TASK-003 / TASK-018: pure unit tests, no browser and no network. */
public class ConfigReaderTest {

    private static final String DEMO_URL = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

    private static ConfigReader reader(Map<String, String> sys, Map<String, String> env, Map<String, String> file) {
        Properties properties = new Properties();
        properties.putAll(file);
        return new ConfigReader(sys::get, env::get, properties);
    }

    private static Map<String, String> map(String... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    // FR-001 test data: precedence -D > env > file
    @Test
    public void systemPropertyWinsOverEnvironmentAndFile() {
        ConfigReader reader = reader(map("browser", "firefox"), map("BROWSER", "edge"), map("browser", "chrome"));
        assertEquals("firefox", reader.get("browser"));
    }

    @Test
    public void environmentWinsOverFile() {
        ConfigReader reader = reader(map(), map("BROWSER", "edge"), map("browser", "chrome"));
        assertEquals("edge", reader.get("browser"));
    }

    @Test
    public void fileUsedWhenNoOverrides() {
        assertEquals("chrome", reader(map(), map(), map("browser", "chrome")).get("browser"));
    }

    @Test
    public void missingKeyReturnsNull() {
        assertNull(reader(map(), map(), map()).get("browser"));
    }

    @Test
    public void environmentKeyMappingUppercasesAndReplacesDots() {
        assertEquals("VALID_PASSWORD", ConfigReader.toEnvironmentKey("valid.password"));
        assertEquals("ALLOW_INSECURE_BASE_URL", ConfigReader.toEnvironmentKey("allow.insecure.base.url"));
    }

    @Test
    public void environmentKeyIsUsedForDottedNames() {
        ConfigReader reader = reader(map(), map("VALID_USERNAME", "Someone"), map("valid.username", "Admin"));
        assertEquals("Someone", reader.getValidUsername());
    }

    // AD-009: demo-password guard
    @Test
    public void demoPasswordAcceptedForPublicDemoHost() {
        ConfigReader reader = reader(map(), map(), map("base.url", DEMO_URL, "valid.password", "admin123"));
        assertEquals("admin123", reader.getValidPassword());
    }

    @Test
    public void demoPasswordRefusedForOtherHost() {
        ConfigReader reader = reader(map(), map(),
                map("base.url", "https://other.example.com/login", "valid.password", "admin123"));
        try {
            reader.getValidPassword();
            fail("expected the demo password to be refused");
        } catch (IllegalStateException expected) {
            assertFalse(expected.getMessage().contains("admin123 "));
        }
    }

    @Test
    public void overriddenPasswordAcceptedForOtherHost() {
        ConfigReader reader = reader(map("valid.password", "s3cret-from-D"), map(),
                map("base.url", "https://other.example.com/login", "valid.password", "admin123"));
        assertEquals("s3cret-from-D", reader.getValidPassword());
    }

    // NFR-002 / AC-007: pre-navigation HTTPS guard
    @Test
    public void confirmedHttpsBaseUrlAccepted() {
        assertEquals(DEMO_URL, reader(map(), map(), map("base.url", DEMO_URL)).getBaseUrl());
    }

    @Test
    public void httpBaseUrlRefusedWithoutOverride() {
        ConfigReader reader = reader(map(), map(), map("base.url", "http://localhost:8080/login"));
        try {
            reader.getBaseUrl();
            fail("expected NFR-002 refusal");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("NFR-002"));
        }
    }

    @Test
    public void httpBaseUrlAcceptedWithOverride() {
        ConfigReader reader = reader(map("allow.insecure.base.url", "true"), map(),
                map("base.url", "http://localhost:8080/login"));
        assertEquals("http://localhost:8080/login", reader.getBaseUrl());
    }

    @Test
    public void schemelessBaseUrlRefusedWithoutOverride() {
        ConfigReader reader = reader(map(), map(), map("base.url", "opensource-demo.orangehrmlive.com/login"));
        try {
            reader.getBaseUrl();
            fail("expected NFR-002 refusal");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("NFR-002"));
        }
    }

    @Test
    public void missingBaseUrlFailsClosed() {
        try {
            reader(map(), map(), map()).getBaseUrl();
            fail("expected missing-key error");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("base.url"));
        }
    }
}
