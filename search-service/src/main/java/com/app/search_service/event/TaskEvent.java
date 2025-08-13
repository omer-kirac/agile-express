package com.app.search_service.event;

import com.app.search_service.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TaskEvent {

    private Long taskId;
    private String title;
    private String description;
    private Long assigneeId;
    private TaskStatus status;
    private Long storyPoints;
    private Long projectId;
    private Long sprintId;
} 