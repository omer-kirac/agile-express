package com.app.task_service.service;

import com.app.task_service.config.TaskEventPublisher;
import com.app.task_service.dto.TaskUpdateRequest;
import com.app.task_service.enums.TaskStatus;
import com.app.task_service.event.TaskCreatedEvent;
import com.app.task_service.event.TaskEvent;
import com.app.task_service.exception.BusinessLogicException;
import com.app.task_service.model.Task;
import com.app.task_service.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskEventPublisher taskEventPublisher;

    @InjectMocks
    private TaskService taskService;

    private Task task;
    private TaskUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        task = new Task();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setDescription("Test Description");
        task.setProjectId(1L);
        task.setSprintId(1L);
        task.setAssigneeId(1L);
        task.setStatus(TaskStatus.BACKLOG);
        task.setStoryPoints(5L);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        updateRequest = new TaskUpdateRequest();
        updateRequest.setTitle("Updated Task");
        updateRequest.setDescription("Updated Description");
        updateRequest.setAssigneeId(2L);
        updateRequest.setStoryPoints(8L);
    }

    @Test
    void getTasksBySprintId_ShouldReturnTaskList() {
        // Arrange
        List<Task> expectedTasks = Arrays.asList(task);
        when(taskRepository.findBySprintId(1L)).thenReturn(expectedTasks);

        // Act
        List<Task> actualTasks = taskService.getTasksBySprintId(1L);

        // Assert
        assertEquals(expectedTasks, actualTasks);
        verify(taskRepository).findBySprintId(1L);
    }

    @Test
    void createTask_ShouldCreateAndReturnTask() {
        // Arrange
        when(taskRepository.existsByTitleAndProjectId(task.getTitle(), task.getProjectId())).thenReturn(false);
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // Act
        Task createdTask = taskService.createTask(task, 1L, 1L);

        // Assert
        assertNotNull(createdTask);
        assertEquals(task.getTitle(), createdTask.getTitle());
        assertEquals(TaskStatus.BACKLOG, createdTask.getStatus());
        verify(taskRepository).save(any(Task.class));
        verify(taskEventPublisher).publishSprintCreatedEvent(any(TaskCreatedEvent.class));
        verify(taskEventPublisher).publishTaskEvent(any(Long.class), any(TaskEvent.class));
    }

    @Test
    void createTask_WhenTaskExists_ShouldThrowException() {
        // Arrange
        when(taskRepository.existsByTitleAndProjectId(task.getTitle(), task.getProjectId())).thenReturn(true);

        // Act & Then
        assertThrows(BusinessLogicException.class, () -> 
            taskService.createTask(task, 1L, 1L)
        );
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void updateTask_ShouldUpdateAndReturnTask() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.existsByTitleAndProjectId(updateRequest.getTitle(), task.getProjectId())).thenReturn(false);
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // Act
        Task updatedTask = taskService.updateTask(1L, updateRequest);

        // Assert
        assertNotNull(updatedTask);
        verify(taskRepository).save(any(Task.class));
        verify(taskEventPublisher).publishTaskEvent(any(Long.class), any(TaskEvent.class));
    }

    @Test
    void updateTaskStatus_ShouldUpdateStatusAndReturnTask() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // Act
        Task updatedTask = taskService.updateTaskStatus(1L, TaskStatus.IN_PROGRESS, 1L, true);

        // Assert
        assertNotNull(updatedTask);
        assertEquals(TaskStatus.IN_PROGRESS, updatedTask.getStatus());
        verify(taskRepository).save(any(Task.class));
        verify(taskEventPublisher).publishTaskEvent(any(Long.class), any(TaskEvent.class));
    }

    @Test
    void updateTaskStatus_WhenUnauthorized_ShouldThrowException() {
        // Arrange
        task.setAssigneeId(2L); // Different from userId
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        // Act & Then
        assertThrows(BusinessLogicException.class, () ->
            taskService.updateTaskStatus(1L, TaskStatus.IN_PROGRESS, 1L, true)
        );
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void deleteTask_ShouldDeleteTask() {
        // Arrange
        when(taskRepository.existsById(1L)).thenReturn(true);

        // Act
        taskService.deleteTask(1L);

        // Assert
        verify(taskRepository).deleteById(1L);
    }

    @Test
    void deleteTask_WhenTaskNotFound_ShouldThrowException() {
        // Arrange
        when(taskRepository.existsById(1L)).thenReturn(false);

        // Act & Then
        assertThrows(BusinessLogicException.class, () ->
            taskService.deleteTask(1L)
        );
        verify(taskRepository, never()).deleteById(any());
    }

    @Test
    void removeAssigneeFromProjectTasks_ShouldUpdateTasksAndPublishEvents() {
        // Arrange
        List<Task> tasksToUpdate = Arrays.asList(task);
        when(taskRepository.findByProjectIdAndAssigneeId(1L, 1L)).thenReturn(tasksToUpdate);
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        // Act
        taskService.removeAssigneeFromProjectTasks(1L, 1L);

        // Assert
        verify(taskRepository).save(any(Task.class));
        verify(taskEventPublisher).publishTaskEvent(any(Long.class), any(TaskEvent.class));
        assertNull(task.getAssigneeId());
    }
}
