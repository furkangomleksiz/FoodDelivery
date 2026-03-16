package com.fooddelivery.contracts.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fooddelivery.contracts.BaseEvent;

import java.util.UUID;

public class CourierAssignedEvent extends BaseEvent {
    
    @JsonProperty("orderId")
    private UUID orderId;
    
    @JsonProperty("courierId")
    private UUID courierId;
    
    @JsonProperty("courierName")
    private String courierName;
    
    public CourierAssignedEvent() {
        super();
    }
    
    public CourierAssignedEvent(String correlationId, UUID orderId, UUID courierId, String courierName) {
        super(correlationId, "v1");
        this.orderId = orderId;
        this.courierId = courierId;
        this.courierName = courierName;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
    
    public UUID getCourierId() {
        return courierId;
    }
    
    public void setCourierId(UUID courierId) {
        this.courierId = courierId;
    }
    
    public String getCourierName() {
        return courierName;
    }
    
    public void setCourierName(String courierName) {
        this.courierName = courierName;
    }
}
