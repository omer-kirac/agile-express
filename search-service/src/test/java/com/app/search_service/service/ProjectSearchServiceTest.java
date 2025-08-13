package com.app.search_service.service;

import com.app.search_service.document.ProjectDocument;
import com.app.search_service.document.TaskDocument;
import com.app.search_service.repository.ProjectRepository;
import com.app.search_service.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectSearchServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private ProjectSearchService projectSearchService;

    private ProjectDocument sampleProjectDocument;
    private TaskDocument sampleTaskDocument;

    @BeforeEach
    void setUp() {
        sampleProjectDocument = ProjectDocument.builder()
                .projectId(1L)
                .projectName("Örnek Proje")
                .build();

        sampleTaskDocument = TaskDocument.builder()
                .taskId(1L)
                .projectId(1L)
                .title("Proje Görevi")
                .description("Görev açıklaması")
                .build();
    }

    @Test
    void indexProject_ShouldSaveProjectDocument() {
        // Act
        projectSearchService.indexProject(sampleProjectDocument);

        // Assert
        verify(projectRepository, times(1)).save(sampleProjectDocument);
    }

    @Test
    void searchTasksByProjectName_WhenProjectExists_ShouldReturnTasks() {
        // Arrange
        String projectName = "Örnek";
        List<ProjectDocument> projects = List.of(sampleProjectDocument);
        List<TaskDocument> expectedTasks = List.of(sampleTaskDocument);

        when(projectRepository.findByProjectNameContaining(projectName)).thenReturn(projects);
        when(taskRepository.findByProjectIdIn(List.of(1L))).thenReturn(expectedTasks);

        // Act
        List<TaskDocument> result = projectSearchService.searchTasksByProjectName(projectName);

        // Assert
        assertThat(result).isNotEmpty()
                .hasSize(1)
                .containsExactlyElementsOf(expectedTasks);
        verify(projectRepository, times(1)).findByProjectNameContaining(projectName);
        verify(taskRepository, times(1)).findByProjectIdIn(List.of(1L));
    }

    @Test
    void searchTasksByProjectName_WhenProjectNotFound_ShouldReturnEmptyList() {
        // Arrange
        String projectName = "Var Olmayan Proje";
        when(projectRepository.findByProjectNameContaining(projectName)).thenReturn(List.of());

        // Act
        List<TaskDocument> result = projectSearchService.searchTasksByProjectName(projectName);

        // Assert
        assertThat(result).isEmpty();
        verify(projectRepository, times(1)).findByProjectNameContaining(projectName);
        verify(taskRepository, never()).findByProjectIdIn(anyList());
    }
}
