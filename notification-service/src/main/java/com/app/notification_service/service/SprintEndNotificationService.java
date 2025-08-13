package com.app.notification_service.service;

import com.app.notification_service.client.ProjectServiceClient;
import com.app.notification_service.model.ProjectManagerInfoResponse;
import com.app.notification_service.model.SprintCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SprintEndNotificationService {

    private final TaskScheduler taskScheduler;
    private final JavaMailSender mailSender;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ProjectServiceClient projectServiceClient;

    @Value("${notification.mail.sender}")
    private String senderEmail;

    public void scheduleSprintEndNotification(SprintCreatedEvent event) {
        LocalDate notificationDate = event.getEndDate().minusDays(1);
        Instant scheduledTime = notificationDate.atStartOfDay(ZoneId.systemDefault()).toInstant();

        taskScheduler.schedule(
            () -> sendSprintEndNotification(event),
            scheduledTime
        );

        log.info("'{}' sprinti için bitiş bildirimi {} tarihine zamanlandı", 
                 event.getSprintName(), notificationDate);
    }

    private void sendSprintEndNotification(SprintCreatedEvent event) {
        try {
            ProjectManagerInfoResponse managerInfo = projectServiceClient.getProjectManagerInfo(event.getProjectId());
            List<String> recipientEmails = getRecipientEmails(managerInfo);

            if (recipientEmails.isEmpty()) {
                log.warn("'{}' sprinti için alıcı e-posta adresi bulunamadı", event.getSprintName());
                return;
            }

            SimpleMailMessage message = createMailMessage(event, recipientEmails);
            mailSender.send(message);

            log.info("'{}' sprinti için bitiş bildirimi {} alıcıya gönderildi", 
                    event.getSprintName(), recipientEmails.size());
        } catch (Exception e) {
            log.error("'{}' sprinti için bitiş bildirimi gönderilemedi", event.getSprintName(), e);
        }
    }

    private List<String> getRecipientEmails(ProjectManagerInfoResponse managerInfo) {
        List<String> emails = new ArrayList<>();
        
        String pmId = "user:id:" + managerInfo.getProjectManagerId().toString();
        String tlId = "user:id:" + managerInfo.getTeamLeaderId().toString();
        
        String pmEmail = (String) redisTemplate.opsForValue().get(pmId);
        String tlEmail = (String) redisTemplate.opsForValue().get(tlId);

        log.info("Redis'ten e-posta adresleri alınıyor - PM ID: {}, TL ID: {}", pmId, tlId);
        log.info("Bulunan e-posta adresleri - PM: {}, TL: {}", pmEmail != null ? pmEmail : "bulunamadı", 
                tlEmail != null ? tlEmail : "bulunamadı");

        if (pmEmail != null) {
            emails.add(pmEmail);
            log.info("Proje yöneticisi e-postası eklendi: {}", pmEmail);
        } else {
            log.warn("Proje yöneticisi (ID: {}) için e-posta adresi bulunamadı", pmId);
        }
        
        if (tlEmail != null) {
            emails.add(tlEmail);
            log.info("Takım lideri e-postası eklendi: {}", tlEmail);
        } else {
            log.warn("Takım lideri (ID: {}) için e-posta adresi bulunamadı", tlId);
        }

        return emails;
    }

    private SimpleMailMessage createMailMessage(SprintCreatedEvent event, List<String> recipientEmails) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(recipientEmails.toArray(new String[0]));
        message.setSubject("Sprint Bitiş Uyarısı - " + event.getSprintName());
        message.setText(String.format("""
            Sayın Yetkili,

            "%s" isimli sprint yarın (%s) sona erecektir. Lütfen gerekli kontrolleri yapınız.

            Sprint Detayları:
            Sprint: %s
            Başlangıç Tarihi: %s
            Bitiş Tarihi: %s

            İyi çalışmalar.""",
            event.getSprintName(),
            event.getEndDate(),
            event.getSprintName(),
            event.getStartDate(),
            event.getEndDate()
        ));
        
        return message;
    }
}