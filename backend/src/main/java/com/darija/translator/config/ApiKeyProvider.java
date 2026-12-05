package com.darija.translator.config;

/**
 * Abstraction for resolving the upstream LLM API key.
 */
public interface ApiKeyProvider {

    String getApiKey();
}
