package com.ramon.ordenes.controller;

import com.ramon.commons.docs.ProblemaDoc;
import com.ramon.commons.dto.assignment.AssignmentFileResponse;
import com.ramon.commons.dto.assignment.AssignmentRequest;
import com.ramon.commons.dto.assignment.AssignmentResponse;
import com.ramon.commons.dto.order.OrderRequest;
import com.ramon.commons.dto.order.OrderResponse;
import com.ramon.commons.dto.order.OrderStatusRequest;
import com.ramon.commons.enums.FileType;
import com.ramon.commons.enums.OrderStatus;
import com.ramon.ordenes.services.AssignmentService;
import com.ramon.ordenes.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
@Tag(name = "Órdenes", description = "Gestión de órdenes de transporte y su asignación")
public class OrderController {

    private final OrderService orderService;
    private final AssignmentService assignmentService;

    // ---------- Órdenes ----------

    @PostMapping
    @Operation(summary = "Crear una orden (nace en estado CREATED)")
    @ApiResponse(responseCode = "201", description = "Orden creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<OrderResponse> crear(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.crear(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden por ID")
    @ApiResponse(responseCode = "200", description = "Orden encontrada")
    @ApiResponse(responseCode = "404", description = "La orden no existe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<OrderResponse> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.obtenerPorId(id));
    }

    @GetMapping
    @Operation(summary = "Listar órdenes con filtros opcionales y combinables")
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    public ResponseEntity<List<OrderResponse>> listar(
            @Parameter(description = "Estado de la orden") @RequestParam(required = false) OrderStatus status,
            @Parameter(description = "Creadas desde (ISO)", example = "2026-12-01T00:00:00")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Creadas hasta (ISO)", example = "2026-12-31T23:59:59")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @Parameter(description = "Texto contenido en el origen") @RequestParam(required = false) String origin,
            @Parameter(description = "Texto contenido en el destino") @RequestParam(required = false) String destination) {
        return ResponseEntity.ok(orderService.listar(status, desde, hasta, origin, destination));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar el estado de la orden",
            description = "Flujo válido: CREATED → IN_TRANSIT → DELIVERED. Se puede cancelar desde CREATED o IN_TRANSIT. "
                    + "Para pasar a IN_TRANSIT la orden debe tener conductor asignado.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @ApiResponse(responseCode = "404", description = "La orden no existe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Transición de estado no permitida",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<OrderResponse> cambiarEstado(@PathVariable UUID id,
                                                       @Valid @RequestBody OrderStatusRequest request) {
        return ResponseEntity.ok(orderService.cambiarEstado(id, request));
    }

    // ---------- Asignación ----------

    @PostMapping("/{id}/asignacion")
    @Operation(summary = "Asignar un conductor a la orden",
            description = "Solo si la orden está en CREATED y el conductor existe y está activo.")
    @ApiResponse(responseCode = "201", description = "Conductor asignado")
    @ApiResponse(responseCode = "404", description = "La orden o el conductor no existen",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "409", description = "Orden no está en CREATED, ya asignada o conductor inactivo",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "503", description = "Servicio de conductores no disponible",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<AssignmentResponse> asignar(@PathVariable UUID id,
                                                      @Valid @RequestBody AssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.asignar(id, request));
    }

    @GetMapping("/{id}/asignacion")
    @Operation(summary = "Consultar la asignación de la orden con sus archivos")
    @ApiResponse(responseCode = "200", description = "Asignación encontrada")
    @ApiResponse(responseCode = "404", description = "La orden no existe o no tiene asignación",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<AssignmentResponse> obtenerAsignacion(@PathVariable UUID id) {
        return ResponseEntity.ok(assignmentService.obtenerPorOrden(id));
    }

    @PostMapping(value = "/{id}/asignacion/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Agregar un archivo PDF a la asignación")
    @ApiResponse(responseCode = "201", description = "PDF agregado")
    @ApiResponse(responseCode = "400", description = "El archivo no es un PDF válido",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "404", description = "La orden no existe o no tiene asignación",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<AssignmentFileResponse> agregarPdf(@PathVariable UUID id,
                                                             @RequestPart("archivo") MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentService.agregarArchivo(id, archivo, FileType.PDF));
    }

    @PostMapping(value = "/{id}/asignacion/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Agregar una imagen (.png, .jpg) a la asignación")
    @ApiResponse(responseCode = "201", description = "Imagen agregada")
    @ApiResponse(responseCode = "400", description = "El archivo no es PNG o JPG",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    @ApiResponse(responseCode = "404", description = "La orden no existe o no tiene asignación",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    public ResponseEntity<AssignmentFileResponse> agregarImagen(@PathVariable UUID id,
                                                                @RequestPart("archivo") MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentService.agregarArchivo(id, archivo, FileType.IMAGE));
    }
}