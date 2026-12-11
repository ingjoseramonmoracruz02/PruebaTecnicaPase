package com.ramon.commons.dto.assignment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Conductor a asignar a la orden")
public record AssignmentRequest(
        @Schema(example = "0a0a8f77-326e-4a41-9935-8fc49ec02599")
        @NotNull(message = "El id del conductor es requerido")
        UUID driverId
) {
}