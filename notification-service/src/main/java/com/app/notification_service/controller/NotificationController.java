package com.app.notification_service.controller;

import com.app.notification_service.entity.NotificationProject;
import com.app.notification_service.entity.NotificationSprint;
import com.app.notification_service.exception.UnauthorizedException;
import com.app.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/project/{id}/remaining-days")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public long getProjectRemainingDays(@PathVariable("id") Long projectId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || 
                             a.getAuthority().equals("ROLE_PROJECT_MANAGER"))) {
            throw new UnauthorizedException("Bu endpoint'e erişmek için ADMIN veya PROJECT_MANAGER rolüne sahip olmanız gerekmektedir.");
        }
        return notificationService.getProjectRemainingDays(projectId);
    }

    @GetMapping("/sprint/{id}/remaining-days")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public long getSprintRemainingDays(@PathVariable("id") Long sprintId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || 
                             a.getAuthority().equals("ROLE_PROJECT_MANAGER"))) {
            throw new UnauthorizedException("Bu endpoint'e erişmek için ADMIN veya PROJECT_MANAGER rolüne sahip olmanız gerekmektedir.");
        }
        return notificationService.getSprintRemainingDays(sprintId);
    }

    @PostMapping("/project")
    public ResponseEntity<NotificationProject> createProjectNotification(@RequestBody NotificationProject project) {
        return ResponseEntity.ok(notificationService.createProjectNotification(project));
    }

    @PostMapping("/sprint")
    public ResponseEntity<NotificationSprint> createSprintNotification(@RequestBody NotificationSprint sprint) {
        return ResponseEntity.ok(notificationService.createSprintNotification(sprint));
    }
}