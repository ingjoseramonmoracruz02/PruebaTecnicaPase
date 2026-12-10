package com.ramon.commons.dto.driver;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Datos de un conductor")
public record DriverResponse(
        @Schema(example = "3f2b8c1e-7a4d-4e9b-9c2a-1d5e6f7a8b9c")
        UUID id,

        @Schema(example = "Juan Pérez López")
        String name,

        @Schema(example = "MX-CDMX-123456")
        String licenseNumber,

        @Schema(example = "true")
        boolean active
) {
}
