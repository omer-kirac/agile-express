package com.app.sprint_service.service;

import com.app.sprint_service.config.TaskEventPublisher;
import com.app.sprint_service.enums.TaskType;
import com.app.sprint_service.event.TaskCreatedEvent;
import com.app.sprint_service.event.TaskCreationFailedEvent;
import com.app.sprint_service.event.TaskDeletedEvent;
import com.app.sprint_service.model.Sprint;
import com.app.sprint_service.model.TaskStatus;
import com.app.sprint_service.repository.SprintRepository;
import com.app.sprint_service.repository.TaskStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskEventConsumerService {

    private final TaskStatusRepository taskStatusRepository;
    private final SprintRepository sprintRepository;
    private final TaskEventPublisher taskEventPublisher;

    @KafkaListener(topics = "task-created-topic", groupId = "sprint-service-group")
    @Transactional
    public void handleTaskCreatedEvent(
            @Payload TaskCreatedEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        try {
            log.info("TaskCreatedEvent alındı - Topic: {}, Partition: {}, Offset: {}, TaskId: {}, SprintId: {}", 
                    topic, partition, offset, event.getTaskId(), event.getSprintId());


            if (event.getTaskId() == null || event.getSprintId() == null) {
                String reason = "TaskCreatedEvent'de eksik veriler";
                log.error(reason + " - TaskId: {}, SprintId: {}", 
                        event.getTaskId(), event.getSprintId());
                
                publishTaskCreationFailedEvent(event, reason);
                return;
            }


            Sprint sprint = sprintRepository.findById(event.getSprintId())
                    .orElse(null);

            if (sprint == null) {
                String reason = "Belirtilen Sprint bulunamadı";
                log.error(reason + " - SprintId: {}", event.getSprintId());
                
                publishTaskCreationFailedEvent(event, reason);
                return;
            }

            processTaskCreation(event);

        } catch (Exception e) {
            String reason = "TaskCreatedEvent işlenirken beklenmeyen hata: " + e.getMessage();
            log.error(reason + " - Topic: {}, Partition: {}, Offset: {}, TaskId: {}, SprintId: {}", 
                    topic, partition, offset, event.getTaskId(), event.getSprintId());
            
            publishTaskCreationFailedEvent(event, reason);
            throw e; // Kafka retry mekanizması için exception'ı yeniden fırlat
        }
    }

    private void processTaskCreation(TaskCreatedEvent event) {
        try {

            Optional<TaskStatus> existingStatus = taskStatusRepository.findBySprintIdAndTaskId(
                    event.getSprintId(),
                    event.getTaskId()
            );

            if (existingStatus.isPresent()) {
                log.info("Task zaten bu sprint'te mevcut: taskId={}, sprintId={}, taskType={}", 
                        event.getTaskId(), event.getSprintId(), existingStatus.get().getTaskType());
                return;
            }


            TaskStatus taskStatus = new TaskStatus(
                    event.getSprintId(),
                    event.getTaskId(),
                    TaskType.BACKLOG
            );


            taskStatusRepository.save(taskStatus);
            
            log.info("Task BACKLOG olarak sprint'e eklendi: taskId={}, sprintId={}", 
                    event.getTaskId(), event.getSprintId());

        } catch (Exception e) {
            String reason = "Task sprint'e eklenirken veritabanı hatası oluştu: " + e.getMessage();
            log.error(reason);
            
            publishTaskCreationFailedEvent(event, reason);
            throw e; // Transaction'ı rollback etmek için yeniden fırlat
        }
    }

    private void publishTaskCreationFailedEvent(TaskCreatedEvent originalEvent, String reason) {
        TaskCreationFailedEvent failedEvent = new TaskCreationFailedEvent(
            originalEvent.getTaskId(),
            originalEvent.getSprintId(),
            reason
        );
        taskEventPublisher.publishTaskCreationFailedEvent(failedEvent);
    }

    @KafkaListener(topics = "task-deleted-topic", groupId = "sprint-service-group", containerFactory = "taskDeletedListenerContainerFactory")
    @Transactional
    public void handleTaskDeletedEvent(
            @Payload TaskDeletedEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        try {
            log.info("TaskDeletedEvent alındı - Topic: {}, Partition: {}, Offset: {}, TaskId: {}, SprintId: {}", 
                    topic, partition, offset, event.getTaskId(), event.getSprintId());

            if (event.getTaskId() == null || event.getSprintId() == null) {
                log.error("TaskDeletedEvent'de eksik veriler - TaskId: {}, SprintId: {}", 
                        event.getTaskId(), event.getSprintId());
                return;
            }

            taskStatusRepository.deleteBySprintIdAndTaskId(event.getSprintId(), event.getTaskId());
            log.info("Task sprint'ten silindi: taskId={}, sprintId={}", 
                    event.getTaskId(), event.getSprintId());

        } catch (Exception e) {
            log.error("TaskDeletedEvent işlenirken beklenmeyen hata: {} - Topic: {}, Partition: {}, Offset: {}, TaskId: {}, SprintId: {}", 
                    e.getMessage(), topic, partition, offset, event.getTaskId(), event.getSprintId());
            throw e;
        }
    }
} 