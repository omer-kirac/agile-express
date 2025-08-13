package com.app.project_service.repository;

import com.app.project_service.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    
    List<Project> findByProjectManagerId(Long projectManagerId);
    
    List<Project> findByTeamLeaderId(Long teamLeaderId);
} 