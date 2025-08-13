package com.app.project_service.exception;

public class EventPublishException extends BusinessLogicException {
    
    public EventPublishException(String customMessage) {
        super(ErrorCode.EVENT_PUBLISH_ERROR, customMessage);
    }
    
    public EventPublishException(String customMessage, Throwable cause) {
        super(ErrorCode.EVENT_PUBLISH_ERROR, customMessage, cause);
    }
    
    public EventPublishException(Throwable cause) {
        super(ErrorCode.EVENT_PUBLISH_ERROR, cause);
    }
}
