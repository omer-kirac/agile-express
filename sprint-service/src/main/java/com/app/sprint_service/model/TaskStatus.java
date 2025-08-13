package com.app.sprint_service.model;

import com.app.sprint_service.enums.TaskType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "TASK_STATUS", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"SPRINT_ID", "TASK_ID", "TASK_TYPE"}))
@Data
public class TaskStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "SPRINT_ID", nullable = false)
    private Long sprintId;

    @Column(name = "TASK_ID", nullable = false)
    private Long taskId;

    @Enumerated(EnumType.STRING)
    @Column(name = "TASK_TYPE", nullable = false)
    private TaskType taskType;


    public TaskStatus() {}

    public TaskStatus(Long sprintId, Long taskId, TaskType taskType) {
        this.sprintId = sprintId;
        this.taskId = taskId;
        this.taskType = taskType;
    }
} 