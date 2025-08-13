package com.app.sprint_service.repository;

import com.app.sprint_service.enums.TaskType;
import com.app.sprint_service.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskStatusRepository extends JpaRepository<TaskStatus, Long> {

    Optional<TaskStatus> findBySprintIdAndTaskId(Long sprintId, Long taskId);

    @Query("SELECT ts.taskId FROM TaskStatus ts WHERE ts.sprintId = :sprintId")
    List<Long> findTaskIdsBySprintId(@Param("sprintId") Long sprintId);

    void deleteBySprintId(Long sprintId);

    void deleteBySprintIdAndTaskId(Long sprintId, Long taskId);
} 