package com.fooddelivery.contracts.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fooddelivery.contracts.BaseEvent;

import java.util.UUID;

public class DeliveryStatusChangedEvent extends BaseEvent {
    
    @JsonProperty("orderId")
    private UUID orderId;
    
    @JsonProperty("status")
    private String status;
    
    @JsonProperty("courierId")
    private UUID courierId;
    
    public DeliveryStatusChangedEvent() {
        super();
    }
    
    public DeliveryStatusChangedEvent(String correlationId, UUID orderId, String status, UUID courierId) {
        super(correlationId, "v1");
        this.orderId = orderId;
        this.status = status;
        this.courierId = courierId;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public UUID getCourierId() {
        return courierId;
    }
    
    public void setCourierId(UUID courierId) {
        this.courierId = courierId;
    }
}
