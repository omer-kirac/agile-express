package com.app.sprint_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SprintCreationFailedEvent {
    private Long sprintId;
    private String reason;
}