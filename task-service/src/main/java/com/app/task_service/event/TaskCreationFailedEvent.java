package com.app.task_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskCreationFailedEvent {
    private String taskId;
    private String sprintId;
    private String reason;
}