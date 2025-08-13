package com.app.project_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectDeletedEvent {
    private Long projectId;
    private String projectName;
    private List<Long> sprintIds;
}