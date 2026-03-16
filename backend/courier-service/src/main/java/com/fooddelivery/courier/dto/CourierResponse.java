package com.fooddelivery.courier.dto;

import com.fooddelivery.courier.domain.CourierStatus;

import java.util.UUID;

public class CourierResponse {
    private UUID id;
    private String name;
    private CourierStatus status;
    private UUID currentOrderId;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CourierStatus getStatus() {
        return status;
    }

    public void setStatus(CourierStatus status) {
        this.status = status;
    }

    public UUID getCurrentOrderId() {
        return currentOrderId;
    }

    public void setCurrentOrderId(UUID currentOrderId) {
        this.currentOrderId = currentOrderId;
    }
}
