package com.fooddelivery.contracts.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fooddelivery.contracts.BaseEvent;

import java.util.Map;

public class NotificationRequestedEvent extends BaseEvent {
    
    @JsonProperty("recipient")
    private String recipient;
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("metadata")
    private Map<String, Object> metadata;
    
    public NotificationRequestedEvent() {
        super();
    }
    
    public NotificationRequestedEvent(String correlationId, String recipient, String type, 
                                     String message, Map<String, Object> metadata) {
        super(correlationId, "v1");
        this.recipient = recipient;
        this.type = type;
        this.message = message;
        this.metadata = metadata;
    }
    
    public String getRecipient() {
        return recipient;
    }
    
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
