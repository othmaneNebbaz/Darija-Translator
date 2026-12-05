package com.darija.translator.dto;

public record TranslationResponse(
        String originalText,
        String sourceLanguage,
        String darijaTranslation,
        String model
) {
}
