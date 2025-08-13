package com.app.task_service.exception;

public class TaskAssignmentRequiredException extends RuntimeException {
    public TaskAssignmentRequiredException(String message) {
        super(message);
    }
}
