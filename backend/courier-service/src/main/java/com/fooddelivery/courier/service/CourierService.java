package com.fooddelivery.courier.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.contracts.events.CourierAssignedEvent;
import com.fooddelivery.contracts.events.DeliveryStatusChangedEvent;
import com.fooddelivery.courier.domain.Courier;
import com.fooddelivery.courier.domain.CourierStatus;
import com.fooddelivery.courier.domain.EventDedupe;
import com.fooddelivery.courier.domain.OutboxEvent;
import com.fooddelivery.courier.dto.CourierResponse;
import com.fooddelivery.courier.repository.CourierRepository;
import com.fooddelivery.courier.repository.EventDedupeRepository;
import com.fooddelivery.courier.repository.OutboxEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CourierService {

    private final CourierRepository courierRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final EventDedupeRepository eventDedupeRepository;
    private final ObjectMapper objectMapper;

    public CourierService(CourierRepository courierRepository,
                          OutboxEventRepository outboxEventRepository,
                          EventDedupeRepository eventDedupeRepository,
                          ObjectMapper objectMapper) {
        this.courierRepository = courierRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.eventDedupeRepository = eventDedupeRepository;
        this.objectMapper = objectMapper;
    }

    public List<CourierResponse> getAllCouriers() {
        log.info("Fetching all couriers");
        return courierRepository.findAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Atomically: deduplicates the incoming event, assigns a courier, and writes all
     * delivery outbox events (COURIER_ASSIGNED, PICKED_UP, DELIVERED) plus an internal
     * completion action into the same DB transaction. If the service crashes at any point
     * after this method returns, the OutboxPublisher will pick up where it left off.
     *
     * @return false if the event was already processed (duplicate), true otherwise
     */
    @Transactional
    public boolean processFoodPrepared(UUID orderId, UUID eventId, String correlationId) {
        try {
            eventDedupeRepository.save(new EventDedupe(eventId, "FoodPreparedEvent"));
        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate FoodPreparedEvent detected, skipping: {}", eventId);
            return false;
        }

        Courier courier = courierRepository.findFirstByStatus(CourierStatus.AVAILABLE)
            .orElseThrow(() -> new RuntimeException("No available couriers"));

        courier.setStatus(CourierStatus.BUSY);
        courier.setCurrentOrderId(orderId);
        courierRepository.save(courier);

        log.info("Courier {} assigned to order {}", courier.getName(), orderId);

        Instant now = Instant.now();

        saveOutboxEvent(
            EventConstants.COURIER_ASSIGNED,
            "CourierAssignedEvent",
            new CourierAssignedEvent(correlationId, orderId, courier.getId(), courier.getName()),
            correlationId,
            now
        );
        saveOutboxEvent(
            EventConstants.DELIVERY_STATUS_CHANGED,
            "DeliveryStatusChangedEvent",
            new DeliveryStatusChangedEvent(correlationId, orderId, "PICKED_UP", courier.getId()),
            correlationId,
            now.plusSeconds(2)
        );
        saveOutboxEvent(
            EventConstants.DELIVERY_STATUS_CHANGED,
            "DeliveryStatusChangedEvent",
            new DeliveryStatusChangedEvent(correlationId, orderId, "DELIVERED", courier.getId()),
            correlationId,
            now.plusSeconds(5)
        );
        // Internal action: free up the courier after the DELIVERED event fires
        saveOutboxEvent(
            null,
            OutboxPublisher.INTERNAL_COMPLETE_DELIVERY,
            courier.getId(),
            correlationId,
            now.plusSeconds(5).plusMillis(100)
        );

        return true;
    }

    @Transactional
    public void completeDelivery(UUID courierId) {
        log.info("Completing delivery for courier: {}", courierId);

        Courier courier = courierRepository.findById(courierId)
            .orElseThrow(() -> new RuntimeException("Courier not found: " + courierId));

        courier.setStatus(CourierStatus.AVAILABLE);
        courier.setCurrentOrderId(null);
        courierRepository.save(courier);

        log.info("Courier {} is now available", courier.getName());
    }

    private void saveOutboxEvent(String routingKey, String eventType, Object payload,
                                 String correlationId, Instant scheduledAt) {
        try {
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setEventType(eventType);
            outboxEvent.setRoutingKey(routingKey);
            outboxEvent.setPayload(objectMapper.writeValueAsString(payload));
            outboxEvent.setCorrelationId(correlationId);
            outboxEvent.setScheduledAt(scheduledAt);
            outboxEventRepository.save(outboxEvent);
            log.info("Outbox event saved: {} scheduled at: {}", eventType, scheduledAt);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize outbox event: " + eventType, e);
        }
    }

    private CourierResponse mapToResponse(Courier courier) {
        CourierResponse response = new CourierResponse();
        response.setId(courier.getId());
        response.setName(courier.getName());
        response.setStatus(courier.getStatus());
        response.setCurrentOrderId(courier.getCurrentOrderId());
        return response;
    }
}
