package com.app.search_service.service;

import com.app.search_service.document.TaskDocument;
import com.app.search_service.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskSearchService {

    private final TaskRepository taskRepository;

    public void indexTask(TaskDocument taskDocument) {
        log.info("Indexing task: {}", taskDocument);
        taskRepository.save(taskDocument);
    }

    public List<TaskDocument> searchTasks(String searchTerm) {
        return taskRepository.findByTitleContainingOrDescriptionContainingOrAssigneeNameContaining(searchTerm, searchTerm, searchTerm);
    }
} 