package com.app.project_service.service;

import com.app.project_service.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectTimestampService {

    private final ProjectRepository projectRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProjectTimestamp(Long projectId) {
        try {
            projectRepository.findById(projectId).ifPresent(project -> {
                project.setUpdatedAt(LocalDateTime.now());
                projectRepository.save(project);
            });
        } catch (Exception e) {
            log.warn("Project timestamp güncellenirken hata: {}", e.getMessage());
        }
    }
}
