package com.app.search_service.repository;

import com.app.search_service.document.ProjectDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends ElasticsearchRepository<ProjectDocument, Long> {
    List<ProjectDocument> findByProjectNameContaining(String projectName);
} 