package com.ramon.commons.dto.order;

import com.ramon.commons.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Datos de una orden de transporte")
public record OrderResponse(
        UUID id,
        @Schema(example = "CREATED") OrderStatus status,
        String origin,
        String destination,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}