package com.fooddelivery.order.domain;

public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    PREPARING,
    READY_FOR_PICKUP,
    PICKED_UP,
    DELIVERED,
    CANCELLED
}
