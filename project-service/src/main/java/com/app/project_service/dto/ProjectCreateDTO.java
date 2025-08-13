package com.app.project_service.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ProjectCreateDTO {
    private String projectName;
    private String projectManagerEmail;
    private String teamLeaderEmail;
    private LocalDate startDate;
    private LocalDate endDate;
}