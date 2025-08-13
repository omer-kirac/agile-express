package com.app.project_service.event;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SprintCreatedEvent {
    private Long sprintId;
    private Long projectId;
}
