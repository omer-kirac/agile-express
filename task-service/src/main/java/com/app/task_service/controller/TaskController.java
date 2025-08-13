package com.app.task_service.controller;

import com.app.task_service.dto.TaskRequest;
import com.app.task_service.dto.TaskUpdateRequest;
import com.app.task_service.enums.TaskStatus;
import com.app.task_service.model.Task;
import com.app.task_service.security.CustomUserDetails;
import com.app.task_service.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService taskService;


    @GetMapping("/sprint/{sprintId}")
    public ResponseEntity<List<Task>> getTasksBySprintId(@PathVariable Long sprintId) {
        List<Task> tasks = taskService.getTasksBySprintId(sprintId);
        return ResponseEntity.ok(tasks);
    }


    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Task> createTask(@RequestBody TaskRequest taskRequest) {
        Task createdTask = taskService.createTask(taskRequest.getTask(), taskRequest.getSprintId(), taskRequest.getProjectId());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEADER')")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id, 
            @RequestBody TaskUpdateRequest updateRequest) {
        Task updatedTask = taskService.updateTask(id, updateRequest);
        return ResponseEntity.ok(updatedTask);
    }

    @PatchMapping("/{taskId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEADER', 'TEAM_MEMBER')")
    public ResponseEntity<Task> updateTaskStatus(
            @PathVariable Long taskId,
            @RequestBody TaskStatus status,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        boolean isTeamMember = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEAM_MEMBER"));
        
        Task updatedTask = taskService.updateTaskStatus(taskId, status, userDetails.getUserId(), isTeamMember);
        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        try {
            taskService.deleteTask(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }



    @PatchMapping("/project/{projectId}/remove-assignee/{assigneeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Void> removeAssigneeFromProjectTasks(
            @PathVariable Long projectId,
            @PathVariable Long assigneeId) {
        try {
            taskService.removeAssigneeFromProjectTasks(projectId, assigneeId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
} 