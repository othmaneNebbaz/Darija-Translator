package com.darija.translator.dto;

/**
 * Response payload returned by {@code POST /api/translate}.
 */
public class TranslationResponse {

    private String originalText;
    private String sourceLanguage;
    private String darijaTranslation;
    private String model;

    public TranslationResponse() {
    }

    public TranslationResponse(String originalText, String sourceLanguage, String darijaTranslation, String model) {
        this.originalText = originalText;
        this.sourceLanguage = sourceLanguage;
        this.darijaTranslation = darijaTranslation;
        this.model = model;
    }

    public String getOriginalText() {
        return originalText;
    }

    public void setOriginalText(String originalText) {
        this.originalText = originalText;
    }

    public String getSourceLanguage() {
        return sourceLanguage;
    }

    public void setSourceLanguage(String sourceLanguage) {
        this.sourceLanguage = sourceLanguage;
    }

    public String getDarijaTranslation() {
        return darijaTranslation;
    }

    public void setDarijaTranslation(String darijaTranslation) {
        this.darijaTranslation = darijaTranslation;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
