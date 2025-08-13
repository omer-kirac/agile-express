package com.app.websocket_server.controller;

import com.app.websocket_server.model.Task;
import com.app.websocket_server.model.TaskStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final SimpMessagingTemplate messagingTemplate;
    private long taskIdCounter = 1;

    public TestController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("/send-test-task")
    public Task sendTestTask() {
        Task testTask = new Task(
            taskIdCounter++,
            "Test Task " + taskIdCounter,
            "Bu bir test task açıklamasıdır",
            1L,
            TaskStatus.IN_PROGRESS,
            5L
        );
        
        messagingTemplate.convertAndSend("/topic/tasks", testTask);
        return testTask;
    }
} 