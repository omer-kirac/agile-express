package com.app.search_service.service;

import com.app.search_service.document.ProjectDocument;
import com.app.search_service.document.TaskDocument;
import com.app.search_service.repository.ProjectRepository;
import com.app.search_service.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectSearchService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public void indexProject(ProjectDocument projectDocument) {
        log.info("Indexing project: {}", projectDocument);
        projectRepository.save(projectDocument);
    }

    public List<TaskDocument> searchTasksByProjectName(String projectName) {
        List<ProjectDocument> projects = projectRepository.findByProjectNameContaining(projectName);
        List<Long> projectIds = projects.stream()
                .map(ProjectDocument::getProjectId)
                .collect(Collectors.toList());
        
        if (projectIds.isEmpty()) {
            return List.of();
        }


        return taskRepository.findByProjectIdIn(projectIds);
    }
} 