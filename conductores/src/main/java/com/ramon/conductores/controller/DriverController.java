package com.ramon.conductores.controller;

import com.ramon.commons.docs.ProblemaDoc;
import com.ramon.commons.dto.driver.DriverRequest;
import com.ramon.commons.dto.driver.DriverResponse;
import com.ramon.conductores.services.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/conductores")
@RequiredArgsConstructor
@Tag(name = "Conductores", description = "Gestión de conductores")
public class DriverController {

    private final DriverService driverService;

    @PostMapping
    @Operation(summary = "Registrar un conductor")
    @ApiResponse(responseCode = "201", description = "Conductor registrado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "La licencia ya está registrada",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<DriverResponse> registrar(@Valid @RequestBody DriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(driverService.registrar(request));
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar conductores activos")
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    public ResponseEntity<List<DriverResponse>> listarActivos() {
        return ResponseEntity.ok(driverService.listarActivos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener conductor por ID")
    @ApiResponse(responseCode = "200", description = "Conductor encontrado")
    @ApiResponse(responseCode = "404", description = "El conductor no existe",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<DriverResponse> obtenerPorId(
            @Parameter(description = "Id del conductor", example = "3f2b8c1e-7a4d-4e9b-9c2a-1d5e6f7a8b9c")
            @PathVariable UUID id) {
        return ResponseEntity.ok(driverService.obtenerPorId(id));
    }
}