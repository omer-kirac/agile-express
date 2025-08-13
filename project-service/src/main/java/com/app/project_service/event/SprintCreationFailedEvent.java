package com.app.project_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SprintCreationFailedEvent {
    private Long sprintId;
    private Long projectId;
    private String reason;
    private String timestamp;
}