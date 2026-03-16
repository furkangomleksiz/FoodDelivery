package com.fooddelivery.order.dto;

import com.fooddelivery.order.domain.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public class OrderTimelineResponse {
    private UUID id;
    private OrderStatus status;
    private String message;
    private Instant timestamp;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
