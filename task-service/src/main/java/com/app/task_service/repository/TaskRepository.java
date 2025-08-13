package com.app.task_service.repository;


import com.app.task_service.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    
    List<Task> findBySprintId(Long sprintId);
    
    List<Task> findByProjectIdAndAssigneeId(Long projectId, Long assigneeId);
    
    boolean existsByTitleAndProjectId(String title, Long projectId);
} 