package com.app.task_service.event;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskCreatedEvent {

    private Long taskId;
    private Long sprintId;
    private Long projectId;
}
