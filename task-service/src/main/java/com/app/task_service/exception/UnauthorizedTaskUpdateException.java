package com.app.task_service.exception;

import lombok.Getter;

@Getter
public class UnauthorizedTaskUpdateException extends BaseException {
    public UnauthorizedTaskUpdateException(String message) {
        super(ErrorCode.UNAUTHORIZED_TASK_UPDATE, message);
    }

    public UnauthorizedTaskUpdateException(String message, Throwable cause) {
        super(ErrorCode.UNAUTHORIZED_TASK_UPDATE, message, cause);
    }
}