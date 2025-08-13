package com.app.websocket_server.event;

import com.app.websocket_server.model.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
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