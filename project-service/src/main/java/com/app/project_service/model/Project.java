package com.app.project_service.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "PROJECTS" )
@Data
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PROJECT_NAME",nullable = false)
    private String projectName;

    @Column(name = "PROJECT_MANAGER_ID",nullable = false)
    private Long projectManagerId;

    @Column(name = "TEAM_LEADER_ID")
    private Long teamLeaderId;

    @Column(name = "START_DATE",nullable = false)
    private LocalDate startDate;

    @Column(name = "END_DATE",nullable = false)
    private LocalDate endDate;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "PROJECT_ID")
    private List<ProjectMember> members;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

}
