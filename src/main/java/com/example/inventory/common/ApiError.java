package com.example.inventory.common;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiError(
        OffsetDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> validationErrors
) {
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(OffsetDateTime.now(), status, error, message, path, Map.of());
    }

    public static ApiError validation(int status, String error, String message, String path,
                                      Map<String, String> validationErrors) {
        return new ApiError(OffsetDateTime.now(), status, error, message, path, validationErrors);
    }
}
