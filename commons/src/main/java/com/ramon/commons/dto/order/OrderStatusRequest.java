package com.ramon.commons.dto.order;

import com.ramon.commons.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Nuevo estado de la orden")
public record OrderStatusRequest(
        @Schema(example = "IN_TRANSIT")
        @NotNull(message = "El estado es requerido")
        OrderStatus status
) {
}