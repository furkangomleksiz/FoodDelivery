package com.fooddelivery.order.repository;

import com.fooddelivery.order.domain.EventDedupe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EventDedupeRepository extends JpaRepository<EventDedupe, UUID> {
}
