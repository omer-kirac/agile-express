package com.app.project_service.repository;

import com.app.project_service.model.ProjectSprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectSprintRepository extends JpaRepository<ProjectSprint, Long> {


    // Belirli bir proje ve sprint kombinasyonunu bul
    ProjectSprint findByProjectIdAndSprintId(Long projectId, Long sprintId);

    @Query("SELECT ps.sprintId FROM ProjectSprint ps WHERE ps.projectId = :projectId")
    List<Long> findSprintIdsByProjectId(@Param("projectId") Long projectId);

    @Modifying
    @Query("DELETE FROM ProjectSprint ps WHERE ps.projectId = :projectId")
    void deleteByProjectId(@Param("projectId") Long projectId);
} 