package com.app.sprint_service.event;

import lombok.Data;

@Data
public class TaskCreatedEvent {

    private Long taskId;
    private Long sprintId;


    public TaskCreatedEvent() {}

    public TaskCreatedEvent(Long taskId, Long sprintId) {
        this.taskId = taskId;
        this.sprintId = sprintId;
    }
} 