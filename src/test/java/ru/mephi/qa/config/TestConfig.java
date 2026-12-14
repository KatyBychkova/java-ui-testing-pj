package ru.mephi.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Properties;

public final class TestConfig {
    private final Properties settings = new Properties();

    public TestConfig() {
        try (InputStream source = TestConfig.class.getResourceAsStream("/config.properties")) {
            if (source == null) {
                throw new IllegalStateException("File config.properties is missing from test resources");
            }
            settings.load(source);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read config.properties", exception);
        }
    }

    public String get(String key) {
        String value = System.getProperty(key, settings.getProperty(key));
        if (value == null) {
            throw new IllegalArgumentException("Unknown configuration key: " + key);
        }
        return value.trim();
    }

    public Duration timeout(String key) {
        try {
            long seconds = Long.parseLong(get(key));
            if (seconds > 0) {
                return Duration.ofSeconds(seconds);
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(key + " must be a positive number of seconds", exception);
        }
        throw new IllegalArgumentException(key + " must be a positive number of seconds");
    }
}
