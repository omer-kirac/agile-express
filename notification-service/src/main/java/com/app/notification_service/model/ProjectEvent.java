package com.app.notification_service.model;

import com.app.notification_service.config.LocalDateDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;
import lombok.ToString;
import java.time.LocalDate;

@Data
@ToString
public class ProjectEvent {
    private Long projectId;
    private String projectName;
    
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate startDate;
    
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate endDate;
}