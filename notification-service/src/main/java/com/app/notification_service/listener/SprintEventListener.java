package com.app.notification_service.listener;

import com.app.notification_service.model.SprintCreatedEvent;
import com.app.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SprintEventListener {

    private final NotificationService notificationService;

    @KafkaListener(
        topics = "sprint-events",
        groupId = "notification-service-sprint-group",
        containerFactory = "sprintKafkaListenerContainerFactory"
    )
    public void handleSprintCreatedEvent(SprintCreatedEvent event) {
        log.info("Sprint etkinliği alındı: {}", event);

    }
}