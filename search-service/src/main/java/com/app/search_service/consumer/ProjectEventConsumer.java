package com.app.search_service.consumer;

import com.app.search_service.document.ProjectDocument;
import com.app.search_service.event.ProjectEvent;
import com.app.search_service.service.ProjectSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProjectEventConsumer {

    private final ProjectSearchService projectSearchService;

    @KafkaListener(
        topics = "project-events-topic",
        groupId = "search-service-group",
        containerFactory = "projectKafkaListenerContainerFactory"
    )
    public void consume(ProjectEvent projectEvent) {
        log.info("Received project event: {}", projectEvent);
        
        ProjectDocument projectDocument = new ProjectDocument();
        projectDocument.setProjectId(projectEvent.getProjectId());
        projectDocument.setProjectName(projectEvent.getProjectName());

        projectSearchService.indexProject(projectDocument);
    }
}
