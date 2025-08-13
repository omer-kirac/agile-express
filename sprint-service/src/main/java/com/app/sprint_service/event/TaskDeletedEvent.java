package com.app.sprint_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDeletedEvent {
    private Long taskId;
    private Long sprintId;
}
