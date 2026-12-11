package com.ramon.ordenes.services;

import com.ramon.commons.enums.OrderStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @ParameterizedTest(name = "{0} -> {1} = {2}")
    @DisplayName("canTransitionTo: valida todas las combinaciones del flujo de estados")
    @CsvSource({
            "CREATED,    IN_TRANSIT, true",
            "CREATED,    CANCELLED,  true",
            "CREATED,    DELIVERED,  false",
            "CREATED,    CREATED,    false",
            "IN_TRANSIT, DELIVERED,  true",
            "IN_TRANSIT, CANCELLED,  true",
            "IN_TRANSIT, CREATED,    false",
            "IN_TRANSIT, IN_TRANSIT, false",
            "DELIVERED,  CANCELLED,  false",
            "DELIVERED,  CREATED,    false",
            "DELIVERED,  IN_TRANSIT, false",
            "CANCELLED,  CREATED,    false",
            "CANCELLED,  IN_TRANSIT, false",
            "CANCELLED,  DELIVERED,  false"
    })
    void canTransitionTo(OrderStatus actual, OrderStatus nuevo, boolean esperado) {
        assertThat(actual.canTransitionTo(nuevo)).isEqualTo(esperado);
    }
}