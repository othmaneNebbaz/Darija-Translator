package com.darija.translator.service;

import com.darija.translator.client.LlmClient;
import com.darija.translator.dto.TranslationRequest;
import com.darija.translator.dto.TranslationResponse;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Translates English or French text into Moroccan Darija via {@link LlmClient}.
 */
@Service
public class DarijaTranslationService implements TranslationService {

    private static final int MAX_TEXT_LENGTH = 5000;

    private final LlmClient llmClient;

    public DarijaTranslationService(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    @Override
    public TranslationResponse translate(TranslationRequest request) {
        if (request == null || request.text() == null || request.text().isBlank()) {
            throw new IllegalArgumentException("The 'text' field is required and must not be empty.");
        }

        String sourceText = request.text().trim();
        if (sourceText.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(
                    "The 'text' field exceeds the maximum allowed length of " + MAX_TEXT_LENGTH + " characters.");
        }

        String normalizedLanguage = normalizeLanguage(request.sourceLanguage());
        String translatedText = llmClient.generateContent(buildPrompt(sourceText, normalizedLanguage));

        return new TranslationResponse(
                sourceText,
                normalizedLanguage,
                translatedText,
                llmClient.getModelName()
        );
    }

    private String normalizeLanguage(String rawLanguage) {
        if (rawLanguage == null || rawLanguage.isBlank()) {
            return "auto";
        }
        return switch (rawLanguage.trim().toLowerCase(Locale.ROOT)) {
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
