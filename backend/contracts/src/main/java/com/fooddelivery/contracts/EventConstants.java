package com.fooddelivery.contracts;

public final class EventConstants {
    
    public static final String EXCHANGE_NAME = "food.events";
    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    
    // Routing Keys
    public static final String ORDER_CREATED = "order.created.v1";
    public static final String PAYMENT_AUTHORIZED = "payment.authorized.v1";
    public static final String PAYMENT_FAILED = "payment.failed.v1";
    public static final String FOOD_PREPARED = "food.prepared.v1";
    public static final String COURIER_ASSIGNED = "courier.assigned.v1";
    public static final String DELIVERY_STATUS_CHANGED = "delivery.status.v1";
    public static final String NOTIFICATION_REQUESTED = "notification.requested.v1";
    
    // Queue Names
    public static final String ORDER_QUEUE = "order.queue";
    public static final String ORDER_PAYMENT_AUTHORIZED_QUEUE = "order.payment-authorized.queue";
    public static final String ORDER_PAYMENT_FAILED_QUEUE = "order.payment-failed.queue";
    public static final String ORDER_COURIER_ASSIGNED_QUEUE = "order.courier-assigned.queue";
    public static final String ORDER_DELIVERY_STATUS_QUEUE = "order.delivery-status.queue";
    public static final String PAYMENT_QUEUE = "payment.queue";
    public static final String RESTAURANT_QUEUE = "restaurant.queue";
    public static final String COURIER_QUEUE = "courier.queue";
    public static final String NOTIFICATION_QUEUE = "notification.queue";
    public static final String NOTIFICATION_DLQ = "notification.dlq";
    
    private EventConstants() {}
}
