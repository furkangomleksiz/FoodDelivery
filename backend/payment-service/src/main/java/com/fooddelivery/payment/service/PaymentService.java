package com.fooddelivery.payment.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.EventConstants;
import com.fooddelivery.contracts.events.OrderCreatedEvent;
import com.fooddelivery.contracts.events.PaymentAuthorizedEvent;
import com.fooddelivery.contracts.events.PaymentFailedEvent;
import com.fooddelivery.payment.domain.EventDedupe;
import com.fooddelivery.payment.domain.OutboxEvent;
import com.fooddelivery.payment.domain.Payment;
import com.fooddelivery.payment.domain.PaymentStatus;
import com.fooddelivery.payment.dto.PaymentResponse;
import com.fooddelivery.payment.repository.EventDedupeRepository;
import com.fooddelivery.payment.repository.OutboxEventRepository;
import com.fooddelivery.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {


    private final PaymentRepository paymentRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final EventDedupeRepository eventDedupeRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public boolean processOrderCreated(OrderCreatedEvent event) {
        try {
            eventDedupeRepository.save(new EventDedupe(event.getEventId(), "OrderCreatedEvent"));
        } catch (DataIntegrityViolationException e) {
            log.warn("Duplicate event detected, skipping: {}", event.getEventId());
            return false;
        }

        log.info("Processing payment for order: {}", event.getOrderId());

        Payment payment = new Payment();
        payment.setOrderId(event.getOrderId());
        payment.setAmount(event.getTotalAmount());

        // Simple mock authorization logic: fail if amount > 100
        boolean authorized = event.getTotalAmount().compareTo(new BigDecimal("100")) <= 0;

        if (authorized) {
            payment.setStatus(PaymentStatus.AUTHORIZED);
            paymentRepository.save(payment);

            // Create PaymentAuthorizedEvent in outbox
            PaymentAuthorizedEvent authorizedEvent = new PaymentAuthorizedEvent(
                event.getCorrelationId(),
                payment.getId(),
                event.getOrderId(),
                event.getRestaurantId(),
                payment.getAmount()
            );
            saveOutboxEvent(EventConstants.PAYMENT_AUTHORIZED, authorizedEvent, event.getCorrelationId());

            log.info("Payment authorized for order: {}", event.getOrderId());
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Amount exceeds limit");
            paymentRepository.save(payment);

            // Create PaymentFailedEvent in outbox
            PaymentFailedEvent failedEvent = new PaymentFailedEvent(
                event.getCorrelationId(),
                payment.getId(),
                event.getOrderId(),
                "Amount exceeds limit"
            );
            saveOutboxEvent(EventConstants.PAYMENT_FAILED, failedEvent, event.getCorrelationId());

            log.warn("Payment failed for order: {} - amount exceeds limit", event.getOrderId());
        }
        return true;
    }

    public PaymentResponse getPaymentByOrderId(UUID orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
        return mapToResponse(payment);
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

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setFailureReason(payment.getFailureReason());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());
        return response;
    }
}
