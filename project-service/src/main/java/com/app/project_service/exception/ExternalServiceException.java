package com.app.project_service.exception;

import org.springframework.http.HttpStatus;

public class ExternalServiceException extends BaseException {
    public ExternalServiceException(ErrorCode errorCode) {
        super(errorCode, HttpStatus.SERVICE_UNAVAILABLE);
    }

    public ExternalServiceException(ErrorCode errorCode, String message) {
        super(errorCode, HttpStatus.SERVICE_UNAVAILABLE, message);
    }
}
