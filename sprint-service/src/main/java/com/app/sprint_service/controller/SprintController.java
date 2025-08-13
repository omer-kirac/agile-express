package com.app.sprint_service.controller;

import com.app.sprint_service.dto.SprintRequest;
import com.app.sprint_service.enums.SprintStatus;
import com.app.sprint_service.enums.TaskType;
import com.app.sprint_service.exception.ResourceNotFoundException;
import com.app.sprint_service.model.Sprint;
import com.app.sprint_service.model.TaskStatus;
import com.app.sprint_service.service.SprintService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.app.sprint_service.exception.UnauthorizedException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sprints")
@RequiredArgsConstructor
@Slf4j
public class SprintController {

    private static final String SPRINT_NOT_FOUND_MESSAGE = "Sprint bulunamadı - ID: {}";
    private final SprintService sprintService;

    // ID ile sprint getir
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEADER', 'TEAM_MEMBER')")
    public ResponseEntity<Sprint> getSprintById(@PathVariable Long id) {
        log.info("GET /api/sprints/{} - Sprint detayı isteniyor", id);
        try {
            Sprint sprint = sprintService.getSprintById(id);
            return ResponseEntity.ok(sprint);
        } catch (ResourceNotFoundException e) {
            log.error(SPRINT_NOT_FOUND_MESSAGE, id);
            return ResponseEntity.notFound().build();
        }
    }

    // Yeni sprint oluştur
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Sprint> createSprint(@RequestBody SprintRequest request) {
        log.info("POST /api/sprints - Yeni sprint oluşturuluyor: {}", request.getSprint().getSprintName());
        try {
            Sprint createdSprint = sprintService.createSprint(request.getSprint(),request.getProjectId());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdSprint);
        } catch (RuntimeException e) {
            log.error("Sprint oluşturma hatası: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // Sprint güncelle
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Sprint> updateSprint(@PathVariable Long id, @RequestBody Sprint sprint) {
        log.info("PUT /api/sprints/{} - Sprint güncelleniyor", id);
        try {
            Sprint updatedSprint = sprintService.updateSprint(id, sprint);
            return ResponseEntity.ok(updatedSprint);
        } catch (ResourceNotFoundException e) {
            log.error(SPRINT_NOT_FOUND_MESSAGE, id);
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            log.error("Sprint güncelleme hatası: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // Sprint'i sil
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSprint(@PathVariable Long id) {
        log.info("DELETE /api/sprints/{} - Sprint siliniyor", id);
        try {
            sprintService.deleteSprint(id);
            return ResponseEntity.noContent().build();
        } catch (ResourceNotFoundException e) {
            log.error(SPRINT_NOT_FOUND_MESSAGE, id);
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            log.error("Sprint silme hatası: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // Project ID'ye göre sprint'leri getir
    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'TEAM_LEADER', 'TEAM_MEMBER')")
    public ResponseEntity<List<Sprint>> getSprintsByProjectId(@PathVariable Long projectId) {
        log.info("GET /api/sprints/project/{} - Project ID'ye göre sprint'ler isteniyor", projectId);
        try {
            List<Sprint> sprints = sprintService.getSprintsByProjectId(projectId);
            return ResponseEntity.ok(sprints);
        } catch (AccessDeniedException e) {
            throw new UnauthorizedException("Bu projenin sprintlerini görüntülemek için yetkiniz bulunmamaktadır.");
        }
    }
}