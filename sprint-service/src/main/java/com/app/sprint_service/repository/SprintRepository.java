package com.app.sprint_service.repository;

import com.app.sprint_service.enums.SprintStatus;
import com.app.sprint_service.model.Sprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long> {

    Optional<Sprint> findByProjectIdAndSprintName(Long projectId, String sprintName);

    List<Sprint> findByProjectId(Long projectId);
}