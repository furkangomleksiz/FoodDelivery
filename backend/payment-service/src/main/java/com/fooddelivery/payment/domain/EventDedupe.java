package com.fooddelivery.payment.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_dedupe")
@Getter
@Setter
@NoArgsConstructor
public class EventDedupe {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt = Instant.now();

    public EventDedupe(UUID eventId, String eventType) {
        this.eventId = eventId;
        this.eventType = eventType;
    }
}
