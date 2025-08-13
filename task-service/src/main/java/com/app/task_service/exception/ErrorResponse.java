package com.app.task_service.exception;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorResponse {
    private String code;
    private String message;
    private int status;
    private String path;
    private long timestamp;

    private ErrorResponse(String code, String message, int status, String path) {
        this.code = code;
        this.message = message;
        this.status = status;
        this.path = path;
        this.timestamp = System.currentTimeMillis();
    }

    public static ErrorResponse of(ErrorCode errorCode, int status, String path) {
        return new ErrorResponse(
            errorCode.getCode(),
            errorCode.getDefaultMessage(),
            status,
            path
        );
    }

    public static ErrorResponse of(ErrorCode errorCode, int status, String path, String customMessage) {
        return new ErrorResponse(
            errorCode.getCode(),
            customMessage != null ? customMessage : errorCode.getDefaultMessage(),
            status,
            path
        );
    }
}