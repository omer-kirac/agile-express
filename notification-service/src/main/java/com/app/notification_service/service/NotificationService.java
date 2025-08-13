package com.app.notification_service.service;

import com.app.notification_service.entity.NotificationProject;
import com.app.notification_service.entity.NotificationSprint;
import com.app.notification_service.model.ProjectEvent;
import com.app.notification_service.model.SprintCreatedEvent;
import com.app.notification_service.repository.NotificationProjectRepository;
import com.app.notification_service.repository.NotificationSprintRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationProjectRepository projectRepository;
    private final NotificationSprintRepository sprintRepository;
    private final SprintEndNotificationService sprintEndNotificationService;

    public long getProjectRemainingDays(Long projectId) {
        return projectRepository.findByProjectId(projectId)
                .map(notification -> ChronoUnit.DAYS.between(LocalDate.now(), notification.getEndDate()))
                .orElseThrow(() -> new RuntimeException("Proje bildirimi bulunamadı: " + projectId));
    }

    public long getSprintRemainingDays(Long sprintId) {
        return sprintRepository.findBySprintId(sprintId)
                .map(notification -> ChronoUnit.DAYS.between(LocalDate.now(), notification.getEndDate()))
                .orElseThrow(() -> new RuntimeException("Sprint bildirimi bulunamadı: " + sprintId));
    }

    public NotificationProject createProjectNotification(ProjectEvent event) {
        NotificationProject notification = new NotificationProject();
        notification.setId(event.getProjectId());
        notification.setName(event.getProjectName());
        notification.setStartDate(event.getStartDate());
        notification.setEndDate(event.getEndDate());
        notification.setProjectId(event.getProjectId());
        return projectRepository.save(notification);
    }

    public NotificationSprint createSprintNotification(SprintCreatedEvent event) {
        NotificationSprint notification = new NotificationSprint();
        notification.setId(event.getSprintId());
        notification.setName(event.getSprintName());
        notification.setStartDate(event.getStartDate());
        notification.setEndDate(event.getEndDate());
        notification.setSprintId(event.getSprintId());
        

        sprintEndNotificationService.scheduleSprintEndNotification(event);
        
        return sprintRepository.save(notification);
    }

    public NotificationProject createProjectNotification(NotificationProject project) {
        return projectRepository.save(project);
    }

    public NotificationSprint createSprintNotification(NotificationSprint sprint) {
        return sprintRepository.save(sprint);
    }
}