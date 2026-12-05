package com.darija.translator.client;

import com.darija.translator.config.ApiKeyProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * HTTP client for the Google Gemini {@code generateContent} REST API.
 */
@Component
public class GeminiClient implements LlmClient {

    public static final String MODEL_NAME = "gemini-3.5-flash-lite";
    private static final String GEMINI_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL_NAME + ":generateContent";

    private final ApiKeyProvider apiKeyProvider;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public GeminiClient(ApiKeyProvider apiKeyProvider, ObjectMapper objectMapper) {
        this.apiKeyProvider = apiKeyProvider;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public String getModelName() {
        return MODEL_NAME;
    }

    @Override
    public String generateContent(String prompt) {
        try {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                    "generationConfig", Map.of("temperature", 0.2)
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GEMINI_ENDPOINT))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("x-goog-api-key", apiKeyProvider.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Gemini API returned HTTP " + response.statusCode() + ": " + extractError(response.body()));
            }
            return extractText(response.body());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to communicate with Gemini API: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Gemini API request was interrupted", e);
        }
    }

    private String extractText(String responseBody) throws IOException {
        JsonNode textNode = objectMapper.readTree(responseBody)
                .path("candidates").path(0)
                .path("content").path("parts").path(0)
                .path("text");
        String text = textNode.asText("").trim();
        if (text.isEmpty()) {
            throw new IllegalStateException("Gemini API returned an empty translation");
        }
        return text;
    }

    private String extractError(String responseBody) {
        try {
            String msg = objectMapper.readTree(responseBody).path("error").path("message").asText("");
            return msg.isEmpty() ? responseBody : msg;
        } catch (IOException ignored) {
            return responseBody;
        }
    }
}
