package com.app.project_service.exception;


import java.util.UUID;

public record ErrorResponse(
    int status,
    String errorCode,
    String message,
    String path,
    String traceId
) {
    public static ErrorResponse of(ErrorCode errorCode, int status, String path) {
        return new ErrorResponse(
            status,
            errorCode.getCode(),
            errorCode.getDefaultMessage(),
            path,
            UUID.randomUUID().toString()
        );
    }

    public static ErrorResponse of(ErrorCode errorCode, int status, String path, String message) {
        return new ErrorResponse(
            status,
            errorCode.getCode(),
            message,
            path,
            UUID.randomUUID().toString()
        );
    }
}
