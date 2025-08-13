package com.app.sprint_service.service;

import com.app.sprint_service.config.SprintEventPublisher;
import com.app.sprint_service.enums.SprintStatus;
import com.app.sprint_service.event.SprintCreatedEvent;
import com.app.sprint_service.exception.BusinessException;
import com.app.sprint_service.exception.ResourceNotFoundException;
import com.app.sprint_service.exception.ValidationException;
import com.app.sprint_service.model.Sprint;
import com.app.sprint_service.repository.SprintRepository;
import com.app.sprint_service.repository.TaskStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SprintServiceTest {

    @Mock
    private SprintRepository sprintRepository;

    @Mock
    private SprintEventPublisher sprintEventPublisher;

    @Mock
    private TaskStatusRepository taskStatusRepository;

    @InjectMocks
    private SprintService sprintService;

    private Sprint testSprint;
    private final Long PROJECT_ID = 1L;
    private final Long SPRINT_ID = 1L;

    @BeforeEach
    void setUp() {
        testSprint = new Sprint();
        testSprint.setId(SPRINT_ID);
        testSprint.setSprintName("Test Sprint");
        testSprint.setProjectId(PROJECT_ID);
        testSprint.setStartDate(LocalDate.now());
        testSprint.setEndDate(LocalDate.now().plusDays(14));
        testSprint.setStatus(SprintStatus.PLANNED);
        testSprint.setCreatedAt(LocalDateTime.now());
        testSprint.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void getSprintById_WhenSprintExists_ShouldReturnSprint() {
        // Arrange
        when(sprintRepository.findById(SPRINT_ID)).thenReturn(Optional.of(testSprint));

        // Act
        Sprint result = sprintService.getSprintById(SPRINT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(SPRINT_ID, result.getId());
        assertEquals("Test Sprint", result.getSprintName());
        verify(sprintRepository).findById(SPRINT_ID);
    }

    @Test
    void getSprintById_WhenSprintDoesNotExist_ShouldThrowException() {
        // Arrange
        when(sprintRepository.findById(SPRINT_ID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> 
            sprintService.getSprintById(SPRINT_ID)
        );
        verify(sprintRepository).findById(SPRINT_ID);
    }

    @Test
    void createSprint_WhenValidData_ShouldCreateSuccessfully() {
        // Arrange
        when(sprintRepository.findByProjectIdAndSprintName(PROJECT_ID, testSprint.getSprintName()))
            .thenReturn(Optional.empty());
        when(sprintRepository.save(any(Sprint.class))).thenReturn(testSprint);
        doNothing().when(sprintEventPublisher).publishSprintCreatedEvent(any(SprintCreatedEvent.class));

        // Act
        Sprint result = sprintService.createSprint(testSprint, PROJECT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(SPRINT_ID, result.getId());
        assertEquals("Test Sprint", result.getSprintName());
        verify(sprintRepository).save(any(Sprint.class));
        verify(sprintEventPublisher).publishSprintCreatedEvent(any(SprintCreatedEvent.class));
    }

    @Test
    void createSprint_WhenDuplicateSprintName_ShouldThrowException() {
        // Arrange
        when(sprintRepository.findByProjectIdAndSprintName(PROJECT_ID, testSprint.getSprintName()))
            .thenReturn(Optional.of(testSprint));

        // Act & Assert
        assertThrows(BusinessException.class, () -> 
            sprintService.createSprint(testSprint, PROJECT_ID)
        );
        verify(sprintRepository, never()).save(any(Sprint.class));
    }

    @Test
    void createSprint_WhenInvalidDateRange_ShouldThrowException() {
        // Arrange
        testSprint.setStartDate(LocalDate.now().plusDays(14));
        testSprint.setEndDate(LocalDate.now());

        // Act & Assert
        assertThrows(ValidationException.class, () -> 
            sprintService.createSprint(testSprint, PROJECT_ID)
        );
        verify(sprintRepository, never()).save(any(Sprint.class));
    }

    @Test
    void updateSprint_WhenValidData_ShouldUpdateSuccessfully() {
        // Arrange
        Sprint updatedSprint = new Sprint();
        updatedSprint.setSprintName("Updated Sprint");
        updatedSprint.setStatus(SprintStatus.IN_PROGRESS);

        when(sprintRepository.findById(SPRINT_ID)).thenReturn(Optional.of(testSprint));
        when(sprintRepository.findByProjectIdAndSprintName(PROJECT_ID, "Updated Sprint"))
            .thenReturn(Optional.empty());
        when(sprintRepository.save(any(Sprint.class))).thenReturn(testSprint);

        // Act
        Sprint result = sprintService.updateSprint(SPRINT_ID, updatedSprint);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Sprint", result.getSprintName());
        assertEquals(SprintStatus.IN_PROGRESS, result.getStatus());
        verify(sprintRepository).save(any(Sprint.class));
    }

    @Test
    void deleteSprint_WhenSprintExists_ShouldDeleteSuccessfully() {
        // Arrange
        when(sprintRepository.findById(SPRINT_ID)).thenReturn(Optional.of(testSprint));
        doNothing().when(taskStatusRepository).deleteBySprintId(SPRINT_ID);
        doNothing().when(sprintRepository).delete(testSprint);

        // Act
        sprintService.deleteSprint(SPRINT_ID);

        // Assert
        verify(taskStatusRepository).deleteBySprintId(SPRINT_ID);
        verify(sprintRepository).delete(testSprint);
    }

    @Test
    void getSprintsByProjectId_ShouldReturnSprintList() {
        // Arrange
        List<Sprint> sprints = Arrays.asList(testSprint);
        when(sprintRepository.findByProjectId(PROJECT_ID)).thenReturn(sprints);

        // Act
        List<Sprint> result = sprintService.getSprintsByProjectId(PROJECT_ID);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(SPRINT_ID, result.get(0).getId());
        verify(sprintRepository).findByProjectId(PROJECT_ID);
    }
}
