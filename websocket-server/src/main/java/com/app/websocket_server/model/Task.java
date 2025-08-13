package com.app.websocket_server.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private Long taskId;
    private String title;
    private String description;
    private Long assigneeId;
    private TaskStatus status;
    private Long storyPoints;
} 