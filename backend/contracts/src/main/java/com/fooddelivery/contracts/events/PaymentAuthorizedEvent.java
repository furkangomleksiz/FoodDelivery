package com.fooddelivery.contracts.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fooddelivery.contracts.BaseEvent;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentAuthorizedEvent extends BaseEvent {
    
    @JsonProperty("paymentId")
    private UUID paymentId;
    
    @JsonProperty("orderId")
    private UUID orderId;

    @JsonProperty("restaurantId")
    private UUID restaurantId;

    @JsonProperty("amount")
    private BigDecimal amount;
    
    public PaymentAuthorizedEvent() {
        super();
    }
    
    public PaymentAuthorizedEvent(String correlationId, UUID paymentId, UUID orderId, UUID restaurantId, BigDecimal amount) {
        super(correlationId, "v1");
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.amount = amount;
    }
    
    public UUID getPaymentId() {
        return paymentId;
    }
    
    public void setPaymentId(UUID paymentId) {
        this.paymentId = paymentId;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(UUID restaurantId) {
        this.restaurantId = restaurantId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
