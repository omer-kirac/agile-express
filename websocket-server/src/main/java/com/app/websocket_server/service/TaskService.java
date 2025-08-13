package com.app.websocket_server.service;

import com.app.websocket_server.event.TaskEvent;
import com.app.websocket_server.model.Task;
import com.app.websocket_server.exception.TaskProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    private final SimpMessagingTemplate messagingTemplate;

    public TaskService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = "task-events-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeTask(TaskEvent taskEvent) {
        try {
            logger.info("TaskEvent alındı: {}", taskEvent);
            
            if (taskEvent == null) {
                logger.error("Alınan taskEvent null!");
                return;
            }


            if (taskEvent.getTaskId() == null || taskEvent.getTitle() == null || taskEvent.getSprintId() == null) {
                logger.error("Geçersiz taskEvent formatı: {}", taskEvent);
                return;
            }

            // Sprint bazlı topic'e gönder
            String sprintTopic = String.format("/topic/sprints/%d/tasks", taskEvent.getSprintId());
            messagingTemplate.convertAndSend(sprintTopic, taskEvent);
            logger.info("Task sprint topic'e gönderildi: {}", sprintTopic);

            // Spesifik task topic'ine gönder
            String taskTopic = String.format("/topic/sprints/%d/tasks/%d", taskEvent.getSprintId(), taskEvent.getTaskId());
            messagingTemplate.convertAndSend(taskTopic, taskEvent);
            logger.info("Task spesifik topic'e gönderildi: {}", taskTopic);

            // Eğer task bir kullanıcıya atanmışsa, kullanıcı özel topic'ine gönder
            if (taskEvent.getAssigneeId() != null) {
                String userTopic = String.format("/user/%d/sprints/%d/tasks", taskEvent.getAssigneeId(), taskEvent.getSprintId());
                messagingTemplate.convertAndSend(userTopic, taskEvent);
                logger.info("Task kullanıcı topic'ine gönderildi: {}", userTopic);
            }
            
        } catch (Exception e) {
            throw new TaskProcessingException("TaskEvent işlenirken hata oluştu. TaskEvent: " + taskEvent, e);
        }
    }
}