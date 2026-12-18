package com.orangehrm.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Properties;
import java.util.function.Function;

/**
 * Singleton configuration loader (TASK-002, TASK-018).
 * Precedence for every key: -D system property, environment variable, config.properties.
 * Credential values are never logged.
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    // The committed demo password is public test data (DR-010, Proposed); AD-009.
    private static final String PUBLIC_DEMO_HOST = "opensource-demo.orangehrmlive.com";
    private static final String COMMITTED_DEMO_PASSWORD = "admin123";

    private static final ConfigReader INSTANCE = new ConfigReader();

    private final Function<String, String> systemPropertySource;
    private final Function<String, String> environmentSource;
    private final Properties fileProperties;

    private ConfigReader() {
        this(System::getProperty, System::getenv, loadFile());
    }

    /** Test seam: lets unit tests inject sources without touching real system state. */
    ConfigReader(Function<String, String> systemPropertySource,
                 Function<String, String> environmentSource,
                 Properties fileProperties) {
        this.systemPropertySource = systemPropertySource;
        this.environmentSource = environmentSource;
        this.fileProperties = fileProperties;
    }

    public static ConfigReader getInstance() {
        return INSTANCE;
    }

    private static Properties loadFile() {
        Properties properties = new Properties();
        try (InputStream stream = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (stream == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found on the classpath");
            }
            properties.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + CONFIG_FILE, e);
        }
        return properties;
    }

    /** Maps "valid.password" to "VALID_PASSWORD". */
    static String toEnvironmentKey(String key) {
        return key.toUpperCase().replace('.', '_');
    }

    public String get(String key) {
        String value = systemPropertySource.apply(key);
        if (isBlank(value)) {
            value = environmentSource.apply(toEnvironmentKey(key));
        }
        if (isBlank(value)) {
            value = fileProperties.getProperty(key);
        }
        return isBlank(value) ? null : value.trim();
    }

    private String require(String key) {
        String value = get(key);
        if (value == null) {
            throw new IllegalStateException("Missing required configuration key: " + key);
        }
        return value;
    }

    private int requirePositiveInt(String key) {
        String raw = require(key);
        try {
            int value = Integer.parseInt(raw);
            if (value <= 0) {
                throw new IllegalStateException("Configuration key '" + key + "' must be a positive integer");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Configuration key '" + key + "' must be an integer", e);
        }
    }

    public String getBrowser() {
        return require("browser").toLowerCase();
    }

    public boolean isHeadless() {
        return Boolean.parseBoolean(require("headless"));
    }

    public int getExplicitWaitSeconds() {
        return requirePositiveInt("explicit.wait");
    }

    public int getPageLoadTimeoutSeconds() {
        return requirePositiveInt("page.load.timeout");
    }

    public boolean isInsecureBaseUrlAllowed() {
        return Boolean.parseBoolean(get("allow.insecure.base.url"));
    }

    /**
     * NFR-002 / AC-007: fails closed, before any browser navigates, unless the scheme is https
     * or allow.insecure.base.url=true.
     */
    public String getBaseUrl() {
        String baseUrl = require("base.url");
        String scheme = schemeOf(baseUrl);
        if (!"https".equals(scheme) && !isInsecureBaseUrlAllowed()) {
            throw new IllegalStateException("NFR-002: base.url must use https (found scheme '"
                    + (scheme == null ? "none" : scheme)
                    + "'). Set allow.insecure.base.url=true only for a local non-TLS sandbox.");
        }
        return baseUrl;
    }

    public String getValidUsername() {
        return require("valid.username");
    }

    /** AD-009: refuses the committed demo password unless base.url targets the public demo host. */
    public String getValidPassword() {
        String password = require("valid.password");
        if (COMMITTED_DEMO_PASSWORD.equals(password) && !PUBLIC_DEMO_HOST.equals(hostOf(require("base.url")))) {
            throw new IllegalStateException("The committed demo password may only be used against "
                    + PUBLIC_DEMO_HOST + "; supply valid.password via -D or VALID_PASSWORD.");
        }
        return password;
    }

    private static String schemeOf(String url) {
        try {
            String scheme = new URI(url).getScheme();
            return scheme == null ? null : scheme.toLowerCase();
        } catch (URISyntaxException e) {
            return null;
        }
    }

    private static String hostOf(String url) {
        try {
            String host = new URI(url).getHost();
            return host == null ? null : host.toLowerCase();
        } catch (URISyntaxException e) {
            return null;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
