package com.app.sprint_service.event;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDeletedEvent {
    private Long projectId;
    private String projectName;
    private List<Long> sprintIds;
}