package com.fooddelivery.notification.service;

import com.fooddelivery.notification.domain.NotificationLog;
import com.fooddelivery.notification.repository.NotificationLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
public class NotificationService {


    private final NotificationLogRepository notificationLogRepository;

    public NotificationService(NotificationLogRepository notificationLogRepository) {
        this.notificationLogRepository = notificationLogRepository;
    }

    @Transactional
    public void sendNotification(UUID eventId, String type, String recipient, String message) {
        log.info("Sending notification - Type: {}, Recipient: {}, Message: {}", 
            type, recipient, message);

        // In a real system, this would integrate with email/SMS/push notification services
        // For now, we just log it
        
        NotificationLog notificationLog = new NotificationLog(eventId, type, recipient, message);
        notificationLogRepository.save(notificationLog);

        log.info("Notification sent successfully - EventId: {}", eventId);
    }
}
