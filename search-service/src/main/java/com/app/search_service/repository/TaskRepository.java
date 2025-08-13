package com.app.search_service.repository;

import com.app.search_service.document.TaskDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends ElasticsearchRepository<TaskDocument, Long> {
    List<TaskDocument> findByTitleContainingOrDescriptionContainingOrAssigneeNameContaining(String title, String description, String assigneeName);
    List<TaskDocument> findByProjectIdIn(List<Long> projectIds);
    List<TaskDocument> findBySprintId(Long sprintId);
} 