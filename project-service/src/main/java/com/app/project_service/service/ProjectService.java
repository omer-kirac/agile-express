package com.app.project_service.service;

import com.app.project_service.dto.ProjectCreateDTO;
import com.app.project_service.event.ProjectDeletedEvent;
import com.app.project_service.model.Project;
import com.app.project_service.model.ProjectMember;
import com.app.project_service.model.User;
import com.app.project_service.model.Role;
import com.app.project_service.repository.ProjectRepository;
import com.app.project_service.repository.ProjectMemberRepository;
import com.app.project_service.repository.ProjectSprintRepository;
import com.app.project_service.client.UserServiceClient;
import com.app.project_service.config.ProjectEventPublisher;
import com.app.project_service.event.ProjectEvent;
import com.app.project_service.exception.*;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.app.project_service.security.CustomUserDetails;
import java.util.List;
import java.util.ArrayList;



@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private static final String PROJECT_NOT_FOUND_MESSAGE = "PROJECT_NOT_FOUND_MESSAGE";

    private final ProjectRepository projectRepository;
    private final ProjectSprintRepository projectSprintRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectEventPublisher eventPublisher;


    public record ProjectManagerInfo(Long projectManagerId, Long teamLeaderId) {}

    public ProjectManagerInfo getProjectManagerInfo(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PROJECT_NOT_FOUND,
                    PROJECT_NOT_FOUND_MESSAGE));

        return new ProjectManagerInfo(project.getProjectManagerId(), project.getTeamLeaderId());
    }
    private final UserServiceClient userServiceClient;

    private User getUserAndValidateRole(String email, Role requiredRole) {
        User user = userServiceClient.getUserByEmail(email);
        if (user == null) {
            return null;
        }

        if (user.getRole() == null || !user.getRole().equals(requiredRole)) {
            throw new BusinessLogicException(ErrorCode.INVALID_ROLE,
                String.format("Kullanıcı %s rolüne sahip değil: %s", email, requiredRole));
        }

        return user;
    }

    public Project createProject(ProjectCreateDTO projectDTO) {
        try {
            Project project = new Project();
            project.setProjectName(projectDTO.getProjectName());

            // Project Manager'ı kontrol et ve rolünü doğrula
            User projectManager = getUserAndValidateRole(projectDTO.getProjectManagerEmail(), Role.PROJECT_MANAGER);
            if (projectManager == null) {
                throw new ResourceNotFoundException(ErrorCode.PROJECT_MANAGER_NOT_FOUND,
                    projectDTO.getProjectManagerEmail());
            }
            project.setProjectManagerId(projectManager.getId());

            // Team Leader'ı kontrol et ve rolünü doğrula
            if (projectDTO.getTeamLeaderEmail() != null && !projectDTO.getTeamLeaderEmail().trim().isEmpty()) {
                User teamLeader = getUserAndValidateRole(projectDTO.getTeamLeaderEmail(), Role.TEAM_LEADER);
                if (teamLeader == null) {
                    throw new ResourceNotFoundException(ErrorCode.TEAM_LEADER_NOT_FOUND,
                        projectDTO.getTeamLeaderEmail());
                }
                project.setTeamLeaderId(teamLeader.getId());
            }

            // Sprint tarih kontrolü
            if (projectDTO.getStartDate() != null && projectDTO.getEndDate() != null &&
                projectDTO.getStartDate().isAfter(projectDTO.getEndDate())) {
                throw new BusinessLogicException(ErrorCode.SPRINT_DATE_INVALID);
            }

            project.setStartDate(projectDTO.getStartDate());
            project.setEndDate(projectDTO.getEndDate());
            project.setCreatedAt(LocalDateTime.now());
            project.setUpdatedAt(LocalDateTime.now());

            Project savedProject = projectRepository.save(project);

            // Proje oluşturulduktan sonra event'i publish et
            ProjectEvent event = new ProjectEvent(savedProject.getId(), savedProject.getProjectName(),
                savedProject.getStartDate(), savedProject.getEndDate());
            eventPublisher.publishProjectEvent(event);

            return savedProject;
        } catch (FeignException e) {
            throw new ExternalServiceException(ErrorCode.USER_SERVICE_UNAVAILABLE);
        }
    }



    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PROJECT_NOT_FOUND,
                PROJECT_NOT_FOUND_MESSAGE));
    }

    public Project updateProject(Long id, Project projectDetails) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PROJECT_NOT_FOUND));


        if (projectDetails.getStartDate() != null && projectDetails.getEndDate() != null &&
            projectDetails.getStartDate().isAfter(projectDetails.getEndDate())) {
            throw new BusinessLogicException(ErrorCode.SPRINT_DATE_INVALID);
        }

        project.setProjectName(projectDetails.getProjectName());
        project.setProjectManagerId(projectDetails.getProjectManagerId());
        project.setTeamLeaderId(projectDetails.getTeamLeaderId());
        project.setStartDate(projectDetails.getStartDate());
        project.setEndDate(projectDetails.getEndDate());
        project.setMembers(projectDetails.getMembers());
        project.setUpdatedAt(LocalDateTime.now());

        try {
            Project updatedProject = projectRepository.save(project);

            // Proje güncellendikten sonra event'i publish et
            ProjectEvent event = new ProjectEvent(updatedProject.getId(), updatedProject.getProjectName(),
                updatedProject.getStartDate(), updatedProject.getEndDate());
            eventPublisher.publishProjectEvent(event);

            return updatedProject;
        } catch (DataIntegrityViolationException e) {
            throw new BusinessLogicException(ErrorCode.DATABASE_ERROR);
        }
    }

    @Transactional
    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PROJECT_NOT_FOUND,
                "PROJECT_NOT_FOUND_MESSAGE"));

        try {

            List<Long> sprintIds = projectSprintRepository.findSprintIdsByProjectId(id);


            ProjectDeletedEvent event = new ProjectDeletedEvent(
                project.getId(),
                project.getProjectName(),
                sprintIds
            );
            eventPublisher.publishProjectDeletedEvent(event);

            // Önce proje üyelerini sil
            projectMemberRepository.deleteByProjectId(id);

            // Sonra proje ile ilişkili sprintleri sil
            projectSprintRepository.deleteByProjectId(id);

            // En son projeyi sil
            projectRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessLogicException(ErrorCode.DATABASE_ERROR);
        } catch (Exception e) {
            log.error("Proje silinirken beklenmeyen hata: {}", e.getMessage());
            throw new BusinessLogicException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }







    @Transactional
    public void removeMemberFromProject(Long projectId, Long memberId) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long currentUserId = userDetails.getUserId();


        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PROJECT_NOT_FOUND,
                "PROJECT_NOT_FOUND_MESSAGE"));


        if (!currentUserId.equals(project.getProjectManagerId()) &&
            !currentUserId.equals(project.getTeamLeaderId()) &&
            userDetails.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new BusinessLogicException(ErrorCode.UNAUTHORIZED_ACCESS,
                "Bu işlemi gerçekleştirmek için yetkiniz bulunmamaktadır");
        }

        projectMemberRepository.deleteByProjectIdAndMemberId(projectId, memberId);
    }


    public List<ProjectMember> getProjectMembersByProjectId(Long projectId) {
        return projectMemberRepository.findByProjectId(projectId);
    }


    @Transactional
    public void addMemberByEmail(Long projectId, String email) {
        log.info("Adding member with email {} to project {}", email, projectId);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        Project project = getProjectOrThrow(projectId);
        checkAccessOrThrow(userDetails, project);

        User user = getUserByEmailOrThrow(email);

        if (isMemberExist(projectId, user.getId())) {
            throw new BusinessLogicException(ErrorCode.MEMBER_ALREADY_EXISTS);
        }

        addNewMember(projectId, user);

        log.info("Successfully added member {} to project {}", email, projectId);
    }

    private Project getProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PROJECT_NOT_FOUND,
                        String.format("ID'si %d olan proje bulunamadı", projectId)));
    }

    private void checkAccessOrThrow(CustomUserDetails userDetails, Project project) {
        if (!userDetails.getUserId().equals(project.getProjectManagerId()) &&
                !userDetails.getUserId().equals(project.getTeamLeaderId()) &&
                userDetails.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new BusinessLogicException(ErrorCode.UNAUTHORIZED_ACCESS);
        }
    }

    private User getUserByEmailOrThrow(String email) {
        try {
            User user = userServiceClient.getUserByEmail(email);
            if (user == null) {
                throw new ResourceNotFoundException(ErrorCode.TEAM_MEMBER_NOT_FOUND, email);
            }
            return user;
        } catch (FeignException e) {
            log.error("User service error: {}", e.getMessage());
            throw new ExternalServiceException(ErrorCode.USER_SERVICE_UNAVAILABLE);
        }
    }

    private boolean isMemberExist(Long projectId, Long userId) {
        return projectMemberRepository.findByProjectIdAndMemberId(projectId, userId) != null;
    }

    private void addNewMember(Long projectId, User user) {
        ProjectMember projectMember = new ProjectMember(
                projectId,
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        );
        projectMemberRepository.save(projectMember);
    }


    public List<Project> getMyProjects() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUserId();


        List<Long> projectIds = projectMemberRepository.findProjectIdsByMemberId(userId);

        // Kullanıcının project manager veya team leader olduğu projeleri de ekle
        List<Project> managerProjects = projectRepository.findByProjectManagerId(userId);
        List<Project> leaderProjects = projectRepository.findByTeamLeaderId(userId);


        List<Project> userProjects = new ArrayList<>();
        userProjects.addAll(projectRepository.findAllById(projectIds));
        userProjects.addAll(managerProjects);
        userProjects.addAll(leaderProjects);

        // Duplicate projeleri temizle (bir kullanıcı hem üye hem yönetici olabilir)
        return userProjects.stream().distinct().toList();
    }
}