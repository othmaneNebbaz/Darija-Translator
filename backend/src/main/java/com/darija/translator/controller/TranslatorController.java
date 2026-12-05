package com.darija.translator.controller;

import com.darija.translator.dto.TranslationRequest;
import com.darija.translator.dto.TranslationResponse;
import com.darija.translator.service.TranslationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing {@code POST /api/translate}.
 */
@RestController
@RequestMapping("/api")
public class TranslatorController {

    private final TranslationService translationService;

    public TranslatorController(TranslationService translationService) {
        this.translationService = translationService;
    }

    @PostMapping("/translate")
    public ResponseEntity<TranslationResponse> translate(@RequestBody(required = false) TranslationRequest request) {
        return ResponseEntity.ok(translationService.translate(request));
    }
}
