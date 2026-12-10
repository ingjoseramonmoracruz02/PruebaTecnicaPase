package com.ramon.commons.dto.driver;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar un conductor")
public record DriverRequest(
        @Schema(description = "Nombre completo del conductor", example = "Juan Pérez López")
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 100, message = "El nombre no puede excederse de 100 caracteres")
        String name,

        @Schema(description = "Numero de licencia de conducir", example = "MX-CDMX-123456")
        @NotBlank(message = "El numero de licencia es requerido")
        @Size(max = 50, message = "El numero de licencia no puede exceder 50 caracteres")

        String licenseNumber
        ) { }
