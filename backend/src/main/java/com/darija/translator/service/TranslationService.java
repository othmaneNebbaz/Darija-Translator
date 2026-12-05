package com.darija.translator.service;

import com.darija.translator.dto.TranslationRequest;
import com.darija.translator.dto.TranslationResponse;

/**
 * Abstraction for translating source text into Moroccan Darija.
 */
public interface TranslationService {

    TranslationResponse translate(TranslationRequest request);
}
