package com.fooddelivery.restaurant.repository;

import com.fooddelivery.restaurant.domain.EventDedupe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EventDedupeRepository extends JpaRepository<EventDedupe, UUID> {
}
