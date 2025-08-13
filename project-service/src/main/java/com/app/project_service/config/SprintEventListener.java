package com.app.project_service.config;

import com.app.project_service.event.SprintCreatedEvent;
import com.app.project_service.event.SprintCreationFailedEvent;
import com.app.project_service.model.Project;
import com.app.project_service.model.ProjectSprint;
import com.app.project_service.repository.ProjectRepository;
import com.app.project_service.repository.ProjectSprintRepository;
import com.app.project_service.service.ProjectService;
import com.app.project_service.service.ProjectTimestampService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class SprintEventListener {

    private final ProjectRepository projectRepository;
    private final ProjectSprintRepository projectSprintRepository;
    private final ProjectService projectService;
    private final ProjectTimestampService projectTimestampService;
    private final KafkaTemplate<String, SprintCreationFailedEvent> sprintFailedEventKafkaTemplate;

    @KafkaListener(topics = "sprint-created-topic", groupId = "project-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void handleSprintCreated(SprintCreatedEvent event) {
        try {
            log.info("Kafka'dan sprint-created event alındı -> Sprint ID: {}, Project ID: {}",
                    event.getSprintId(), event.getProjectId());

            Long sprintId = event.getSprintId();
            Long projectId = event.getProjectId();


            if (!projectRepository.existsById(projectId)) {
                log.error("Project bulunamadı ID: {}", projectId);
                publishSprintCreationFailedEvent(sprintId, projectId, "Proje bulunamadı");
                return;
            }


            ProjectSprint existingRelation = projectSprintRepository.findByProjectIdAndSprintId(projectId, sprintId);

            if (existingRelation == null) {

                ProjectSprint projectSprint = new ProjectSprint(projectId, sprintId);
                projectSprintRepository.save(projectSprint);
                

                projectTimestampService.updateProjectTimestamp(projectId);
                
                log.info("Sprint ID {} proje ID {}'ye başarıyla eklendi.Proje İsmi:{} ", sprintId, projectId,projectService.getProjectById(projectId).getProjectName());
            } else {
                log.info("Sprint ID {} zaten proje ID {} içinde mevcut, işlem atlandı.", sprintId, projectId);
            }
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            log.info("Sprint ID {} proje ID {} ilişkisi zaten mevcut (concurrent insert).", event.getSprintId(), event.getProjectId());
        } catch (Exception e) {
            log.error("Sprint event işlenirken beklenmeyen hata oluştu: ", e);
            publishSprintCreationFailedEvent(event.getSprintId(), event.getProjectId(), "İşlem sırasında hata oluştu: " + e.getMessage());
        }
    }



    private void publishSprintCreationFailedEvent(Long sprintId, Long projectId, String reason) {
        try {
            SprintCreationFailedEvent failedEvent = new SprintCreationFailedEvent(
                sprintId,
                projectId,
                reason,
                LocalDateTime.now().toString()
            );

            sprintFailedEventKafkaTemplate.send("sprint-creation-failed-topic", failedEvent);
            log.info("SprintCreationFailedEvent yayınlandı -> Sprint ID: {}, Project ID: {}, Sebep: {}", 
                    sprintId, projectId, reason);
        } catch (Exception e) {
            log.error("SprintCreationFailedEvent yayınlanırken hata oluştu: ", e);
        }
    }
}
