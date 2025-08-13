package com.app.project_service.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProjectEvent {

    private Long projectId;
    private String projectName;
    private LocalDate startDate;
    private LocalDate endDate;
}
