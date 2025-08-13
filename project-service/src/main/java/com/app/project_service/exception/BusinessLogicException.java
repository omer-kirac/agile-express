package com.app.project_service.exception;

import org.springframework.http.HttpStatus;

public class BusinessLogicException extends BaseException {
    public BusinessLogicException(ErrorCode errorCode) {
        super(errorCode, HttpStatus.BAD_REQUEST);
    }

    public BusinessLogicException(ErrorCode errorCode, String message) {
        super(errorCode, HttpStatus.BAD_REQUEST, message);
    }

    public BusinessLogicException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, HttpStatus.BAD_REQUEST, cause);
    }

    public BusinessLogicException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, HttpStatus.BAD_REQUEST, message, cause);
    }
}
