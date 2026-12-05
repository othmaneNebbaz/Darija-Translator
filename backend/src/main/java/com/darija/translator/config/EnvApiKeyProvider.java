package com.darija.translator.config;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Resolves {@code GEMINI_API_KEY} from the environment or a root {@code .env} file.
 */
@Component
public class EnvApiKeyProvider implements ApiKeyProvider {

    private static final String ENV_KEY = "GEMINI_API_KEY";
    private static final String PLACEHOLDER = "REMPLACE_PAR_TA_CLE_GEMINI";

    @Override
    public String getApiKey() {
        String apiKey = System.getenv(ENV_KEY);
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = readFromDotEnv();
        }
        if (apiKey == null || apiKey.isBlank() || PLACEHOLDER.equals(apiKey.trim())) {
            throw new IllegalStateException(
                    "GEMINI_API_KEY is not configured. Set it in your environment or in the root .env file.");
        }
        return apiKey.trim();
    }

    private String readFromDotEnv() {
        for (Path candidate : List.of(Paths.get(".env"), Paths.get("..", ".env"), Paths.get("..", "..", ".env"))) {
            Path path = candidate.toAbsolutePath().normalize();
            if (!Files.isRegularFile(path)) {
                continue;
            }
            try {
                for (String rawLine : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    String line = rawLine.trim();
                    if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                        continue;
                    }
                    int idx = line.indexOf('=');
                    if (ENV_KEY.equals(line.substring(0, idx).trim())) {
                        return stripQuotes(line.substring(idx + 1).trim());
                    }
                }
            } catch (IOException ignored) {
                // Fall back to next candidate or environment variable.
            }
        }
        return null;
    }

    private String stripQuotes(String value) {
        if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
