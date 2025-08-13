package com.app.sprint_service.event;

import lombok.Data;

@Data
public class TaskCreationFailedEvent {

    private Long taskId;
    private Long sprintId;
    private String reason;

    public TaskCreationFailedEvent() {}

    public TaskCreationFailedEvent(Long taskId, Long sprintId, String reason) {
        this.taskId = taskId;
        this.sprintId = sprintId;
        this.reason = reason;
    }
}