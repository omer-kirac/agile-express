package com.app.project_service.config;

import com.app.project_service.event.ProjectEvent;
import com.app.project_service.event.ProjectDeletedEvent;
import com.app.project_service.exception.EventPublishException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProjectEventPublisher {

    private final KafkaTemplate<String, ProjectEvent> projectEventKafkaTemplate;
    private final KafkaTemplate<String, ProjectDeletedEvent> projectDeletedEventKafkaTemplate;
    private static final String PROJECT_TOPIC = "project-events-topic";
    private static final String PROJECT_DELETED_TOPIC = "project-deleted-events-topic";

    public void publishProjectEvent(ProjectEvent event) {
        try {
            projectEventKafkaTemplate.send(PROJECT_TOPIC, event.getProjectId().toString(), event);
        } catch (Exception e) {
            throw new EventPublishException("Proje olayı yayınlanırken hata oluştu", e);
        }
    }

    public void publishProjectDeletedEvent(ProjectDeletedEvent event) {
        try {
            projectDeletedEventKafkaTemplate.send(PROJECT_DELETED_TOPIC, event.getProjectId().toString(), event);
        } catch (Exception e) {
            throw new EventPublishException("Proje silme olayı yayınlanırken hata oluştu", e);
        }
    }
}
