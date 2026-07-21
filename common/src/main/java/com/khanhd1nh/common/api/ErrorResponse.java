package com.khanhd1nh.common.api;

import java.time.Instant;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        String traceId
) {
    public static ErrorResponse of(int status, String code, String message, String path, String traceId) {
        return new ErrorResponse(Instant.now(), status, code, message, path, traceId);
    }
}
