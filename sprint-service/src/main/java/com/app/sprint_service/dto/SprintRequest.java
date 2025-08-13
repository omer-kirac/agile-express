package com.app.sprint_service.dto;

import com.app.sprint_service.model.Sprint;
import lombok.Data;

@Data
public class SprintRequest {

    private Long projectId;
    private Sprint sprint;
}
