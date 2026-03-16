package com.fooddelivery.courier.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.events.FoodPreparedEvent;
import com.fooddelivery.courier.service.CourierService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FoodPreparedEventListener {

    private final CourierService courierService;
    private final ObjectMapper objectMapper;

    public FoodPreparedEventListener(CourierService courierService, ObjectMapper objectMapper) {
        this.courierService = courierService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "courier.queue")
    public void handleFoodPrepared(String message) {
        try {
            FoodPreparedEvent event = objectMapper.readValue(message, FoodPreparedEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received FoodPreparedEvent for order: {}", event.getOrderId());

            boolean processed = courierService.processFoodPrepared(
                event.getOrderId(),
                event.getEventId(),
                event.getCorrelationId()
            );

            if (!processed) {
                log.warn("Duplicate FoodPreparedEvent, skipping: {}", event.getEventId());
            }
        } catch (Exception e) {
            log.error("Failed to process FoodPreparedEvent", e);
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
    }
}
