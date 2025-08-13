package com.app.notification_service.client;

import com.app.notification_service.config.FeignConfig;
import com.app.notification_service.model.ProjectManagerInfoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "project-service", url = "http://localhost:8084", configuration = FeignConfig.class)
public interface ProjectServiceClient {

    @GetMapping("/api/v1/projects/{projectId}/manager-info")
    ProjectManagerInfoResponse getProjectManagerInfo(@PathVariable Long projectId);
}