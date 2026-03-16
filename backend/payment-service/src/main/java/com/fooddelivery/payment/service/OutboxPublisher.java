package com.fooddelivery.payment.service;

import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.payment.domain.OutboxEvent;
import com.fooddelivery.payment.repository.OutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
public class OutboxPublisher {


    private final OutboxEventRepository outboxEventRepository;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository,
                          RabbitTemplate rabbitTemplate) {
        this.outboxEventRepository = outboxEventRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishEvents() {
        List<OutboxEvent> unpublishedEvents = outboxEventRepository
            .findTop100ByPublishedFalseOrderByCreatedAtAsc();

        if (unpublishedEvents.isEmpty()) {
            return;
        }

        log.info("Publishing {} outbox events", unpublishedEvents.size());

        for (OutboxEvent event : unpublishedEvents) {
            try {
                MDC.put("correlationId", event.getCorrelationId());

                rabbitTemplate.convertAndSend(
                    EventConstants.EXCHANGE_NAME,
                    event.getRoutingKey(),
                    event.getPayload(),
                    message -> {
                        message.getMessageProperties().setHeader(
                            EventConstants.CORRELATION_ID_HEADER,
                            event.getCorrelationId()
                        );
                        return message;
                    }
                );

                event.setPublished(true);
                event.setPublishedAt(Instant.now());
                outboxEventRepository.save(event);

                log.info("Published event: {} with routing key: {}", 
                    event.getEventType(), event.getRoutingKey());
            } catch (Exception e) {
                log.error("Failed to publish event: {}", event.getId(), e);
            } finally {
                MDC.clear();
            }
        }
    }
}
