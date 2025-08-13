package com.app.project_service.service;

import com.app.project_service.client.UserServiceClient;
import com.app.project_service.config.ProjectEventPublisher;
import com.app.project_service.dto.ProjectCreateDTO;
import com.app.project_service.event.ProjectDeletedEvent;
import com.app.project_service.event.ProjectEvent;
import com.app.project_service.exception.*;
import com.app.project_service.model.Project;
import com.app.project_service.model.ProjectMember;
import com.app.project_service.model.Role;
import com.app.project_service.model.User;
import com.app.project_service.repository.ProjectMemberRepository;
import com.app.project_service.repository.ProjectRepository;
import com.app.project_service.repository.ProjectSprintRepository;
import com.app.project_service.security.CustomUserDetails;
import feign.FeignException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectSprintRepository projectSprintRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private ProjectEventPublisher eventPublisher;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private ProjectService projectService;

    private Project testProject;
    private User testUser;
    private ProjectCreateDTO testProjectDTO;
    private CustomUserDetails testUserDetails;

    @BeforeEach
    void setUp() {
        // Test verileri hazırla
        testProject = new Project();
        testProject.setId(1L);
        testProject.setProjectName("Test Projesi");
        testProject.setProjectManagerId(1L);
        testProject.setTeamLeaderId(2L);
        testProject.setStartDate(LocalDate.now());
        testProject.setEndDate(LocalDate.now().plusMonths(1));

        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setRole(Role.PROJECT_MANAGER);

        testProjectDTO = new ProjectCreateDTO();
        testProjectDTO.setProjectName("Test Projesi");
        testProjectDTO.setProjectManagerEmail("test@example.com");
        testProjectDTO.setStartDate(LocalDate.now());
        testProjectDTO.setEndDate(LocalDate.now().plusMonths(1));

        testUserDetails = new CustomUserDetails(1L, "PROJECT_MANAGER");


        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createProject_Success() {
        // Arrange
        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail())).thenReturn(testUser);
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        // Act
        Project result = projectService.createProject(testProjectDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testProject.getId(), result.getId());
        assertEquals(testProject.getProjectName(), result.getProjectName());
        verify(eventPublisher).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void createProject_WithTeamLeader_Success() {
        // Arrange
        testProjectDTO.setTeamLeaderEmail("teamleader@example.com");
        User teamLeader = new User();
        teamLeader.setId(2L);
        teamLeader.setEmail("teamleader@example.com");
        teamLeader.setRole(Role.TEAM_LEADER);

        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail())).thenReturn(testUser);
        when(userServiceClient.getUserByEmail(testProjectDTO.getTeamLeaderEmail())).thenReturn(teamLeader);
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);

        // Act
        Project result = projectService.createProject(testProjectDTO);

        // Assert
        assertNotNull(result);
        assertEquals(testProject.getId(), result.getId());
        assertEquals(testProject.getProjectName(), result.getProjectName());
        verify(eventPublisher).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void createProject_ProjectManagerNotFound() {
        // Arrange
        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail())).thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> projectService.createProject(testProjectDTO));
        verify(projectRepository, never()).save(any(Project.class));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void createProject_TeamLeaderNotFound() {
        // Arrange
        testProjectDTO.setTeamLeaderEmail("nonexistent@example.com");
        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail())).thenReturn(testUser);
        when(userServiceClient.getUserByEmail(testProjectDTO.getTeamLeaderEmail())).thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> projectService.createProject(testProjectDTO));
        verify(projectRepository, never()).save(any(Project.class));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void createProject_InvalidDateRange() {
        // Arrange
        testProjectDTO.setStartDate(LocalDate.now().plusMonths(2));
        testProjectDTO.setEndDate(LocalDate.now().plusMonths(1));
        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail())).thenReturn(testUser);

        // Act & Assert
        assertThrows(BusinessLogicException.class, () -> projectService.createProject(testProjectDTO));
        verify(projectRepository, never()).save(any(Project.class));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void createProject_UserServiceUnavailable() {
        // Arrange
        FeignException feignException = mock(FeignException.class);
        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail()))
            .thenThrow(feignException);

        // Act & Assert
        ExternalServiceException exception = assertThrows(ExternalServiceException.class, 
            () -> projectService.createProject(testProjectDTO));
        assertEquals(ErrorCode.USER_SERVICE_UNAVAILABLE, exception.getErrorCode());
        verify(projectRepository, never()).save(any(Project.class));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void createProject_InvalidRole() {
        // Arrange
        User userWithWrongRole = new User();
        userWithWrongRole.setId(1L);
        userWithWrongRole.setEmail("test@example.com");
        userWithWrongRole.setRole(Role.TEAM_LEADER); // PROJECT_MANAGER olması gerekiyor

        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail())).thenReturn(userWithWrongRole);

        // Act & Assert
        BusinessLogicException exception = assertThrows(BusinessLogicException.class, 
            () -> projectService.createProject(testProjectDTO));
        assertEquals(ErrorCode.INVALID_ROLE, exception.getErrorCode());
        verify(projectRepository, never()).save(any(Project.class));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void createProject_NullProjectDTO() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> projectService.createProject(null));
    }

    @Test
    void createProject_EmptyProjectName() {
        // Arrange
        testProjectDTO.setProjectName("");
        
        Project emptyNameProject = new Project();
        emptyNameProject.setId(1L);
        emptyNameProject.setProjectName("");
        emptyNameProject.setProjectManagerId(1L);
        emptyNameProject.setStartDate(LocalDate.now());
        emptyNameProject.setEndDate(LocalDate.now().plusMonths(1));
        
        when(userServiceClient.getUserByEmail(testProjectDTO.getProjectManagerEmail())).thenReturn(testUser);
        when(projectRepository.save(any(Project.class))).thenReturn(emptyNameProject);

        // Act
        Project result = projectService.createProject(testProjectDTO);

        // Assert
        assertNotNull(result);
        assertEquals("", result.getProjectName());
    }

    @Test
    void getProjectById_Success() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));

        // Act
        Project result = projectService.getProjectById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testProject.getId(), result.getId());
        assertEquals(testProject.getProjectName(), result.getProjectName());
        assertEquals(testProject.getProjectManagerId(), result.getProjectManagerId());
        assertEquals(testProject.getTeamLeaderId(), result.getTeamLeaderId());
    }

    @Test
    void getProjectById_NotFound() {
        // Arrange
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectById(999L));
    }

    @Test
    void getProjectManagerInfo_Success() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));

        // Act
        ProjectService.ProjectManagerInfo result = projectService.getProjectManagerInfo(1L);

        // Assert
        assertNotNull(result);
        assertEquals(testProject.getProjectManagerId(), result.projectManagerId());
        assertEquals(testProject.getTeamLeaderId(), result.teamLeaderId());
    }

    @Test
    void getProjectManagerInfo_ProjectNotFound() {
        // Arrange
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectManagerInfo(999L));
    }

    @Test
    void updateProject_Success() {
        // Arrange
        Project updatedProject = new Project();
        updatedProject.setId(1L);
        updatedProject.setProjectName("Updated Project");
        updatedProject.setProjectManagerId(2L);
        updatedProject.setTeamLeaderId(3L);
        updatedProject.setStartDate(LocalDate.now());
        updatedProject.setEndDate(LocalDate.now().plusMonths(2));

        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectRepository.save(any(Project.class))).thenReturn(updatedProject);

        // Act
        Project result = projectService.updateProject(1L, updatedProject);

        // Assert
        assertNotNull(result);
        assertEquals(updatedProject.getProjectName(), result.getProjectName());
        assertEquals(updatedProject.getProjectManagerId(), result.getProjectManagerId());
        assertEquals(updatedProject.getTeamLeaderId(), result.getTeamLeaderId());
        verify(eventPublisher).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void updateProject_NotFound() {
        // Arrange
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
            () -> projectService.updateProject(999L, testProject));
        verify(projectRepository, never()).save(any(Project.class));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void updateProject_InvalidDateRange() {
        // Arrange
        Project updatedProject = new Project();
        updatedProject.setStartDate(LocalDate.now().plusMonths(2));
        updatedProject.setEndDate(LocalDate.now().plusMonths(1));

        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));

        // Act & Assert
        assertThrows(BusinessLogicException.class, 
            () -> projectService.updateProject(1L, updatedProject));
        verify(projectRepository, never()).save(any(Project.class));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void updateProject_DatabaseError() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectRepository.save(any(Project.class))).thenThrow(new DataIntegrityViolationException("Database constraint violation"));

        // Act & Assert
        assertThrows(BusinessLogicException.class, 
            () -> projectService.updateProject(1L, testProject));
        verify(eventPublisher, never()).publishProjectEvent(any(ProjectEvent.class));
    }

    @Test
    void deleteProject_Success() {
        // Arrange
        List<Long> sprintIds = Arrays.asList(1L, 2L, 3L);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectSprintRepository.findSprintIdsByProjectId(1L)).thenReturn(sprintIds);
        doNothing().when(projectMemberRepository).deleteByProjectId(1L);
        doNothing().when(projectSprintRepository).deleteByProjectId(1L);
        doNothing().when(projectRepository).deleteById(1L);

        // Act
        projectService.deleteProject(1L);

        // Assert
        verify(eventPublisher).publishProjectDeletedEvent(any(ProjectDeletedEvent.class));
        verify(projectMemberRepository).deleteByProjectId(1L);
        verify(projectSprintRepository).deleteByProjectId(1L);
        verify(projectRepository).deleteById(1L);
    }

    @Test
    void deleteProject_NotFound() {
        // Arrange
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> projectService.deleteProject(999L));
        verify(eventPublisher, never()).publishProjectDeletedEvent(any(ProjectDeletedEvent.class));
        verify(projectMemberRepository, never()).deleteByProjectId(any());
        verify(projectSprintRepository, never()).deleteByProjectId(any());
        verify(projectRepository, never()).deleteById(any());
    }

    @Test
    void deleteProject_DatabaseError() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectSprintRepository.findSprintIdsByProjectId(1L))
            .thenReturn(Arrays.asList(1L, 2L));
        doThrow(new DataIntegrityViolationException("Database constraint violation"))
            .when(projectMemberRepository).deleteByProjectId(1L);

        // Act & Assert
        assertThrows(BusinessLogicException.class, () -> projectService.deleteProject(1L));
        verify(eventPublisher).publishProjectDeletedEvent(any(ProjectDeletedEvent.class));
    }

    @Test
    void deleteProject_UnexpectedError() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectSprintRepository.findSprintIdsByProjectId(1L))
            .thenReturn(Arrays.asList(1L, 2L));
        doThrow(RuntimeException.class)
            .when(projectMemberRepository).deleteByProjectId(1L);

        // Act & Assert
        assertThrows(BusinessLogicException.class, () -> projectService.deleteProject(1L));
        verify(eventPublisher).publishProjectDeletedEvent(any(ProjectDeletedEvent.class));
    }

    @Test
    void addMemberByEmail_Success() {
        // Arrange
        String email = "newmember@example.com";
        User newMember = new User();
        newMember.setId(3L);
        newMember.setEmail(email);
        newMember.setFirstName("New");
        newMember.setLastName("Member");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(userServiceClient.getUserByEmail(email)).thenReturn(newMember);
        when(projectMemberRepository.findByProjectIdAndMemberId(1L, 3L)).thenReturn(null);

        // Act
        projectService.addMemberByEmail(1L, email);

        // Assert
        verify(projectMemberRepository).save(any(ProjectMember.class));
    }

    @Test
    void addMemberByEmail_ProjectNotFound() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
            () -> projectService.addMemberByEmail(999L, "test@example.com"));
        verify(userServiceClient, never()).getUserByEmail(any());
        verify(projectMemberRepository, never()).save(any());
    }

    @Test
    void addMemberByEmail_UserNotFound() {
        // Arrange
        String email = "nonexistent@example.com";
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(userServiceClient.getUserByEmail(email)).thenReturn(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
            () -> projectService.addMemberByEmail(1L, email));
        verify(projectMemberRepository, never()).save(any());
    }

    @Test
    void addMemberByEmail_MemberAlreadyExists() {
        // Arrange
        String email = "existing@example.com";
        User existingMember = new User();
        existingMember.setId(3L);
        existingMember.setEmail(email);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(userServiceClient.getUserByEmail(email)).thenReturn(existingMember);
        when(projectMemberRepository.findByProjectIdAndMemberId(1L, 3L))
            .thenReturn(new ProjectMember());

        // Act & Assert
        assertThrows(BusinessLogicException.class, 
            () -> projectService.addMemberByEmail(1L, email));
        verify(projectMemberRepository, never()).save(any());
    }

    @Test
    void addMemberByEmail_UserServiceError() {
        // Arrange
        String email = "test@example.com";
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(userServiceClient.getUserByEmail(email)).thenThrow(FeignException.class);

        // Act & Assert
        assertThrows(ExternalServiceException.class, 
            () -> projectService.addMemberByEmail(1L, email));
        verify(projectMemberRepository, never()).save(any());
    }

    @Test
    void removeMemberFromProject_Success() {
        // Arrange
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);

        // Act
        projectService.removeMemberFromProject(1L, 2L);

        // Assert
        verify(projectMemberRepository).deleteByProjectIdAndMemberId(1L, 2L);
    }

    @Test
    void removeMemberFromProject_ProjectNotFound() {
        // Arrange
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, 
            () -> projectService.removeMemberFromProject(999L, 1L));
        verify(projectMemberRepository, never()).deleteByProjectIdAndMemberId(any(), any());
    }

    @Test
    void removeMemberFromProject_UnauthorizedAccess() {
        // Arrange
        Project project = new Project();
        project.setProjectManagerId(999L);
        project.setTeamLeaderId(888L);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);

        // Act & Assert
        assertThrows(BusinessLogicException.class, 
            () -> projectService.removeMemberFromProject(1L, 2L));
        verify(projectMemberRepository, never()).deleteByProjectIdAndMemberId(any(), any());
    }

    @Test
    void getMyProjects_Success() {
        // Arrange
        List<Long> memberProjectIds = Arrays.asList(1L, 2L);
        
        Project memberProject1 = new Project();
        memberProject1.setId(1L);
        memberProject1.setProjectName("Member Project 1");
        
        Project memberProject2 = new Project();
        memberProject2.setId(2L);
        memberProject2.setProjectName("Member Project 2");
        
        List<Project> memberProjects = Arrays.asList(memberProject1, memberProject2);
        
        Project managerProject = new Project();
        managerProject.setId(3L);
        managerProject.setProjectName("Manager Project");
        List<Project> managerProjects = Collections.singletonList(managerProject);
        
        Project leaderProject = new Project();
        leaderProject.setId(4L);
        leaderProject.setProjectName("Leader Project");
        List<Project> leaderProjects = Collections.singletonList(leaderProject);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(testUserDetails);
        when(projectMemberRepository.findProjectIdsByMemberId(1L)).thenReturn(memberProjectIds);
        when(projectRepository.findAllById(memberProjectIds)).thenReturn(memberProjects);
        when(projectRepository.findByProjectManagerId(1L)).thenReturn(managerProjects);
        when(projectRepository.findByTeamLeaderId(1L)).thenReturn(leaderProjects);

        // Act
        List<Project> result = projectService.getMyProjects();

        // Assert
        assertNotNull(result);
        assertEquals(4, result.size()); // 2 member + 1 manager + 1 leader
        verify(projectMemberRepository).findProjectIdsByMemberId(1L);
        verify(projectRepository).findByProjectManagerId(1L);
        verify(projectRepository).findByTeamLeaderId(1L);
    }

}
