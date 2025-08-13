package com.app.project_service.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "PROJECT_SPRINTS", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"PROJECT_ID", "SPRINT_ID"}))
@Data
public class ProjectSprint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PROJECT_ID", nullable = false)
    private Long projectId;

    @Column(name = "SPRINT_ID", nullable = false)
    private Long sprintId;


    public ProjectSprint() {}

    public ProjectSprint(Long projectId, Long sprintId) {
        this.projectId = projectId;
        this.sprintId = sprintId;
    }
} 