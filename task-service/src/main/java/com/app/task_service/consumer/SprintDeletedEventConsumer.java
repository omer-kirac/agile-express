package com.app.task_service.consumer;

import com.app.task_service.event.SprintDeletedEvent;
import com.app.task_service.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SprintDeletedEventConsumer {

    private final TaskService taskService;

    @KafkaListener(
        topics = "sprint-deleted-topic",
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "sprintDeletedKafkaListenerContainerFactory"
    )
    public void consume(SprintDeletedEvent event) {
        log.info("Sprint silindi eventi alındı. Sprint ID: {}, Sprint Name: {}", event.getSprintId(), event.getSprintName());
        
        if (event.getTaskIds() != null && !event.getTaskIds().isEmpty()) {
            event.getTaskIds().forEach(taskId -> {
                try {
                    if (taskService.existsById(taskId)) {
                        taskService.deleteTask(taskId);
                        log.info("Task başarıyla silindi. Task ID: {}", taskId);
                    } else {
                        log.info("Task zaten silinmiş veya mevcut değil. Task ID: {}", taskId);
                    }
                } catch (Exception e) {
                    log.error("Task silinirken hata oluştu. Task ID: {}, Hata: {}", taskId, e.getMessage());
                }
            });
        }
    }
}