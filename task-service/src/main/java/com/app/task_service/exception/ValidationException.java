package com.app.task_service.exception;

import lombok.Getter;

@Getter
public class ValidationException extends BaseException {
    public ValidationException(String message) {
        super(ErrorCode.TASK_VALIDATION_ERROR, message);
    }

    public ValidationException(String message, Throwable cause) {
        super(ErrorCode.TASK_VALIDATION_ERROR, message, cause);
    }
}
