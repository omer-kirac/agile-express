package com.app.notification_service.service;

import com.app.notification_service.entity.NotificationProject;
import com.app.notification_service.entity.NotificationSprint;
import com.app.notification_service.model.ProjectEvent;
import com.app.notification_service.model.SprintCreatedEvent;
import com.app.notification_service.repository.NotificationProjectRepository;
import com.app.notification_service.repository.NotificationSprintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationProjectRepository projectRepository;

    @Mock
    private NotificationSprintRepository sprintRepository;

    @Mock
    private SprintEndNotificationService sprintEndNotificationService;

    @InjectMocks
    private NotificationService notificationService;

    private ProjectEvent projectEvent;
    private SprintCreatedEvent sprintEvent;
    private NotificationProject notificationProject;
    private NotificationSprint notificationSprint;

    @BeforeEach
    void setUp() {
        // Test verilerini hazırla
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(14);

        projectEvent = new ProjectEvent();
        projectEvent.setProjectId(1L);
        projectEvent.setProjectName("Test Projesi");
        projectEvent.setStartDate(startDate);
        projectEvent.setEndDate(endDate);

        sprintEvent = new SprintCreatedEvent();
        sprintEvent.setSprintId(1L);
        sprintEvent.setSprintName("Test Sprint");
        sprintEvent.setStartDate(startDate);
        sprintEvent.setEndDate(endDate);

        notificationProject = new NotificationProject();
        notificationProject.setProjectId(1L);
        notificationProject.setName("Test Projesi");
        notificationProject.setStartDate(startDate);
        notificationProject.setEndDate(endDate);

        notificationSprint = new NotificationSprint();
        notificationSprint.setSprintId(1L);
        notificationSprint.setName("Test Sprint");
        notificationSprint.setStartDate(startDate);
        notificationSprint.setEndDate(endDate);
    }

    @Test
    void getProjectRemainingDays_ShouldReturnDays() {
        when(projectRepository.findByProjectId(1L)).thenReturn(Optional.of(notificationProject));

        long remainingDays = notificationService.getProjectRemainingDays(1L);

        assertEquals(14, remainingDays);
        verify(projectRepository).findByProjectId(1L);
    }

    @Test
    void getProjectRemainingDays_ShouldThrowException_WhenProjectNotFound() {
        when(projectRepository.findByProjectId(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> notificationService.getProjectRemainingDays(1L));
        verify(projectRepository).findByProjectId(1L);
    }

    @Test
    void getSprintRemainingDays_ShouldReturnDays() {
        when(sprintRepository.findBySprintId(1L)).thenReturn(Optional.of(notificationSprint));

        long remainingDays = notificationService.getSprintRemainingDays(1L);

        assertEquals(14, remainingDays);
        verify(sprintRepository).findBySprintId(1L);
    }

    @Test
    void getSprintRemainingDays_ShouldThrowException_WhenSprintNotFound() {
        when(sprintRepository.findBySprintId(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> notificationService.getSprintRemainingDays(1L));
        verify(sprintRepository).findBySprintId(1L);
    }

    @Test
    void createProjectNotification_FromEvent_ShouldSaveAndReturnNotification() {
        when(projectRepository.save(any(NotificationProject.class))).thenReturn(notificationProject);

        NotificationProject result = notificationService.createProjectNotification(projectEvent);

        assertNotNull(result);
        assertEquals(projectEvent.getProjectId(), result.getProjectId());
        assertEquals(projectEvent.getProjectName(), result.getName());
        verify(projectRepository).save(any(NotificationProject.class));
    }

    @Test
    void createSprintNotification_FromEvent_ShouldSaveAndReturnNotification() {
        when(sprintRepository.save(any(NotificationSprint.class))).thenReturn(notificationSprint);
        doNothing().when(sprintEndNotificationService).scheduleSprintEndNotification(any(SprintCreatedEvent.class));

        NotificationSprint result = notificationService.createSprintNotification(sprintEvent);

        assertNotNull(result);
        assertEquals(sprintEvent.getSprintId(), result.getSprintId());
        assertEquals(sprintEvent.getSprintName(), result.getName());
        verify(sprintRepository).save(any(NotificationSprint.class));
        verify(sprintEndNotificationService).scheduleSprintEndNotification(sprintEvent);
    }

    @Test
    void createProjectNotification_FromEntity_ShouldSaveAndReturnNotification() {
        when(projectRepository.save(any(NotificationProject.class))).thenReturn(notificationProject);

        NotificationProject result = notificationService.createProjectNotification(notificationProject);

        assertNotNull(result);
        assertEquals(notificationProject.getProjectId(), result.getProjectId());
        assertEquals(notificationProject.getName(), result.getName());
        verify(projectRepository).save(notificationProject);
    }

    @Test
    void createSprintNotification_FromEntity_ShouldSaveAndReturnNotification() {
        when(sprintRepository.save(any(NotificationSprint.class))).thenReturn(notificationSprint);

        NotificationSprint result = notificationService.createSprintNotification(notificationSprint);

        assertNotNull(result);
        assertEquals(notificationSprint.getSprintId(), result.getSprintId());
        assertEquals(notificationSprint.getName(), result.getName());
        verify(sprintRepository).save(notificationSprint);
    }
}
