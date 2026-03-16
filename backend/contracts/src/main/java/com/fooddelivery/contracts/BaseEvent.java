package com.fooddelivery.contracts;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fooddelivery.contracts.events.CourierAssignedEvent;
import com.fooddelivery.contracts.events.DeliveryStatusChangedEvent;
import com.fooddelivery.contracts.events.FoodPreparedEvent;
import com.fooddelivery.contracts.events.NotificationRequestedEvent;
import com.fooddelivery.contracts.events.OrderCreatedEvent;
import com.fooddelivery.contracts.events.PaymentAuthorizedEvent;
import com.fooddelivery.contracts.events.PaymentFailedEvent;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "eventType")
@JsonSubTypes({
    @JsonSubTypes.Type(value = OrderCreatedEvent.class,          name = "OrderCreatedEvent"),
    @JsonSubTypes.Type(value = FoodPreparedEvent.class,          name = "FoodPreparedEvent"),
    @JsonSubTypes.Type(value = CourierAssignedEvent.class,       name = "CourierAssignedEvent"),
    @JsonSubTypes.Type(value = DeliveryStatusChangedEvent.class, name = "DeliveryStatusChangedEvent"),
    @JsonSubTypes.Type(value = PaymentAuthorizedEvent.class,     name = "PaymentAuthorizedEvent"),
    @JsonSubTypes.Type(value = PaymentFailedEvent.class,         name = "PaymentFailedEvent"),
    @JsonSubTypes.Type(value = NotificationRequestedEvent.class, name = "NotificationRequestedEvent")
})
public abstract class BaseEvent {

    @NotNull
    @JsonProperty("eventId")
    private UUID eventId;

    @NotNull
    @JsonProperty("correlationId")
    private String correlationId;

    @NotNull
    @JsonProperty("timestamp")
    private Instant timestamp;

    @NotNull
    @JsonProperty("version")
    private String version;

    protected BaseEvent() {
        this.eventId = UUID.randomUUID();
        this.timestamp = Instant.now();
    }

    protected BaseEvent(String correlationId, String version) {
        this();
        this.correlationId = correlationId;
        this.version = version;
    }
    
    public UUID getEventId() {
        return eventId;
    }
    
    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }
    
    public String getCorrelationId() {
        return correlationId;
    }
    
    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
    
    public Instant getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
}
