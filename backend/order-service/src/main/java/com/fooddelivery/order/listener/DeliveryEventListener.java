package com.fooddelivery.order.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.contracts.events.CourierAssignedEvent;
import com.fooddelivery.contracts.events.DeliveryStatusChangedEvent;
import com.fooddelivery.order.domain.OrderStatus;
import com.fooddelivery.order.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DeliveryEventListener {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public DeliveryEventListener(OrderService orderService, ObjectMapper objectMapper) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = EventConstants.ORDER_COURIER_ASSIGNED_QUEUE)
    public void handleCourierAssigned(String message) {
        try {
            CourierAssignedEvent event = objectMapper.readValue(message, CourierAssignedEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received CourierAssignedEvent for order: {}", event.getOrderId());

            orderService.updateOrderStatusIdempotent(
                event.getOrderId(),
                OrderStatus.READY_FOR_PICKUP,
                "Courier assigned: " + event.getCourierName(),
                event.getEventId(),
                "CourierAssignedEvent"
            );
        } catch (Exception e) {
            log.error("Failed to process CourierAssignedEvent", e);
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
    }

    @RabbitListener(queues = EventConstants.ORDER_DELIVERY_STATUS_QUEUE)
    public void handleDeliveryStatusChanged(String message) {
        try {
            DeliveryStatusChangedEvent event = objectMapper.readValue(message, DeliveryStatusChangedEvent.class);
            MDC.put("correlationId", event.getCorrelationId());

            log.info("Received DeliveryStatusChangedEvent for order: {}, status: {}",
                event.getOrderId(), event.getStatus());

            OrderStatus orderStatus = switch (event.getStatus()) {
                case "PICKED_UP" -> OrderStatus.PICKED_UP;
                case "DELIVERED" -> OrderStatus.DELIVERED;
                default -> null;
            };

            if (orderStatus != null) {
                orderService.updateOrderStatusIdempotent(
                    event.getOrderId(),
                    orderStatus,
                    "Delivery status: " + event.getStatus(),
                    event.getEventId(),
                    "DeliveryStatusChangedEvent"
                );
            }

            log.info("Order {} delivery status updated", event.getOrderId());
        } catch (Exception e) {
            log.error("Failed to process DeliveryStatusChangedEvent", e);
            throw new RuntimeException(e);
        } finally {
            MDC.clear();
        }
    }
}
