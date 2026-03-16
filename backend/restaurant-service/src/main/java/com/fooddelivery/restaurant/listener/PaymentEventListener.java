package com.fooddelivery.restaurant.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.contracts.events.FoodPreparedEvent;
import com.fooddelivery.contracts.events.PaymentAuthorizedEvent;
import com.fooddelivery.restaurant.domain.EventDedupe;
import com.fooddelivery.restaurant.domain.Restaurant;
import com.fooddelivery.restaurant.repository.EventDedupeRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PaymentEventListener {


    private final EventDedupeRepository eventDedupeRepository;
    private final RestaurantRepository restaurantRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public PaymentEventListener(EventDedupeRepository eventDedupeRepository,
                               RestaurantRepository restaurantRepository,
                               RabbitTemplate rabbitTemplate,
                               ObjectMapper objectMapper) {
        this.eventDedupeRepository = eventDedupeRepository;
        this.restaurantRepository = restaurantRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "restaurant.queue")
    public void handlePaymentAuthorized(String message) {
        try {
            PaymentAuthorizedEvent event = objectMapper.readValue(message, PaymentAuthorizedEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received PaymentAuthorizedEvent for order: {}", event.getOrderId());

            if (isDuplicate(event.getEventId(), "PaymentAuthorizedEvent")) {
                log.warn("Duplicate event detected, skipping: {}", event.getEventId());
                return;
            }

            Restaurant restaurant = restaurantRepository.findById(event.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException(
                    "Restaurant not found: " + event.getRestaurantId()));

            if (!restaurant.getActive()) {
                throw new IllegalStateException(
                    "Restaurant is not active: " + restaurant.getId());
            }

            // Simulate food preparation
            log.info("Starting food preparation for order: {} at restaurant: {}",
                event.getOrderId(), restaurant.getName());
            Thread.sleep(3000); // Simulate preparation time

            // Publish FoodPreparedEvent
            FoodPreparedEvent preparedEvent = new FoodPreparedEvent(
                event.getCorrelationId(),
                event.getOrderId(),
                restaurant.getId()
            );

            String eventJson = objectMapper.writeValueAsString(preparedEvent);
            rabbitTemplate.convertAndSend(
                EventConstants.EXCHANGE_NAME,
                EventConstants.FOOD_PREPARED,
                eventJson,
                msg -> {
                    msg.getMessageProperties().setHeader(
                        EventConstants.CORRELATION_ID_HEADER,
                        event.getCorrelationId()
                    );
                    return msg;
                }
            );

            log.info("Food prepared for order: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("Failed to process PaymentAuthorizedEvent", e);
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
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
