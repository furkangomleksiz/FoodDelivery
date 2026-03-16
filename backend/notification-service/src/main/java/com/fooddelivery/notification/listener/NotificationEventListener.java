package com.fooddelivery.notification.listener;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.BaseEvent;
import com.fooddelivery.notification.domain.EventDedupe;
import com.fooddelivery.notification.repository.EventDedupeRepository;
import com.fooddelivery.notification.service.NotificationService;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class NotificationEventListener {

    private static final int MAX_RETRIES = 3;

    private final NotificationService notificationService;
    private final EventDedupeRepository eventDedupeRepository;
    private final ObjectMapper objectMapper;
    private final RabbitTemplate rabbitTemplate;

    public NotificationEventListener(NotificationService notificationService,
                                    EventDedupeRepository eventDedupeRepository,
                                    ObjectMapper objectMapper,
                                    RabbitTemplate rabbitTemplate) {
        this.notificationService = notificationService;
        this.eventDedupeRepository = eventDedupeRepository;
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "notification.queue", ackMode = "MANUAL")
    public void handleNotificationEvent(Message message, Channel channel) throws IOException {
        String messageBody = new String(message.getBody());
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            BaseEvent event = objectMapper.readValue(messageBody, BaseEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received notification event: {}", event.getClass().getSimpleName());

            if (isDuplicate(event.getEventId(), event.getClass().getSimpleName())) {
                log.warn("Duplicate event detected, skipping: {}", event.getEventId());
                channel.basicAck(deliveryTag, false);
                return;
            }

            notificationService.sendNotification(
                event.getEventId(),
                event.getClass().getSimpleName(),
                "customer@example.com",
                "Event: " + event.getClass().getSimpleName()
            );

            channel.basicAck(deliveryTag, false);
            log.info("Notification processed successfully");

        } catch (JsonMappingException e) {
            // Deserialization failures are not retryable — send straight to DLQ
            log.error("Unrecoverable deserialization error, sending to DLQ: {}", e.getMessage());
            channel.basicNack(deliveryTag, false, false);

        } catch (Exception e) {
            log.error("Failed to process notification event", e);

            Integer retryCount = (Integer) message.getMessageProperties().getHeaders().get("x-retry-count");
            if (retryCount == null) {
                retryCount = 0;
            }

            if (retryCount < MAX_RETRIES) {
                int nextRetry = retryCount + 1;
                log.warn("Retrying message, attempt: {}", nextRetry);
                // Ack the current delivery and republish with an incremented counter so
                // the retry limit is actually enforced (basicNack requeue cannot modify headers)
                channel.basicAck(deliveryTag, false);
                Message retryMessage = new Message(message.getBody(), new MessageProperties());
                retryMessage.getMessageProperties().getHeaders().putAll(message.getMessageProperties().getHeaders());
                retryMessage.getMessageProperties().getHeaders().put("x-retry-count", nextRetry);
                rabbitTemplate.send("notification.queue", retryMessage);
            } else {
                log.error("Max retries reached, sending to DLQ");
                channel.basicNack(deliveryTag, false, false);
            }
        } finally {
            MDC.clear();
        }
    }

    @RabbitListener(queues = "notification.dlq")
    public void handleDeadLetterQueue(String message) {
        log.error("Message arrived in DLQ: {}", message);
        // In production, this would trigger alerts, save to a database for manual review, etc.
    }

    private boolean isDuplicate(java.util.UUID eventId, String eventType) {
        try {
            EventDedupe dedupe = new EventDedupe(eventId, eventType);
            eventDedupeRepository.save(dedupe);
            return false;
        } catch (DataIntegrityViolationException e) {
            return true;
        }
    }
}
