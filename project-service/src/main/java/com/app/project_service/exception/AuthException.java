package com.app.project_service.exception;

import org.springframework.http.HttpStatus;

public class AuthException extends BaseException {
    public AuthException(ErrorCode errorCode) {
        super(errorCode, HttpStatus.UNAUTHORIZED);
    }

    public AuthException(ErrorCode errorCode, String message) {
        super(errorCode, HttpStatus.UNAUTHORIZED, message);
    }
}
