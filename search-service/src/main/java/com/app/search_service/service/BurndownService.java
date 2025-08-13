package com.app.search_service.service;

import com.app.search_service.document.TaskDocument;
import com.app.search_service.event.TaskEvent;
import com.app.search_service.model.TaskStatus;
import com.app.search_service.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BurndownService {

    private final ElasticsearchOperations elasticsearchOperations;
    private final TaskRepository taskRepository;
    private static final String BURNDOWN_INDEX = "burndown";

    public void processBurndownData(TaskEvent taskEvent) {
        if (!isValidTaskEvent(taskEvent)) {
            log.warn("SprintId veya StoryPoints null: {}", taskEvent);
            return;
        }

        try {
            log.info("Burndown verisi işleniyor. TaskId: {}, SprintId: {}, Status: {}, StoryPoints: {}",
                    taskEvent.getTaskId(), taskEvent.getSprintId(), taskEvent.getStatus(), taskEvent.getStoryPoints());

            TaskChangeInfo changeInfo = analyzeTaskChange(taskEvent);

            if (changeInfo.shouldCreateRecord) {
                createBurndownRecord(taskEvent, changeInfo);
                log.info("Veri başarıyla kaydedildi. Sprint: {}, Toplam SP: {}, Kalan SP: {}",
                        taskEvent.getSprintId(), changeInfo.sprintPoints.totalPoints, changeInfo.sprintPoints.remainingPoints);
            } else {
                log.info("Task güncellendi fakat burndown verisi oluşturulmadı. Sebep: {}", changeInfo.reason);
            }

        } catch (Exception e) {
            log.error("Burndown verisi kaydedilirken hata oluştu", e);
            e.printStackTrace();
        }
    }

    private boolean isValidTaskEvent(TaskEvent taskEvent) {
        return taskEvent.getSprintId() != null && taskEvent.getStoryPoints() != null;
    }

    private TaskChangeInfo analyzeTaskChange(TaskEvent taskEvent) {
        List<TaskDocument> sprintTasks = taskRepository.findBySprintId(taskEvent.getSprintId());
        log.info("Sprint {} için {} adet task bulundu", taskEvent.getSprintId(), sprintTasks.size());

        Optional<TaskDocument> existingTaskOpt = findExistingTask(sprintTasks, taskEvent.getTaskId());
        boolean isNewTask = !existingTaskOpt.isPresent();

        log.info("TaskId {} için kontrol - Yeni task mi: {}", taskEvent.getTaskId(), isNewTask);

        boolean statusChanged = false;
        if (!isNewTask) {
            statusChanged = hasStatusChanged(existingTaskOpt.get(), taskEvent);
        }

        boolean shouldCreateRecord = isNewTask || statusChanged;
        String reason = determineChangeReason(isNewTask, statusChanged, taskEvent);

        log.info("Kayıt oluşturma kontrolü - ShouldCreate: {}, Sebep: {}", shouldCreateRecord, reason);

        SprintStoryPoints sprintPoints = calculateSprintStoryPoints(taskEvent.getSprintId(), taskEvent, isNewTask);

        return new TaskChangeInfo(shouldCreateRecord, reason, sprintPoints);
    }

    private Optional<TaskDocument> findExistingTask(List<TaskDocument> sprintTasks, Long taskId) {
        return sprintTasks.stream()
                .filter(task -> task.getTaskId().equals(taskId))
                .findFirst();
    }

    private boolean hasStatusChanged(TaskDocument existingTask, TaskEvent taskEvent) {
        return !existingTask.getStatus().equals(taskEvent.getStatus()) &&
                (TaskStatus.DONE.equals(taskEvent.getStatus()) || TaskStatus.DONE.equals(existingTask.getStatus()));
    }

    private String determineChangeReason(boolean isNewTask, boolean statusChanged, TaskEvent taskEvent) {
        if (isNewTask) {
            return "Yeni task eklendi";
        }

        if (!statusChanged) {
            return "Durum değişikliği yok";
        }

        return TaskStatus.DONE.equals(taskEvent.getStatus()) ?
                "Task DONE durumuna geçti" : "Task DONE durumundan çıkarıldı";
    }

    private void createBurndownRecord(TaskEvent taskEvent, TaskChangeInfo changeInfo) {
        Map<String, Object> document = new HashMap<>();
        document.put("sprintId", taskEvent.getSprintId());

        String timestamp = LocalDateTime.now(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"));
        document.put("date", timestamp);

        document.put("remainingStoryPoints", changeInfo.sprintPoints.remainingPoints);
        document.put("totalStoryPoints", changeInfo.sprintPoints.totalPoints);
        document.put("taskId", taskEvent.getTaskId());
        document.put("status", taskEvent.getStatus().toString());

        log.info("Elasticsearch'e kaydedilecek veri: {}", document);
        elasticsearchOperations.save(document, IndexCoordinates.of(BURNDOWN_INDEX));
    }

    private SprintStoryPoints calculateSprintStoryPoints(Long sprintId, TaskEvent currentEvent, boolean isNewTask) {
        List<TaskDocument> sprintTasks = taskRepository.findBySprintId(sprintId);

        double totalPoints = 0;
        double completedPoints = 0;

        for (TaskDocument task : sprintTasks) {
            if (isCurrentTaskBeingUpdated(task, currentEvent, isNewTask)) {
                totalPoints += currentEvent.getStoryPoints();
                if (TaskStatus.DONE.equals(currentEvent.getStatus())) {
                    completedPoints += currentEvent.getStoryPoints();
                }
            } else {
                totalPoints += task.getStoryPoints();
                if (TaskStatus.DONE.equals(task.getStatus())) {
                    completedPoints += task.getStoryPoints();
                }
            }
        }

        if (isNewTask) {
            totalPoints += currentEvent.getStoryPoints();
            if (TaskStatus.DONE.equals(currentEvent.getStatus())) {
                completedPoints += currentEvent.getStoryPoints();
            }
        }

        log.info("Sprint {} için hesaplama - Toplam SP: {}, Tamamlanan SP: {}, Kalan SP: {}",
                sprintId, totalPoints, completedPoints, (totalPoints - completedPoints));

        return new SprintStoryPoints(totalPoints, totalPoints - completedPoints);
    }

    private boolean isCurrentTaskBeingUpdated(TaskDocument task, TaskEvent currentEvent, boolean isNewTask) {
        return task.getTaskId().equals(currentEvent.getTaskId()) && !isNewTask;
    }

    private static class TaskChangeInfo {
        final boolean shouldCreateRecord;
        final String reason;
        final SprintStoryPoints sprintPoints;

        TaskChangeInfo(boolean shouldCreateRecord, String reason, SprintStoryPoints sprintPoints) {
            this.shouldCreateRecord = shouldCreateRecord;
            this.reason = reason;
            this.sprintPoints = sprintPoints;
        }
    }

    private static class SprintStoryPoints {
        final double totalPoints;
        final double remainingPoints;

        SprintStoryPoints(double totalPoints, double remainingPoints) {
            this.totalPoints = totalPoints;
            this.remainingPoints = remainingPoints;
        }
    }
}