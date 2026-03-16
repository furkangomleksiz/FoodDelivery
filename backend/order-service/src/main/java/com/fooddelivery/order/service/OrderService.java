package com.fooddelivery.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.contracts.events.OrderCreatedEvent;
import com.fooddelivery.order.domain.*;
import com.fooddelivery.order.dto.*;
import com.fooddelivery.order.repository.EventDedupeRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.order.repository.OrderTimelineRepository;
import com.fooddelivery.order.repository.OutboxEventRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderService {


    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final OrderTimelineRepository orderTimelineRepository;
    private final EventDedupeRepository eventDedupeRepository;
    private final ObjectMapper objectMapper;
    private final HttpServletRequest request;

    public OrderService(OrderRepository orderRepository,
                       OutboxEventRepository outboxEventRepository,
                       OrderTimelineRepository orderTimelineRepository,
                       EventDedupeRepository eventDedupeRepository,
                       ObjectMapper objectMapper,
                       HttpServletRequest request) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.orderTimelineRepository = orderTimelineRepository;
        this.eventDedupeRepository = eventDedupeRepository;
        this.objectMapper = objectMapper;
        this.request = request;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        String correlationId = getCorrelationId();
        MDC.put("correlationId", correlationId);

        log.info("Creating order for restaurant: {}", request.getRestaurantId());

        Order order = new Order();
        order.setRestaurantId(request.getRestaurantId());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setMenuItemId(itemRequest.getMenuItemId());
            item.setQuantity(itemRequest.getQuantity());
            item.setPrice(itemRequest.getPrice());
            order.addItem(item);

            totalAmount = totalAmount.add(
                itemRequest.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()))
            );
        }
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        // Add timeline entry
        OrderTimeline timeline = new OrderTimeline(savedOrder.getId(), OrderStatus.PENDING_PAYMENT, 
            "Order created and awaiting payment");
        orderTimelineRepository.save(timeline);

        // Create outbox event
        OrderCreatedEvent event = new OrderCreatedEvent(
            correlationId,
            savedOrder.getId(),
            savedOrder.getRestaurantId(),
            savedOrder.getTotalAmount(),
            savedOrder.getItems().stream()
                .map(item -> new OrderCreatedEvent.OrderItemDto(
                    item.getMenuItemId(),
                    item.getQuantity(),
                    item.getPrice()
                ))
                .collect(Collectors.toList())
        );

        saveOutboxEvent(EventConstants.ORDER_CREATED, event, correlationId);

        log.info("Order created successfully: {}", savedOrder.getId());

        return mapToResponse(savedOrder);
    }

    public OrderResponse getOrder(UUID orderId) {
        String correlationId = getCorrelationId();
        MDC.put("correlationId", correlationId);

        log.info("Fetching order: {}", orderId);

        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        return mapToResponse(order);
    }

    public List<OrderTimelineResponse> getOrderTimeline(UUID orderId) {
        String correlationId = getCorrelationId();
        MDC.put("correlationId", correlationId);

        log.info("Fetching order timeline: {}", orderId);

        List<OrderTimeline> timeline = orderTimelineRepository.findByOrderIdOrderByTimestampAsc(orderId);

        return timeline.stream()
            .map(this::mapToTimelineResponse)
            .collect(Collectors.toList());
    }

    @Transactional
    public boolean updateOrderStatusIdempotent(UUID orderId, OrderStatus newStatus, String message,
                                               UUID eventId, String eventType) {
        try {
            eventDedupeRepository.save(new EventDedupe(eventId, eventType));
        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate event detected, skipping: {}", eventId);
            return false;
        }

        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        order.updateStatus(newStatus);
        orderRepository.save(order);

        OrderTimeline timeline = new OrderTimeline(orderId, newStatus, message);
        orderTimelineRepository.save(timeline);

        log.info("Order {} status updated to {}", orderId, newStatus);
        return true;
    }

    private void saveOutboxEvent(String routingKey, Object event, String correlationId) {
        try {
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setEventType(event.getClass().getSimpleName());
            outboxEvent.setRoutingKey(routingKey);
            outboxEvent.setPayload(objectMapper.writeValueAsString(event));
            outboxEvent.setCorrelationId(correlationId);

            outboxEventRepository.save(outboxEvent);
            log.info("Outbox event saved: {}", outboxEvent.getEventType());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize event", e);
            throw new RuntimeException("Failed to save outbox event", e);
        }
    }

    private String getCorrelationId() {
        String correlationId = request.getHeader(EventConstants.CORRELATION_ID_HEADER);
        return correlationId != null ? correlationId : UUID.randomUUID().toString();
    }

    private OrderResponse mapToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setRestaurantId(order.getRestaurantId());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setItems(order.getItems().stream()
            .map(this::mapToItemResponse)
            .collect(Collectors.toList()));
        return response;
    }

    private OrderItemResponse mapToItemResponse(OrderItem item) {
        OrderItemResponse response = new OrderItemResponse();
        response.setId(item.getId());
        response.setMenuItemId(item.getMenuItemId());
        response.setQuantity(item.getQuantity());
        response.setPrice(item.getPrice());
        return response;
    }

    private OrderTimelineResponse mapToTimelineResponse(OrderTimeline timeline) {
        OrderTimelineResponse response = new OrderTimelineResponse();
        response.setId(timeline.getId());
        response.setStatus(timeline.getStatus());
        response.setMessage(timeline.getMessage());
        response.setTimestamp(timeline.getTimestamp());
        return response;
    }
}
