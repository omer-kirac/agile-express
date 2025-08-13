package com.app.task_service.service;

import com.app.task_service.config.TaskEventPublisher;
import com.app.task_service.dto.TaskUpdateRequest;
import com.app.task_service.enums.TaskStatus;
import com.app.task_service.event.TaskCreatedEvent;
import com.app.task_service.event.TaskDeletedEvent;
import com.app.task_service.event.TaskEvent;
import com.app.task_service.exception.*;
import com.app.task_service.model.Task;
import com.app.task_service.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {
    
    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);
    private static final String TASK_NOT_FOUND_MESSAGE = "Task bulunamadı: %d";

    private final TaskRepository taskRepository;
    private final TaskEventPublisher taskEventPublisher;


    public List<Task> getTasksBySprintId(Long sprintId) {
        return taskRepository.findBySprintId(sprintId);
    }


    public Task createTask(Task task, Long sprintId, Long projectId) {

        if (taskRepository.existsByTitleAndProjectId(task.getTitle(), projectId)) {
            logger.warn("Task oluşturma hatası: '{}' başlıklı task zaten mevcut", task.getTitle());
            throw new BusinessLogicException(ErrorCode.TASK_ALREADY_EXISTS,
                String.format("'%s' isimli task zaten mevcut", task.getTitle()));
        }

        task.setSprintId(sprintId);
        task.setProjectId(projectId);
        task.setStatus(TaskStatus.BACKLOG);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        
        try {
            Task savedTask = taskRepository.save(task);
            logger.info("Yeni task oluşturuldu: {}", savedTask.getTitle());
            
            // TaskCreatedEvent publish et
            TaskCreatedEvent event = new TaskCreatedEvent(savedTask.getId(), sprintId, projectId);
            taskEventPublisher.publishSprintCreatedEvent(event);
            
            // TaskEvent publish et
            TaskEvent taskEvent = new TaskEvent(
                savedTask.getId(),
                savedTask.getTitle(),
                savedTask.getDescription(),
                savedTask.getAssigneeId(),
                savedTask.getStatus(),
                savedTask.getStoryPoints(),
                projectId,
                sprintId
            );
            taskEventPublisher.publishTaskEvent(savedTask.getId(), taskEvent);
            
            return savedTask;
        } catch (Exception e) {
            logger.error("Task oluşturulurken hata oluştu: {}", e.getMessage());
            throw new ValidationException("Task oluşturulurken bir hata oluştu");
        }
    }

    public Task updateTask(Long id, TaskUpdateRequest updateRequest) {
        return taskRepository.findById(id)
                .map(existingTask -> {
                    // Eğer başlık değiştiriliyorsa ve yeni başlık başka bir task'ta kullanılıyorsa hata fırlat
                    if (updateRequest.getTitle() != null &&
                        !updateRequest.getTitle().equals(existingTask.getTitle()) &&
                        taskRepository.existsByTitleAndProjectId(updateRequest.getTitle(), existingTask.getProjectId())) {
                        logger.warn("Task güncelleme hatası: '{}' başlıklı task zaten mevcut", updateRequest.getTitle());
                        throw new BusinessLogicException(ErrorCode.TASK_ALREADY_EXISTS,
                            String.format("'%s' isimli task zaten mevcut", updateRequest.getTitle()));
                    }

                    try {
                        if (updateRequest.getTitle() != null) {
                            existingTask.setTitle(updateRequest.getTitle());
                        }
                        if (updateRequest.getDescription() != null) {
                            existingTask.setDescription(updateRequest.getDescription());
                        }
                        if (updateRequest.getAssigneeId() != null) {
                            existingTask.setAssigneeId(updateRequest.getAssigneeId());
                        }
                        if (updateRequest.getStoryPoints() != null) {
                            existingTask.setStoryPoints(updateRequest.getStoryPoints());
                        }
                        existingTask.setUpdatedAt(LocalDateTime.now());
                        Task updatedTask = taskRepository.save(existingTask);
                        logger.info("Task güncellendi: {}", updatedTask.getTitle());
                        
                        // Task güncellendiğinde TaskEvent publish et
                        TaskEvent taskEvent = new TaskEvent(
                            updatedTask.getId(),
                            updatedTask.getTitle(),
                            updatedTask.getDescription(),
                            updatedTask.getAssigneeId(),
                            updatedTask.getStatus(),
                            updatedTask.getStoryPoints(),
                            updatedTask.getProjectId(),
                            updatedTask.getSprintId()
                        );
                        taskEventPublisher.publishTaskEvent(updatedTask.getId(), taskEvent);
                        
                        return updatedTask;
                    } catch (Exception e) {
                        logger.error("Task güncellenirken hata oluştu: {}", e.getMessage());
                        throw new ValidationException("Task güncellenirken bir hata oluştu");
                    }
                })
                .orElseThrow(() -> {
                    logger.warn("Task bulunamadı: {}", id);
                    return new BusinessLogicException(ErrorCode.TASK_NOT_FOUND,
                        String.format(TASK_NOT_FOUND_MESSAGE, id));
                });
    }

    public Task updateTaskStatus(Long id, TaskStatus status, Long userId, boolean isTeamMember) {
        return taskRepository.findById(id)
                .map(existingTask -> {
                    // Eğer kullanıcı TEAM_MEMBER ise ve task kendisine atanmamışsa hata fırlat
                    if (isTeamMember && !existingTask.getAssigneeId().equals(userId)) {
                        logger.warn("Yetkisiz task durum güncelleme denemesi - UserId: {}, TaskId: {}", userId, id);
                        throw new BusinessLogicException(ErrorCode.UNAUTHORIZED_TASK_UPDATE,
                            "Her kullanıcı sadece kendine ait görevin durumunu güncelleyebilir");
                    }

                    try {
                        existingTask.setStatus(status);
                        existingTask.setUpdatedAt(LocalDateTime.now());
                        Task updatedTask = taskRepository.save(existingTask);
                        logger.info("Task durumu güncellendi - TaskId: {}, Yeni Durum: {}", id, status);
                        
                        // Status güncellendiğinde TaskEvent publish et
                        TaskEvent taskEvent = new TaskEvent(
                            updatedTask.getId(),
                            updatedTask.getTitle(),
                            updatedTask.getDescription(),
                            updatedTask.getAssigneeId(),
                            updatedTask.getStatus(),
                            updatedTask.getStoryPoints(),
                            updatedTask.getProjectId(),
                            updatedTask.getSprintId()
                        );
                        taskEventPublisher.publishTaskEvent(updatedTask.getId(), taskEvent);
                        
                        return updatedTask;
                    } catch (Exception e) {
                        logger.error("Task durumu güncellenirken hata oluştu: {}", e.getMessage());
                        throw new ValidationException("Task durumu güncellenirken bir hata oluştu");
                    }
                })
                .orElseThrow(() -> {
                    logger.warn("Task bulunamadı: {}", id);
                    return new BusinessLogicException(ErrorCode.TASK_NOT_FOUND,
                        String.format(TASK_NOT_FOUND_MESSAGE, id));
                });
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new BusinessLogicException(ErrorCode.TASK_NOT_FOUND,
                String.format(TASK_NOT_FOUND_MESSAGE, id)));
        
        TaskDeletedEvent event = TaskDeletedEvent.builder()
            .taskId(task.getId())
            .sprintId(task.getSprintId())
            .build();
        taskEventPublisher.publishTaskDeletedEvent(event);

        taskRepository.deleteById(id);
        logger.info("Task silindi - TaskId: {}", id);
    }

    public boolean existsById(Long id) {
        return taskRepository.existsById(id);
    }

    @Transactional
    public void removeAssigneeFromProjectTasks(Long projectId, Long assigneeId) {
        try {

            List<Task> tasksToUpdate = taskRepository.findByProjectIdAndAssigneeId(projectId, assigneeId);
            
            if (tasksToUpdate.isEmpty()) {
                logger.info("Güncelleme yapılacak task bulunamadı - ProjectId: {}, AssigneeId: {}", projectId, assigneeId);
                return;
            }


            for (Task task : tasksToUpdate) {
                task.setAssigneeId(null);
                task.setUpdatedAt(LocalDateTime.now());
                Task updatedTask = taskRepository.save(task);
                logger.info("Task'ten assignee kaldırıldı - TaskId: {}", task.getId());

                // Her task için event yayınla
                TaskEvent taskEvent = new TaskEvent(
                    updatedTask.getId(),
                    updatedTask.getTitle(),
                    updatedTask.getDescription(),
                    null, // assigneeId artık null
                    updatedTask.getStatus(),
                    updatedTask.getStoryPoints(),
                    updatedTask.getProjectId(),
                    updatedTask.getSprintId()
                );
                taskEventPublisher.publishTaskEvent(updatedTask.getId(), taskEvent);
            }
        } catch (Exception e) {
            logger.error("Proje task'lerinden assignee kaldırılırken hata oluştu - ProjectId: {}, AssigneeId: {}, Error: {}", 
                      projectId, assigneeId, e.getMessage());
            throw new BusinessLogicException(ErrorCode.UNAUTHORIZED_ACCESS, "Bunun için yetkiniz bulunmamakta");
        }
    }

} 