package com.ramon.ordenes.repository;

import com.ramon.commons.enums.OrderStatus;
import com.ramon.ordenes.entities.Order;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<Order> conStatus(OrderStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Order> creadaDesde(LocalDateTime desde) {
        return (root, query, cb) -> desde == null ? null : cb.greaterThanOrEqualTo(root.get("createdAt"), desde);
    }

    public static Specification<Order> creadaHasta(LocalDateTime hasta) {
        return (root, query, cb) -> hasta == null ? null : cb.lessThanOrEqualTo(root.get("createdAt"), hasta);
    }

    public static Specification<Order> origenContiene(String origin) {
        return (root, query, cb) -> origin == null || origin.isBlank() ? null
                : cb.like(cb.lower(root.get("origin")), "%" + origin.toLowerCase() + "%");
    }

    public static Specification<Order> destinoContiene(String destination) {
        return (root, query, cb) -> destination == null || destination.isBlank() ? null
                : cb.like(cb.lower(root.get("destination")), "%" + destination.toLowerCase() + "%");
    }
}