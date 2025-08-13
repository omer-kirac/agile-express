package com.app.sprint_service.config;

import com.app.sprint_service.event.SprintCreatedEvent;
import com.app.sprint_service.event.SprintDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SprintEventPublisher {

    private final KafkaTemplate<Long, SprintCreatedEvent> sprintCreatedKafkaTemplate;
    private final KafkaTemplate<Long, SprintDeletedEvent> sprintDeletedKafkaTemplate;

    private static final String SPRINT_CREATED_TOPIC = "sprint-created-topic";
    private static final String SPRINT_DELETED_TOPIC = "sprint-deleted-topic";

    public void publishSprintCreatedEvent(SprintCreatedEvent event) {
        log.info("SprintCreatedEvent yayınlanıyor - SprintId: {}, ProjectId: {}, SprintName: {}, StartDate: {}, EndDate: {}", 
                event.getSprintId(), event.getProjectId(), event.getSprintName(), event.getStartDate(), event.getEndDate());
                
        sprintCreatedKafkaTemplate.send(SPRINT_CREATED_TOPIC, event.getSprintId(), event)
                .whenComplete((success, failure) -> {
                    if (failure == null) {
                        log.info("SprintCreatedEvent başarıyla yayınlandı - SprintId: {}", event.getSprintId());
                    } else {
                        log.error("SprintCreatedEvent yayınlanırken hata oluştu - SprintId: {}, Error: {}", 
                                event.getSprintId(), failure.getMessage());
                    }
                });
    }

    public void publishSprintDeletedEvent(SprintDeletedEvent event) {
        log.info("SprintDeletedEvent yayınlanıyor - SprintId: {}",
                event.getSprintId());
                
        sprintDeletedKafkaTemplate.send(SPRINT_DELETED_TOPIC, event.getSprintId(), event)
                .whenComplete((success, failure) -> {
                    if (failure == null) {
                        log.info("SprintDeletedEvent başarıyla yayınlandı - SprintId: {}", event.getSprintId());
                    } else {
                        log.error("SprintDeletedEvent yayınlanırken hata oluştu - SprintId: {}, Error: {}", 
                                event.getSprintId(), failure.getMessage());
                    }
                });
    }
}
