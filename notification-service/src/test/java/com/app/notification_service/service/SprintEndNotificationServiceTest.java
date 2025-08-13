package com.app.notification_service.service;

import com.app.notification_service.client.ProjectServiceClient;
import com.app.notification_service.model.ProjectManagerInfoResponse;
import com.app.notification_service.model.SprintCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SprintEndNotificationServiceTest {

    @Mock
    private TaskScheduler taskScheduler;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ProjectServiceClient projectServiceClient;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private SprintEndNotificationService sprintEndNotificationService;

    @Captor
    private ArgumentCaptor<Runnable> runnableCaptor;

    @Captor
    private ArgumentCaptor<SimpleMailMessage> messageCaptor;

    private SprintCreatedEvent sprintEvent;
    private ProjectManagerInfoResponse managerInfo;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(sprintEndNotificationService, "senderEmail", "test@example.com");
        
        // Test verilerini hazırla
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(14);

        sprintEvent = new SprintCreatedEvent();
        sprintEvent.setSprintId(1L);
        sprintEvent.setProjectId(1L);
        sprintEvent.setSprintName("Test Sprint");
        sprintEvent.setStartDate(startDate);
        sprintEvent.setEndDate(endDate);

        managerInfo = new ProjectManagerInfoResponse();
        managerInfo.setProjectManagerId(1L);
        managerInfo.setTeamLeaderId(2L);
    }

    @Test
    void scheduleSprintEndNotification_ShouldScheduleNotification() {
        LocalDate notificationDate = sprintEvent.getEndDate().minusDays(1);
        Instant scheduledTime = notificationDate.atStartOfDay(ZoneId.systemDefault()).toInstant();

        sprintEndNotificationService.scheduleSprintEndNotification(sprintEvent);

        verify(taskScheduler).schedule(runnableCaptor.capture(), eq(scheduledTime));
        assertNotNull(runnableCaptor.getValue());
    }

    @Test
    void sendSprintEndNotification_ShouldSendEmailToAllRecipients() {
        // Redis mock ayarları
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:id:1")).thenReturn("pm@example.com");
        when(valueOperations.get("user:id:2")).thenReturn("tl@example.com");
        
        // ProjectServiceClient'tan yönetici bilgilerini döndür
        when(projectServiceClient.getProjectManagerInfo(1L)).thenReturn(managerInfo);

        // Zamanlanmış görevi çalıştır
        sprintEndNotificationService.scheduleSprintEndNotification(sprintEvent);
        verify(taskScheduler).schedule(runnableCaptor.capture(), any(Instant.class));
        runnableCaptor.getValue().run();

        // E-posta gönderimini doğrula
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();

        assertEquals("test@example.com", message.getFrom());
        assertArrayEquals(new String[]{"pm@example.com", "tl@example.com"}, message.getTo());
        assertTrue(message.getSubject().contains("Test Sprint"));
        assertTrue(message.getText().contains("Test Sprint"));
    }

    @Test
    void sendSprintEndNotification_ShouldHandleNoRecipients() {
        // Redis mock ayarları
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(any())).thenReturn(null);
        
        // ProjectServiceClient'tan yönetici bilgilerini döndür
        when(projectServiceClient.getProjectManagerInfo(1L)).thenReturn(managerInfo);

        // Zamanlanmış görevi çalıştır
        sprintEndNotificationService.scheduleSprintEndNotification(sprintEvent);
        verify(taskScheduler).schedule(runnableCaptor.capture(), any(Instant.class));
        runnableCaptor.getValue().run();

        // E-posta gönderilmediğini doğrula
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendSprintEndNotification_ShouldHandleProjectServiceError() {
        // ProjectServiceClient'tan hata fırlat
        when(projectServiceClient.getProjectManagerInfo(1L)).thenThrow(new RuntimeException("Service unavailable"));

        // Zamanlanmış görevi çalıştır
        sprintEndNotificationService.scheduleSprintEndNotification(sprintEvent);
        verify(taskScheduler).schedule(runnableCaptor.capture(), any(Instant.class));
        runnableCaptor.getValue().run();

        // E-posta gönderilmediğini doğrula
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendSprintEndNotification_ShouldHandlePartialRecipients() {
        // Redis mock ayarları
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:id:1")).thenReturn("pm@example.com");
        when(valueOperations.get("user:id:2")).thenReturn(null);
        
        when(projectServiceClient.getProjectManagerInfo(1L)).thenReturn(managerInfo);

        // Zamanlanmış görevi çalıştır
        sprintEndNotificationService.scheduleSprintEndNotification(sprintEvent);
        verify(taskScheduler).schedule(runnableCaptor.capture(), any(Instant.class));
        runnableCaptor.getValue().run();

        // E-posta gönderimini doğrula
        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage message = messageCaptor.getValue();

        assertEquals("test@example.com", message.getFrom());
        assertArrayEquals(new String[]{"pm@example.com"}, message.getTo());
    }
}
