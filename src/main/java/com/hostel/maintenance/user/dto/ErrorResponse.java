package com.hostel.maintenance.user.dto;

import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String correlationId
) {
    public static ErrorResponse of(int status, String error, String message, HttpServletRequest request) {
        return new ErrorResponse(
                Instant.now(),
                status,
                error,
                message,
                request.getRequestURI(),
                request.getHeader("X-Correlation-Id")
        );
    }
}
