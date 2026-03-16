package com.fooddelivery.payment.repository;

import com.fooddelivery.payment.domain.EventDedupe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EventDedupeRepository extends JpaRepository<EventDedupe, UUID> {
}
