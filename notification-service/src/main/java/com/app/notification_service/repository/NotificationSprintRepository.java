package com.app.notification_service.repository;

import com.app.notification_service.entity.NotificationSprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NotificationSprintRepository extends JpaRepository<NotificationSprint, Long> {
    Optional<NotificationSprint> findBySprintId(Long sprintId);
}