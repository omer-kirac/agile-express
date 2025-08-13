package com.app.sprint_service.service;

import com.app.sprint_service.event.ProjectDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectEventConsumerService {

    private final SprintService sprintService;

    @KafkaListener(topics = "project-deleted-events-topic", groupId = "sprint-service-group", containerFactory = "projectDeletedListenerContainerFactory")
    @Transactional
    public void handleProjectDeletedEvent(
            @Payload ProjectDeletedEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        
        log.info("ProjectDeletedEvent alındı - Topic: {}, Partition: {}, Offset: {}, ProjectId: {}, ProjectName: {}", 
                topic, partition, offset, event.getProjectId(), event.getProjectName());

        if (event.getSprintIds() == null || event.getSprintIds().isEmpty()) {
            log.warn("ProjectDeletedEvent'te sprint ID'leri bulunamadı - ProjectId: {}", event.getProjectId());
            return;
        }

        for (Long sprintId : event.getSprintIds()) {
            try {
                sprintService.deleteSprint(sprintId);
                log.info("Sprint başarıyla silindi - SprintId: {}, ProjectId: {}", sprintId, event.getProjectId());
            } catch (RuntimeException e) {
                log.error("Sprint silme hatası - SprintId: {}, ProjectId: {}, Hata: {}", 
                        sprintId, event.getProjectId(), e.getMessage());
            }
        }
    }
}