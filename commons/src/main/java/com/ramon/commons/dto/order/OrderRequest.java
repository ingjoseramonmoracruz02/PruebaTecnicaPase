package com.ramon.commons.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para crear una orden de transporte")
public record OrderRequest(

        @Schema(description = "Dirección de origen", example = "Av. Insurgentes Sur 1602, CDMX")
        @NotBlank(message = "El origen es requerido")
        @Size(max = 150, message = "El origen no puede exceder 150 caracteres")
        String origin,

        @Schema(description = "Dirección de destino", example = "Aeropuerto Internacional, CDMX")
        @NotBlank(message = "El destino es requerido")
        @Size(max = 150, message = "El destino no puede exceder 150 caracteres")
        String destination
) {
}