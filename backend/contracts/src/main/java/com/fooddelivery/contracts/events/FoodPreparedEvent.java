package com.fooddelivery.contracts.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fooddelivery.contracts.BaseEvent;

import java.util.UUID;

public class FoodPreparedEvent extends BaseEvent {
    
    @JsonProperty("orderId")
    private UUID orderId;
    
    @JsonProperty("restaurantId")
    private UUID restaurantId;
    
    public FoodPreparedEvent() {
        super();
    }
    
    public FoodPreparedEvent(String correlationId, UUID orderId, UUID restaurantId) {
        super(correlationId, "v1");
        this.orderId = orderId;
        this.restaurantId = restaurantId;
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
}
