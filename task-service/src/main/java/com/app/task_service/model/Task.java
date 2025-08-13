package com.app.task_service.model;


import com.app.task_service.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "TASK")
@Data
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "TITLE",nullable = false)
    private String title;

    @Column(name = "DESCRIPTION",nullable = false)
    private String description;

    @Column(name = "PROJECT_ID",nullable = false)
    private Long projectId;

    @Column(name = "SPRINT_ID",nullable = false)
    private Long sprintId;

    @Column(name = "ASSIGNEE_ID", nullable = true)
    private Long assigneeId;

    @Column(name = "STATUS",nullable = false)
    private TaskStatus status;

    @Column(name = "STORY_POINT",nullable = false)
    private Long storyPoints;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;
}
