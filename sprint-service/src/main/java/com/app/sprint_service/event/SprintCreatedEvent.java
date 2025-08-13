package com.app.sprint_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SprintCreatedEvent {
    private Long sprintId;
    private Long projectId;
    private String sprintName;
    private LocalDate startDate;
    private LocalDate endDate;
}
