package com.darija.translator.dto;

public record ErrorResponse(int status, String error, String message) {
}
