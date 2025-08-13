package com.app.task_service.listener;

import com.app.task_service.event.TaskCreationFailedEvent;
import com.app.task_service.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskCreationFailedEventListener {

    private final TaskService taskService;

    @KafkaListener(
        topics = "sprint-creation-failed-topic",
        groupId = "task-service-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleTaskCreationFailedEvent(TaskCreationFailedEvent event, Acknowledgment acknowledgment) {
        log.info("TaskCreationFailedEvent alındı: {}", event);
        try {
            taskService.deleteTask(Long.valueOf(event.getTaskId()));
            log.info("Task başarıyla silindi. TaskId: {}", event.getTaskId());
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Task silinirken hata oluştu. TaskId: {}", event.getTaskId(), e);
            // Hata durumunda acknowledge etmiyoruz, mesaj yeniden işlenecek
        }
    }
}