package com.app.project_service.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex, HttpServletRequest request) {
        logger.warn("Yetkisiz erişim denemesi: {}", ex.getMessage());
        ErrorResponse errorResponse = ErrorResponse.of(
            ErrorCode.UNAUTHORIZED_ACCESS,
            HttpStatus.FORBIDDEN.value(),
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ErrorResponse> handleBusinessLogicException(
            BusinessLogicException ex, HttpServletRequest request) {
        logger.warn("İş mantığı hatası: {}", ex.getMessage());
        
        HttpStatus status;
        status = switch (ex.getErrorCode()) {
            case PROJECT_NOT_FOUND, PROJECT_MANAGER_NOT_FOUND, TEAM_LEADER_NOT_FOUND -> HttpStatus.NOT_FOUND;
            case UNAUTHORIZED_ACCESS -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.BAD_REQUEST;
        };

        ErrorResponse errorResponse = ErrorResponse.of(
            ex.getErrorCode(),
            status.value(),
            request.getRequestURI(),
            ex.getMessage()
        );
        return new ResponseEntity<>(errorResponse, status);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllUncaughtException(
            Exception ex, HttpServletRequest request) {
        logger.error("Beklenmeyen bir hata oluştu", ex);
        ErrorResponse errorResponse = ErrorResponse.of(
            ErrorCode.INTERNAL_SERVER_ERROR,
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            request.getRequestURI()
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}