package com.app.notification_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectManagerInfoResponse {
    private Long projectManagerId;
    private Long teamLeaderId;
}