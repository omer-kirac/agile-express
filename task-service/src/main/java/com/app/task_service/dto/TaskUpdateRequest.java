package com.app.task_service.dto;

import lombok.Data;

@Data
public class TaskUpdateRequest {
    private String title;
    private String description;
    private Long assigneeId;
    private Long storyPoints;
}
