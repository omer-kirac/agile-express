package com.app.task_service.consumer;

import com.app.task_service.event.TaskCreationFailedEvent;
import com.app.task_service.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskCreationFailedEventConsumer {

    private final TaskService taskService;

    @KafkaListener(
            topics = "task-creation-failed-topic",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(TaskCreationFailedEvent event, Acknowledgment acknowledgment) {
        try {
            log.info("TaskCreationFailedEvent alındı: taskId={}, sprintId={}, reason={}", 
                    event.getTaskId(), event.getSprintId(), event.getReason());

            taskService.deleteTask(Long.valueOf(event.getTaskId()));
            
            log.info("Task başarıyla silindi: taskId={}", event.getTaskId());
            acknowledgment.acknowledge();
            
        } catch (NumberFormatException e) {
            log.error("Geçersiz task ID formatı: {}", event.getTaskId(), e);
            // ID formatı geçersiz olduğunda mesajı acknowledge ediyoruz çünkü tekrar deneme anlamsız olacaktır
            acknowledgment.acknowledge();
            
        } catch (Exception e) {
            log.error("Task silinirken hata oluştu: taskId={}", event.getTaskId(), e);
            // Diğer hatalarda mesajı acknowledge etmiyoruz, böylece yeniden işlenebilir
        }
    }
}