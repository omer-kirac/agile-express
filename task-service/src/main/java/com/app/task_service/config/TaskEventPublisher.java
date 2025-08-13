package com.app.task_service.config;

import com.app.task_service.event.TaskCreatedEvent;
import com.app.task_service.event.TaskEvent;
import com.app.task_service.event.TaskDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskEventPublisher {

    private final KafkaTemplate<Long, TaskCreatedEvent> kafkaTemplate;
    private final KafkaTemplate<String, TaskEvent> taskEventKafkaTemplate;
    private final KafkaTemplate<Long, TaskDeletedEvent> taskDeletedEventKafkaTemplate;

    public void publishSprintCreatedEvent(TaskCreatedEvent event) {
        kafkaTemplate.send("task-created-topic", event.getTaskId(), event);
    }

    public void publishTaskEvent(Long taskId, TaskEvent event) {
        taskEventKafkaTemplate.send("task-events-topic", String.valueOf(taskId), event);
    }

    public void publishTaskDeletedEvent(TaskDeletedEvent event) {
        taskDeletedEventKafkaTemplate.send("task-deleted-topic", event.getTaskId(), event);
    }
}
