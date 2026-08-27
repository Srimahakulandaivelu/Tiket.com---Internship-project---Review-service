package com.example.reviewService.util;

import java.time.Instant;

public record ApiResponse<T>(
    boolean success,
    String status,
    String message,
    T data,
    String correlationId,
    Instant timestamp
){
    public static ApiResponse<Object> error(String errorCode, String message, String correlationId) {
        return new ApiResponse<>(
                false,
                errorCode,
                message,
                null,
                correlationId,
                Instant.now()
        );
    }

    public static <T> ApiResponse<T> success(String status, String message, T data, String correlationId){
        return new ApiResponse<>(
                true,
                status,
                message,
                data,
                correlationId,
                Instant.now()
        );
    }

    public <T> ApiResponse<T> failure(String status, String message, String correlationId){
        return new ApiResponse<>(
                false,
                status,
                message,
                null,
                correlationId,
                Instant.now()
        );
    }
}
