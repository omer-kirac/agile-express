package com.app.task_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SprintDeletedEvent {
    private Long sprintId;
    private String sprintName;
    private List<Long> taskIds;
}