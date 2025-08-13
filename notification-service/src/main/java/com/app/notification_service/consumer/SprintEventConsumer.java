package com.app.notification_service.consumer;

import com.app.notification_service.model.SprintCreatedEvent;
import com.app.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SprintEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(
        topics = "sprint-created-topic", 
        groupId = "notification-service-group",
        containerFactory = "sprintKafkaListenerContainerFactory"
    )
    public void handleSprintEvent(SprintCreatedEvent event) {
        notificationService.createSprintNotification(event);
    }
}