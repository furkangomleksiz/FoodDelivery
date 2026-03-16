package com.fooddelivery.payment.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.events.OrderCreatedEvent;
import com.fooddelivery.payment.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderEventListener {


    private final PaymentService paymentService;
    private final ObjectMapper objectMapper;

    public OrderEventListener(PaymentService paymentService, ObjectMapper objectMapper) {
        this.paymentService = paymentService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "payment.queue")
    public void handleOrderCreated(String message) {
        try {
            OrderCreatedEvent event = objectMapper.readValue(message, OrderCreatedEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received OrderCreatedEvent for order: {}", event.getOrderId());

            boolean processed = paymentService.processOrderCreated(event);

            if (processed) {
                log.info("Payment processed for order: {}", event.getOrderId());
            }
        } catch (Exception e) {
            log.error("Failed to process OrderCreatedEvent", e);
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
    }
}
