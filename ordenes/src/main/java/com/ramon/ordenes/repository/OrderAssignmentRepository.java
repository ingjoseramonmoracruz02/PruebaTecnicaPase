package com.ramon.ordenes.repository;

import com.ramon.ordenes.entities.OrderAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderAssignmentRepository extends JpaRepository<OrderAssignment, UUID> {

    boolean existsByOrderId(UUID orderId);

    Optional<OrderAssignment> findByOrderId(UUID orderId);
}