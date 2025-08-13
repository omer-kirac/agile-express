package com.app.notification_service.consumer;

import com.app.notification_service.model.ProjectEvent;
import com.app.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "project-events-topic", groupId = "notification-service-group")
    public void handleProjectEvent(ProjectEvent event) {
        notificationService.createProjectNotification(event);
    }
}