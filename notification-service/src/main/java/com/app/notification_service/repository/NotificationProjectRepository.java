package com.app.notification_service.repository;

import com.app.notification_service.entity.NotificationProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NotificationProjectRepository extends JpaRepository<NotificationProject, Long> {
    Optional<NotificationProject> findByProjectId(Long projectId);
}