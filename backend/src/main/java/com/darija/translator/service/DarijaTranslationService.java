package com.darija.translator.service;

import com.darija.translator.client.GeminiClient;
import com.darija.translator.dto.TranslationRequest;
import com.darija.translator.dto.TranslationResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Locale;

/**
 * Application service that orchestrates English/French to Moroccan Darija text translation.
 */
@ApplicationScoped
public class DarijaTranslationService {

    private static final int MAX_TEXT_LENGTH = 5000;

    private final GeminiClient geminiClient;

    @Inject
    public DarijaTranslationService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    /**
     * Translates the provided source text into natural Moroccan Darija.
     *
     * @param request incoming translation request
     * @return structured translation response
     */
    public TranslationResponse translate(TranslationRequest request) {
        if (request == null || request.getText() == null || request.getText().isBlank()) {
            throw new IllegalArgumentException("The 'text' field is required and must not be empty.");
        }

        String sourceText = request.getText().trim();
        if (sourceText.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(
                    "The 'text' field exceeds the maximum allowed length of " + MAX_TEXT_LENGTH + " characters.");
        }

        String normalizedLanguage = normalizeLanguage(request.getSourceLanguage());
        String prompt = buildPrompt(sourceText, normalizedLanguage);
        String translatedText = geminiClient.generateContent(prompt);

        return new TranslationResponse(
                sourceText,
                normalizedLanguage,
                translatedText,
                GeminiClient.MODEL_NAME
        );
    }

    private String normalizeLanguage(String rawLanguage) {
        if (rawLanguage == null || rawLanguage.isBlank()) {
            return "auto";
        }
        String value = rawLanguage.trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "fr", "french", "français", "francais" -> "fr";
            case "en", "english", "anglais" -> "en";
            case "auto" -> "auto";
            default -> throw new IllegalArgumentException(
                    "Unsupported 'sourceLanguage': '" + rawLanguage + "'. Allowed values: auto, fr, en.");
        };
    }

    private String buildPrompt(String text, String sourceLanguage) {
        String languageHint = switch (sourceLanguage) {
            case "fr" -> "French";
            case "en" -> "English";
            default -> "English or French";
        };

        return """
                You are an expert Moroccan Darija translator.
                Translate the following %s text into natural, everyday Moroccan Darija (الدارجة المغربية).
                Rules:
                - Return ONLY the Moroccan Darija translation in Arabic script, followed on a new line by its Latin transliteration in parentheses if helpful, with no extra explanations or commentary.
                - Preserve the tone, meaning, and punctuation of the original text.
                - Do not answer questions or add notes; translate only.

                Text to translate:
                %s
                """.formatted(languageHint, text);
    }
}
