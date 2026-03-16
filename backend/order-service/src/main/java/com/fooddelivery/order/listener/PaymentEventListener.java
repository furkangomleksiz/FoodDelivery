package com.fooddelivery.order.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.contracts.events.PaymentAuthorizedEvent;
import com.fooddelivery.contracts.events.PaymentFailedEvent;
import com.fooddelivery.order.domain.OrderStatus;
import com.fooddelivery.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PaymentEventListener {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public PaymentEventListener(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = EventConstants.ORDER_PAYMENT_AUTHORIZED_QUEUE)
    public void handlePaymentAuthorized(String message) {
        try {
            PaymentAuthorizedEvent event = objectMapper.readValue(message, PaymentAuthorizedEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received PaymentAuthorizedEvent for order: {}", event.getOrderId());

            orderService.updateOrderStatusIdempotent(
                event.getOrderId(),
                OrderStatus.PAID,
                "Payment authorized successfully",
                event.getEventId(),
                "PaymentAuthorizedEvent"
            );
        } catch (Exception e) {
            log.error("Failed to process PaymentAuthorizedEvent", e);
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
    }

    @RabbitListener(queues = EventConstants.ORDER_PAYMENT_FAILED_QUEUE)
    public void handlePaymentFailed(String message) {
        try {
            PaymentFailedEvent event = objectMapper.readValue(message, PaymentFailedEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received PaymentFailedEvent for order: {}", event.getOrderId());

            orderService.updateOrderStatusIdempotent(
                event.getOrderId(),
                OrderStatus.CANCELLED,
                "Payment failed: " + event.getReason(),
                event.getEventId(),
                "PaymentFailedEvent"
            );
        } catch (Exception e) {
            log.error("Failed to process PaymentFailedEvent", e);
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
    }
}
