package com.app.websocket_server.exception;

/**
 * Task işleme sürecinde oluşan hataları temsil eden özel exception sınıfı.
 */
public class TaskProcessingException extends RuntimeException {
    
    public TaskProcessingException(String message) {
        super(message);
    }

    public TaskProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
