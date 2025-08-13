package com.app.task_service.controller;

import com.app.task_service.dto.TaskRequest;
import com.app.task_service.dto.TaskUpdateRequest;
import com.app.task_service.enums.TaskStatus;
import com.app.task_service.model.Task;
import com.app.task_service.security.CustomUserDetails;
import com.app.task_service.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private Task task;
    private TaskRequest taskRequest;
    private TaskUpdateRequest updateRequest;
    private CustomUserDetails userDetails;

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

        taskRequest = new TaskRequest();
        taskRequest.setProjectId(1L);
        taskRequest.setSprintId(1L);
        taskRequest.setTask(task);

        updateRequest = new TaskUpdateRequest();
        updateRequest.setTitle("Updated Task");
        updateRequest.setDescription("Updated Description");
        updateRequest.setAssigneeId(2L);
        updateRequest.setStoryPoints(8L);

        userDetails = new CustomUserDetails(1L, "TEAM_MEMBER");
    }

    @Test
    void getTasksBySprintId_ShouldReturnTaskList() {
        // Arrange
        List<Task> expectedTasks = Arrays.asList(task);
        when(taskService.getTasksBySprintId(1L)).thenReturn(expectedTasks);

        // Act
        ResponseEntity<List<Task>> response = taskController.getTasksBySprintId(1L);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedTasks, response.getBody());
        verify(taskService).getTasksBySprintId(1L);
    }

    @Test
    void createTask_ShouldReturnCreatedTask() {
        // Arrange
        when(taskService.createTask(task, 1L, 1L)).thenReturn(task);

        // Act
        ResponseEntity<Task> response = taskController.createTask(taskRequest);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(task, response.getBody());
        verify(taskService).createTask(task, 1L, 1L);
    }

    @Test
    void updateTask_ShouldReturnUpdatedTask() {
        // Arrange
        when(taskService.updateTask(1L, updateRequest)).thenReturn(task);

        // Act
        ResponseEntity<Task> response = taskController.updateTask(1L, updateRequest);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(task, response.getBody());
        verify(taskService).updateTask(1L, updateRequest);
    }

    @Test
    void updateTaskStatus_ShouldReturnUpdatedTask() {
        // Arrange
        when(taskService.updateTaskStatus(1L, TaskStatus.IN_PROGRESS, 1L, true))
            .thenReturn(task);

        // Act
        ResponseEntity<Task> response = taskController.updateTaskStatus(1L, TaskStatus.IN_PROGRESS, userDetails);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(task, response.getBody());
        verify(taskService).updateTaskStatus(1L, TaskStatus.IN_PROGRESS, 1L, true);
    }

    @Test
    void deleteTask_WhenSuccessful_ShouldReturnNoContent() {
        // Arrange
        doNothing().when(taskService).deleteTask(1L);

        // Act
        ResponseEntity<Void> response = taskController.deleteTask(1L);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(taskService).deleteTask(1L);
    }

    @Test
    void deleteTask_WhenTaskNotFound_ShouldReturnNotFound() {
        // Arrange
        doThrow(RuntimeException.class).when(taskService).deleteTask(1L);

        // Act
        ResponseEntity<Void> response = taskController.deleteTask(1L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(taskService).deleteTask(1L);
    }

    @Test
    void removeAssigneeFromProjectTasks_WhenSuccessful_ShouldReturnOk() {
        // Arrange
        doNothing().when(taskService).removeAssigneeFromProjectTasks(1L, 1L);

        // Act
        ResponseEntity<Void> response = taskController.removeAssigneeFromProjectTasks(1L, 1L);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService).removeAssigneeFromProjectTasks(1L, 1L);
    }

    @Test
    void removeAssigneeFromProjectTasks_WhenFailed_ShouldReturnBadRequest() {
        // Arrange
        doThrow(RuntimeException.class).when(taskService).removeAssigneeFromProjectTasks(1L, 1L);

        // Act
        ResponseEntity<Void> response = taskController.removeAssigneeFromProjectTasks(1L, 1L);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(taskService).removeAssigneeFromProjectTasks(1L, 1L);
    }
}
