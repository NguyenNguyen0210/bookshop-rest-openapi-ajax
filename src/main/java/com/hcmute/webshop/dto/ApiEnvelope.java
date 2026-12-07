package com.hcmute.webshop.dto;

import java.time.LocalDateTime;

public record ApiEnvelope<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp) {

    public static <T> ApiEnvelope<T> ok(String message, T data) {
        return new ApiEnvelope<>(true, message, data, LocalDateTime.now());
    }

    public static <T> ApiEnvelope<T> fail(String message) {
        return new ApiEnvelope<>(false, message, null, LocalDateTime.now());
    }
}
