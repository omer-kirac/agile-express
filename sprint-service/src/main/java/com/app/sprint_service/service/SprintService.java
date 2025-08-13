package com.app.sprint_service.service;

import com.app.sprint_service.config.SprintEventPublisher;
import com.app.sprint_service.enums.SprintStatus;
import com.app.sprint_service.event.SprintCreatedEvent;
import com.app.sprint_service.event.SprintDeletedEvent;
import com.app.sprint_service.exception.BusinessException;
import com.app.sprint_service.exception.ErrorCode;
import com.app.sprint_service.exception.ResourceNotFoundException;
import com.app.sprint_service.exception.ValidationException;
import com.app.sprint_service.model.Sprint;
import com.app.sprint_service.repository.SprintRepository;
import com.app.sprint_service.repository.TaskStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SprintService {

    private final SprintRepository sprintRepository;
    private final SprintEventPublisher sprintEventPublisher;
    private final TaskStatusRepository taskStatusRepository;

    public Sprint getSprintById(Long id) {
        log.info("Sprint getiriliyor - ID: {}", id);
        return sprintRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Sprint bulunamadı - ID: {}", id);
                    return new ResourceNotFoundException(ErrorCode.SPRINT_NOT_FOUND);
                });
    }

    public Sprint createSprint(Sprint sprint, Long projectId) {
        log.info("Yeni sprint oluşturuluyor - Ad: {}, Proje ID: {}", sprint.getSprintName(), projectId);

        validateSprintDates(sprint.getStartDate(), sprint.getEndDate());
        validateSprintNameUniqueness(projectId, sprint.getSprintName());

        Sprint preparedSprint = prepareSprintForCreation(sprint, projectId);
        Sprint savedSprint = sprintRepository.save(preparedSprint);

        publishSprintCreatedEvent(savedSprint, projectId);

        log.info("Sprint başarıyla oluşturuldu - ID: {}", savedSprint.getId());
        return savedSprint;
    }

    public Sprint updateSprint(Long id, Sprint updatedSprint) {
        log.info("Sprint güncelleniyor - ID: {}", id);

        Sprint existingSprint = getSprintById(id);

        validateSprintNameForUpdate(existingSprint, updatedSprint);
        validateUpdatedSprintDates(existingSprint, updatedSprint);

        Sprint updated = applySprintUpdates(existingSprint, updatedSprint);
        Sprint saved = sprintRepository.save(updated);

        log.info("Sprint başarıyla güncellendi - ID: {}", saved.getId());
        return saved;
    }

    public void deleteSprint(Long id) {
        log.info("Sprint siliniyor - ID: {}", id);

        Sprint sprint = getSprintById(id);
        List<Long> taskIds = getTaskIdsBySprintId(id);

        deleteSprintRelatedData(id);
        sprintRepository.delete(sprint);

        publishSprintDeletedEvent(sprint, taskIds);

        log.info("Sprint başarıyla silindi - ID: {}", id);
    }

    public List<Sprint> getSprintsByProjectId(Long projectId) {
        log.info("Project ID'ye göre sprint'ler getiriliyor - Project ID: {}", projectId);

        List<Sprint> sprints = sprintRepository.findByProjectId(projectId);

        log.info("Proje sprint'leri başarıyla getirildi - Project ID: {}, Sprint Sayısı: {}",
                projectId, sprints.size());
        return sprints;
    }

    // Validasyon metodları
    private void validateSprintDates(LocalDate startDate, LocalDate endDate) {
        if (isDateRangeInvalid(startDate, endDate)) {
            log.error("Sprint tarih validasyonu hatası - Başlangıç: {}, Bitiş: {}", startDate, endDate);
            throw new ValidationException(ErrorCode.INVALID_DATE_RANGE);
        }
    }

    private void validateSprintNameUniqueness(Long projectId, String sprintName) {
        if (isSprintNameExists(projectId, sprintName)) {
            log.error("Sprint adı çakışması - Ad: {}, Proje ID: {}", sprintName, projectId);
            throw new BusinessException(ErrorCode.DUPLICATE_SPRINT_NAME);
        }
    }

    private void validateSprintNameForUpdate(Sprint existingSprint, Sprint updatedSprint) {
        if (isSprintNameChangedAndExists(existingSprint, updatedSprint)) {
            log.error("Sprint adı çakışması - Ad: {}, Proje ID: {}",
                    updatedSprint.getSprintName(), existingSprint.getProjectId());
            throw new BusinessException(ErrorCode.DUPLICATE_SPRINT_NAME);
        }
    }

    private void validateUpdatedSprintDates(Sprint existingSprint, Sprint updatedSprint) {
        LocalDate startDate = getEffectiveStartDate(existingSprint, updatedSprint);
        LocalDate endDate = getEffectiveEndDate(existingSprint, updatedSprint);

        if (isDateRangeInvalid(startDate, endDate)) {
            log.error("Sprint tarih validasyonu hatası - Başlangıç: {}, Bitiş: {}", startDate, endDate);
            throw new ValidationException(ErrorCode.INVALID_DATE_RANGE);
        }
    }

    // Yardımcı metodları
    private boolean isDateRangeInvalid(LocalDate startDate, LocalDate endDate) {
        return startDate != null && endDate != null && startDate.isAfter(endDate);
    }

    private boolean isSprintNameExists(Long projectId, String sprintName) {
        return sprintRepository.findByProjectIdAndSprintName(projectId, sprintName).isPresent();
    }

    private boolean isSprintNameChangedAndExists(Sprint existing, Sprint updated) {
        return updated.getSprintName() != null &&
                !updated.getSprintName().equals(existing.getSprintName()) &&
                isSprintNameExists(existing.getProjectId(), updated.getSprintName());
    }

    private LocalDate getEffectiveStartDate(Sprint existing, Sprint updated) {
        return updated.getStartDate() != null ? updated.getStartDate() : existing.getStartDate();
    }

    private LocalDate getEffectiveEndDate(Sprint existing, Sprint updated) {
        return updated.getEndDate() != null ? updated.getEndDate() : existing.getEndDate();
    }

    private Sprint prepareSprintForCreation(Sprint sprint, Long projectId) {
        setDefaultStatusIfNeeded(sprint);
        setAuditFields(sprint);
        sprint.setProjectId(projectId);
        return sprint;
    }

    private void setDefaultStatusIfNeeded(Sprint sprint) {
        if (sprint.getStatus() == null) {
            sprint.setStatus(SprintStatus.PLANNED);
        }
    }

    private void setAuditFields(Sprint sprint) {
        LocalDateTime now = LocalDateTime.now();
        sprint.setCreatedAt(now);
        sprint.setUpdatedAt(now);
    }

    private Sprint applySprintUpdates(Sprint existing, Sprint updated) {
        updateSprintName(existing, updated);
        updateSprintDates(existing, updated);
        updateSprintStatus(existing, updated);
        existing.setUpdatedAt(LocalDateTime.now());
        return existing;
    }

    private void updateSprintName(Sprint existing, Sprint updated) {
        if (updated.getSprintName() != null) {
            existing.setSprintName(updated.getSprintName());
        }
    }

    private void updateSprintDates(Sprint existing, Sprint updated) {
        if (updated.getStartDate() != null) {
            existing.setStartDate(updated.getStartDate());
        }
        if (updated.getEndDate() != null) {
            existing.setEndDate(updated.getEndDate());
        }
    }

    private void updateSprintStatus(Sprint existing, Sprint updated) {
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
    }

    private List<Long> getTaskIdsBySprintId(Long sprintId) {
        List<Long> taskIds = taskStatusRepository.findTaskIdsBySprintId(sprintId);
        log.info("Sprint'e ait task ID'leri alındı - Sprint ID: {}, Task Sayısı: {}", sprintId, taskIds.size());
        return taskIds;
    }

    private void deleteSprintRelatedData(Long sprintId) {
        taskStatusRepository.deleteBySprintId(sprintId);
        log.info("Sprint'e ait task'lar silindi - Sprint ID: {}", sprintId);
    }

    // Event publishing metodları
    private void publishSprintCreatedEvent(Sprint sprint, Long projectId) {
        SprintCreatedEvent event = new SprintCreatedEvent(
                sprint.getId(),
                projectId,
                sprint.getSprintName(),
                sprint.getStartDate(),
                sprint.getEndDate()
        );
        sprintEventPublisher.publishSprintCreatedEvent(event);
        log.info("Kafka event yayınlandı - SprintID: {}, ProjectID: {}", sprint.getId(), projectId);
    }

    private void publishSprintDeletedEvent(Sprint sprint, List<Long> taskIds) {
        SprintDeletedEvent event = new SprintDeletedEvent(
                sprint.getId(),
                sprint.getSprintName(),
                sprint.getProjectId(),
                taskIds
        );
        sprintEventPublisher.publishSprintDeletedEvent(event);
        log.info("Kafka event yayınlandı - SprintID: {}, ProjectID: {}, Task Sayısı: {}",
                sprint.getId(), sprint.getProjectId(), taskIds.size());
    }
}