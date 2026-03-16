package com.fooddelivery.courier.repository;

import com.fooddelivery.courier.domain.Courier;
import com.fooddelivery.courier.domain.CourierStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourierRepository extends JpaRepository<Courier, UUID> {
    Optional<Courier> findFirstByStatus(CourierStatus status);
}
