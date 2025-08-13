package com.app.sprint_service.config;

import com.app.sprint_service.event.TaskCreationFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TaskEventPublisher {

    private final KafkaTemplate<Long, TaskCreationFailedEvent> taskEventKafkaTemplate;
    private static final String TASK_CREATION_FAILED_TOPIC = "task-creation-failed-topic";

    public void publishTaskCreationFailedEvent(TaskCreationFailedEvent event) {
        log.info("TaskCreationFailedEvent yayınlanıyor - TaskId: {}, SprintId: {}, Reason: {}", 
                event.getTaskId(), event.getSprintId(), event.getReason());
        
        taskEventKafkaTemplate.send(TASK_CREATION_FAILED_TOPIC, event.getTaskId(), event)
                .whenComplete((success, failure) -> {
                    if (failure == null) {
                        log.info("TaskCreationFailedEvent başarıyla yayınlandı - TaskId: {}", event.getTaskId());
                    } else {
                        log.error("TaskCreationFailedEvent yayınlanırken hata oluştu - TaskId: {}, Error: {}", 
                                event.getTaskId(), failure.getMessage());
                    }
                });
    }
}