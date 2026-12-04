package org.example.deal.dto;

import java.time.Instant;

public record ErrorDto(int status, String message, Instant timestamp) {
    public static ErrorDto of(int status, String message) {
        return new ErrorDto(status, message, Instant.now());
    }
}
