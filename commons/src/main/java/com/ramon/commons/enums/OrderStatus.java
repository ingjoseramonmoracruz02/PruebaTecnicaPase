package com.ramon.commons.enums;

public enum OrderStatus {
    CREATED,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus nuevo) {
        return switch (this) {
            case CREATED -> nuevo == IN_TRANSIT || nuevo == CANCELLED;
            case IN_TRANSIT -> nuevo == DELIVERED || nuevo == CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}