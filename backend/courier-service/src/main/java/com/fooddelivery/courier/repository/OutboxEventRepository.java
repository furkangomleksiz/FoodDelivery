package com.fooddelivery.courier.repository;

import com.fooddelivery.courier.domain.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    List<OutboxEvent> findTop100ByPublishedFalseAndScheduledAtLessThanEqualOrderByScheduledAtAsc(Instant now);
}
