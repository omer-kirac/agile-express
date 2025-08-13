package com.app.search_service.service;

import com.app.search_service.document.TaskDocument;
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
class TaskSearchServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskSearchService taskSearchService;

    private TaskDocument sampleTaskDocument;

    @BeforeEach
    void setUp() {
        sampleTaskDocument = TaskDocument.builder()
                .taskId(1L)
                .title("Örnek Görev")
                .description("Görev açıklaması")
                .assigneeName("Ahmet")
                .build();
    }

    @Test
    void indexTask_ShouldSaveTaskDocument() {
        // Act
        taskSearchService.indexTask(sampleTaskDocument);

        // Assert
        verify(taskRepository, times(1)).save(sampleTaskDocument);
    }

    @Test
    void searchTasks_ShouldReturnMatchingTasks() {
        // Arrange
        String searchTerm = "Görev";
        List<TaskDocument> expectedTasks = List.of(sampleTaskDocument);
        when(taskRepository.findByTitleContainingOrDescriptionContainingOrAssigneeNameContaining(
                searchTerm, searchTerm, searchTerm))
                .thenReturn(expectedTasks);

        // Act
        List<TaskDocument> result = taskSearchService.searchTasks(searchTerm);

        // Assert
        assertThat(result).isNotEmpty()
                .hasSize(1)
                .containsExactlyElementsOf(expectedTasks);
        verify(taskRepository, times(1))
                .findByTitleContainingOrDescriptionContainingOrAssigneeNameContaining(
                        searchTerm, searchTerm, searchTerm);
    }
}
