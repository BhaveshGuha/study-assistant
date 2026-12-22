package com.studyassistant.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigLoader {
    private static final String CONFIG_FILE = "config.properties";
    private static final String DEFAULT_MODEL = "gemini-2.5-flash";

    private final Properties props = new Properties();

    public ConfigLoader() {
        Path path = Path.of(CONFIG_FILE);
        if (Files.isRegularFile(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Failed to read " + CONFIG_FILE, e);
            }
        }
    }

    public String getDbUrl() {
        return props.getProperty("db.url", "jdbc:mysql://localhost:3306/study_assistant").trim();
    }

    public String getDbUser() {
        return props.getProperty("db.user", "root").trim();
    }

    public String getDbPassword() {
        return props.getProperty("db.password", "");
    }
    public String getApiKey() {
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        String fileKey = props.getProperty("gemini.api.key", "").trim();
        if (fileKey.isEmpty() || fileKey.startsWith("YOUR_")) {
            throw new IllegalStateException(
                    "Missing Gemini API key. Set GEMINI_API_KEY or gemini.api.key in config.properties."
            );
        }
        return fileKey;
    }

    public String getModel() {
        String model = props.getProperty("gemini.model", DEFAULT_MODEL).trim();
        return model.isEmpty() ? DEFAULT_MODEL : model;
    }
}