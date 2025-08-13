package com.app.task_service.dto;

import com.app.task_service.model.Task;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskRequest {

    private Long projectId;
    private Long sprintId;
    private Task task;
}
