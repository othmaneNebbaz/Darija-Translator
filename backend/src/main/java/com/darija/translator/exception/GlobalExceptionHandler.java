package com.darija.translator.exception;

import com.darija.translator.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Maps validation, JSON parsing, and upstream LLM exceptions to JSON {@link ErrorResponse} payloads.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex) {
        return build(HttpStatus.BAD_REQUEST, safeMessage(ex, "Invalid translation request payload."));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleUpstreamOrConfig(IllegalStateException ex) {
        String message = safeMessage(ex, "Upstream translation service error.");
        HttpStatus status = message.contains("GEMINI_API_KEY")
                ? HttpStatus.INTERNAL_SERVER_ERROR
                : HttpStatus.BAD_GATEWAY;
        return build(status, message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, safeMessage(ex, "An unexpected error occurred."));
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), status.getReasonPhrase(), message));
    }

    private String safeMessage(Throwable throwable, String fallback) {
        String message = throwable.getMessage();
        return (message == null || message.isBlank()) ? fallback : message;
    }
}
