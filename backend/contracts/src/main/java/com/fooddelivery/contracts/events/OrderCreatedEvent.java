package com.fooddelivery.contracts.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fooddelivery.contracts.BaseEvent;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class OrderCreatedEvent extends BaseEvent {
    
    @JsonProperty("orderId")
    private UUID orderId;
    
    @JsonProperty("restaurantId")
    private UUID restaurantId;
    
    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;
    
    @JsonProperty("items")
    private List<OrderItemDto> items;
    
    public OrderCreatedEvent() {
        super();
    }
    
    public OrderCreatedEvent(String correlationId, UUID orderId, UUID restaurantId, 
                            BigDecimal totalAmount, List<OrderItemDto> items) {
        super(correlationId, "v1");
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.totalAmount = totalAmount;
        this.items = items;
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
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public List<OrderItemDto> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItemDto> items) {
        this.items = items;
    }
    
    public static class OrderItemDto {
        @JsonProperty("menuItemId")
        private UUID menuItemId;
        
        @JsonProperty("quantity")
        private Integer quantity;
        
        @JsonProperty("price")
        private BigDecimal price;
        
        public OrderItemDto() {}
        
        public OrderItemDto(UUID menuItemId, Integer quantity, BigDecimal price) {
            this.menuItemId = menuItemId;
            this.quantity = quantity;
            this.price = price;
        }
        
        public UUID getMenuItemId() {
            return menuItemId;
        }
        
        public void setMenuItemId(UUID menuItemId) {
            this.menuItemId = menuItemId;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
        
        public BigDecimal getPrice() {
            return price;
        }
        
        public void setPrice(BigDecimal price) {
            this.price = price;
        }
    }
}
