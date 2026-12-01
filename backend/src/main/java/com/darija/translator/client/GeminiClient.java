package com.darija.translator.client;

import com.darija.translator.config.EnvConfig;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * HTTP client for the Google Gemini {@code generateContent} REST API.
 */
@ApplicationScoped
public class GeminiClient {

    public static final String MODEL_NAME = "gemini-4-hydrogen";
    private static final String GEMINI_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL_NAME + ":generateContent";

    private final EnvConfig envConfig;
    private final HttpClient httpClient;

    @Inject
    public GeminiClient(EnvConfig envConfig) {
        this.envConfig = envConfig;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Sends a prompt to Gemini and returns the generated text response.
     *
     * @param prompt instruction and source text to process
     * @return generated text from the first candidate
     */
    public String generateContent(String prompt) {
        String apiKey = envConfig.getGeminiApiKey();
        String requestBody = buildRequestPayload(prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GEMINI_ENDPOINT))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Gemini API returned HTTP " + response.statusCode() + ": " + extractErrorMessage(response.body()));
            }
            return extractGeneratedText(response.body());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to communicate with Gemini API: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Gemini API request was interrupted", e);
        }
    }

    private String buildRequestPayload(String prompt) {
        JsonObject payload = Json.createObjectBuilder()
                .add("contents", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder()
                                .add("parts", Json.createArrayBuilder()
                                        .add(Json.createObjectBuilder()
                                                .add("text", prompt)))))
                .add("generationConfig", Json.createObjectBuilder()
                        .add("temperature", 0.2))
                .build();
        return payload.toString();
    }

    private String extractGeneratedText(String responseBody) {
        try (JsonReader reader = Json.createReader(new StringReader(responseBody))) {
            JsonObject root = reader.readObject();
            JsonArray candidates = root.getJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new IllegalStateException("Gemini API returned no translation candidates");
            }
            JsonObject firstCandidate = candidates.getJsonObject(0);
            JsonObject content = firstCandidate.getJsonObject("content");
            if (content == null) {
                throw new IllegalStateException("Gemini API candidate has no content");
            }
            JsonArray parts = content.getJsonArray("parts");
            if (parts == null || parts.isEmpty()) {
                throw new IllegalStateException("Gemini API content has no parts");
            }
            String text = parts.getJsonObject(0).getString("text", "").trim();
            if (text.isEmpty()) {
                throw new IllegalStateException("Gemini API returned an empty translation");
            }
            return text;
        }
    }

    private String extractErrorMessage(String responseBody) {
        try (JsonReader reader = Json.createReader(new StringReader(responseBody))) {
            JsonObject root = reader.readObject();
            if (root.containsKey("error")) {
                JsonObject errorObj = root.getJsonObject("error");
                return errorObj.getString("message", responseBody);
            }
        } catch (RuntimeException ignored) {
            // Return raw body when response is not valid JSON.
        }
        return responseBody;
    }
}
