package com.fooddelivery.courier.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.courier.domain.OutboxEvent;
import com.fooddelivery.courier.repository.OutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class OutboxPublisher {

    public static final String INTERNAL_COMPLETE_DELIVERY = "INTERNAL_COMPLETE_DELIVERY";

    private final OutboxEventRepository outboxEventRepository;
    private final RabbitTemplate rabbitTemplate;
    private final CourierService courierService;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository,
                           RabbitTemplate rabbitTemplate,
                           CourierService courierService,
                           ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.courierService = courierService;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void publishEvents() {
        List<OutboxEvent> dueEvents = outboxEventRepository
            .findTop100ByPublishedFalseAndScheduledAtLessThanEqualOrderByScheduledAtAsc(Instant.now());

        if (dueEvents.isEmpty()) {
            return;
        }

        log.info("Processing {} due outbox events", dueEvents.size());

        for (OutboxEvent event : dueEvents) {
            try {
                MDC.put("correlationId", event.getCorrelationId());

                if (INTERNAL_COMPLETE_DELIVERY.equals(event.getEventType())) {
                    UUID courierId = objectMapper.readValue(event.getPayload(), UUID.class);
                    courierService.completeDelivery(courierId);
                    log.info("Completed delivery for courier: {}", courierId);
                } else {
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
                    log.info("Published event: {} routing key: {}", event.getEventType(), event.getRoutingKey());
                }

                event.setPublished(true);
                event.setPublishedAt(Instant.now());
                outboxEventRepository.save(event);

            } catch (Exception e) {
                log.error("Failed to process outbox event: {}", event.getId(), e);
            } finally {
                MDC.clear();
            }
        }
    }
}
