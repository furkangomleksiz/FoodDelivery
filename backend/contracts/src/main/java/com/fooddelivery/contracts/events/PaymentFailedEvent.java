package com.fooddelivery.contracts.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fooddelivery.contracts.BaseEvent;

import java.util.UUID;

public class PaymentFailedEvent extends BaseEvent {
    
    @JsonProperty("paymentId")
    private UUID paymentId;
    
    @JsonProperty("orderId")
    private UUID orderId;
    
    @JsonProperty("reason")
    private String reason;
    
    public PaymentFailedEvent() {
        super();
    }
    
    public PaymentFailedEvent(String correlationId, UUID paymentId, UUID orderId, String reason) {
        super(correlationId, "v1");
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.reason = reason;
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
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
}
