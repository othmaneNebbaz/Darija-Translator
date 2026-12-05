package com.darija.translator.client;

/**
 * Abstraction for an LLM text-generation client.
 */
public interface LlmClient {

    String generateContent(String prompt);

    String getModelName();
}
