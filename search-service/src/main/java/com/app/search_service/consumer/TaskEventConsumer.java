package com.app.search_service.consumer;

import com.app.search_service.document.TaskDocument;
import com.app.search_service.event.TaskEvent;
import com.app.search_service.service.BurndownService;
import com.app.search_service.service.TaskSearchService;
import com.app.search_service.client.UserClient;
import com.app.search_service.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskEventConsumer {

    private final TaskSearchService taskSearchService;
    private final UserClient userClient;
    private final BurndownService burndownService;

    @KafkaListener(
        topics = "task-events-topic",
        groupId = "search-service-group",
        containerFactory = "taskKafkaListenerContainerFactory"
    )
    public void consume(TaskEvent taskEvent) {
        log.info("Received task event: {}", taskEvent);
        
        TaskDocument taskDocument = new TaskDocument();
        taskDocument.setTaskId(taskEvent.getTaskId());
        taskDocument.setTitle(taskEvent.getTitle());
        taskDocument.setDescription(taskEvent.getDescription());
        taskDocument.setAssigneeId(taskEvent.getAssigneeId());
        
        if (taskEvent.getAssigneeId() != null) {
            try {
                User assignee = userClient.getUserById(taskEvent.getAssigneeId());
                taskDocument.setAssigneeName(assignee.getFirstName() + " " + assignee.getLastName());
            } catch (Exception e) {
                log.error("Error fetching user details for assigneeId: {}", taskEvent.getAssigneeId(), e);
                taskDocument.setAssigneeName("Unknown User");
            }
        }
        
        taskDocument.setStatus(taskEvent.getStatus());
        taskDocument.setStoryPoints(taskEvent.getStoryPoints());
        taskDocument.setProjectId(taskEvent.getProjectId());
        taskDocument.setSprintId(taskEvent.getSprintId());

        // Önce burndown verisi oluştur (yeni task kontrolü için)
        burndownService.processBurndownData(taskEvent);
        // Sonra task'i indexle
        taskSearchService.indexTask(taskDocument);
    }
} 