package com.app.task_service.exception;

public class BusinessLogicException extends BaseException {
    public BusinessLogicException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessLogicException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public static BusinessLogicException resourceNotFound(String message) {
        return new BusinessLogicException(ErrorCode.TASK_NOT_FOUND, message);
    }

    public static BusinessLogicException resourceNotFound(String message, Throwable cause) {
        return new BusinessLogicException(ErrorCode.TASK_NOT_FOUND, message, cause);
    }

    public static BusinessLogicException resourceNotFound(ErrorCode errorCode, String message) {
        return new BusinessLogicException(errorCode, message);
    }

    public static BusinessLogicException taskAlreadyExists(String message) {
        return new BusinessLogicException(ErrorCode.TASK_ALREADY_EXISTS, message);
    }

    public static BusinessLogicException taskAlreadyExists(String message, Throwable cause) {
        return new BusinessLogicException(ErrorCode.TASK_ALREADY_EXISTS, message, cause);
    }
}