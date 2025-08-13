package com.app.project_service.controller;

import com.app.project_service.dto.AddMemberRequest;
import com.app.project_service.dto.ProjectCreateDTO;
import com.app.project_service.model.Project;
import com.app.project_service.model.ProjectMember;
import com.app.project_service.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/projects")
@Slf4j
public class ProjectController {

    private final ProjectService projectService;




    @PostMapping("/create")
    public ResponseEntity<Project> createProject(@RequestBody ProjectCreateDTO projectDTO) {
        return ResponseEntity.ok(projectService.createProject(projectDTO));
    }



    @GetMapping("/my-projects")
    public ResponseEntity<List<Project>> getMyProjects() {
        return ResponseEntity.ok(projectService.getMyProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody Project project) {
        return ResponseEntity.ok(projectService.updateProject(id, project));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok().build();
    }

    // Üye yönetimi endpoint'leri
    @PostMapping("/{projectId}/members")
    public ResponseEntity<Void> addMemberToProject(
            @PathVariable Long projectId,
            @RequestBody AddMemberRequest request) {
        log.info("Add member to project: " + projectId);
        log.info("Add member request: " + request);
        projectService.addMemberByEmail(projectId, request.getEmail());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{projectId}/members")
    public ResponseEntity<List<ProjectMember>> getProjectMembers(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectMembersByProjectId(projectId));
    }

    @DeleteMapping("/{projectId}/members/{memberId}")
    public ResponseEntity<Void> removeMemberFromProject(
            @PathVariable Long projectId,
            @PathVariable Long memberId) {
        projectService.removeMemberFromProject(projectId, memberId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{projectId}/manager-info")
    public ResponseEntity<ProjectService.ProjectManagerInfo> getProjectManagerInfo(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectManagerInfo(projectId));
    }


}