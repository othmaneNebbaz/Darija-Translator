package com.darija.translator.config;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads configuration values from environment variables with automatic fallback
 * to a {@code .env} file located at the project root or working directory.
 */
@ApplicationScoped
public class EnvConfig {

    private static final String GEMINI_API_KEY_ENV = "GEMINI_API_KEY";
    private static final String PLACEHOLDER_KEY = "REMPLACE_PAR_TA_CLE_GEMINI";

    private final Map<String, String> dotEnvValues;

    public EnvConfig() {
        this.dotEnvValues = loadDotEnv();
    }

    /**
     * Returns the configured Gemini API key from the system environment or {@code .env}.
     *
     * @return non-blank Gemini API key
     * @throws IllegalStateException if no valid key is configured
     */
    public String getGeminiApiKey() {
        String apiKey = System.getenv(GEMINI_API_KEY_ENV);
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = dotEnvValues.get(GEMINI_API_KEY_ENV);
        }
        if (apiKey == null || apiKey.isBlank() || PLACEHOLDER_KEY.equals(apiKey.trim())) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY is not configured. Set it in your environment or in the root .env file.");
        }
        return apiKey.trim();
    }

    private Map<String, String> loadDotEnv() {
        Map<String, String> values = new HashMap<>();
        Path envPath = resolveDotEnvPath();
        if (envPath == null) {
            return values;
        }

        try {
            List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int separatorIdx = line.indexOf('=');
                if (separatorIdx <= 0) {
                    continue;
                }
                String key = line.substring(0, separatorIdx).trim();
                String value = unquote(line.substring(separatorIdx + 1).trim());
                values.put(key, value);
            }
        } catch (IOException ignored) {
            // Fall back to system environment variables if .env cannot be read.
        }
        return values;
    }

    private Path resolveDotEnvPath() {
        List<Path> candidates = List.of(
                Paths.get(".env"),
                Paths.get("..", ".env"),
                Paths.get("..", "..", ".env")
        );
        for (Path candidate : candidates) {
            Path normalized = candidate.toAbsolutePath().normalize();
            if (Files.isRegularFile(normalized)) {
                return normalized;
            }
        }
        return null;
    }

    private String unquote(String value) {
        if (value.length() >= 2) {
            boolean doubleQuoted = value.startsWith("\"") && value.endsWith("\"");
            boolean singleQuoted = value.startsWith("'") && value.endsWith("'");
            if (doubleQuoted || singleQuoted) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
