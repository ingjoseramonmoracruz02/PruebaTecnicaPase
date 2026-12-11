package com.ramon.ordenes.services;

import com.ramon.commons.clients.DriverClient;
import com.ramon.commons.dto.assignment.AssignmentFileResponse;
import com.ramon.commons.dto.assignment.AssignmentRequest;
import com.ramon.commons.dto.assignment.AssignmentResponse;
import com.ramon.commons.dto.driver.DriverResponse;
import com.ramon.commons.enums.FileType;
import com.ramon.commons.enums.OrderStatus;
import com.ramon.commons.exceptions.ConflictoException;
import com.ramon.commons.exceptions.RecursoNoEncontradoException;
import com.ramon.commons.exceptions.ServicioNoDisponibleException;
import com.ramon.ordenes.entities.AssignmentFile;
import com.ramon.ordenes.entities.Order;
import com.ramon.ordenes.entities.OrderAssignment;
import com.ramon.ordenes.mapper.AssignmentMapper;
import com.ramon.ordenes.repository.OrderAssignmentRepository;
import com.ramon.ordenes.repository.OrderRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentServiceImpl implements AssignmentService {

    private final OrderRepository orderRepository;
    private final OrderAssignmentRepository assignmentRepository;
    private final AssignmentMapper assignmentMapper;
    private final DriverClient driverClient;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public AssignmentResponse asignar(UUID orderId, AssignmentRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada con id: " + orderId));

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new ConflictoException(
                    "Solo se puede asignar conductor a órdenes en estado CREATED. Estado actual: " + order.getStatus());
        }

        if (assignmentRepository.existsByOrderId(orderId)) {
            throw new ConflictoException("La orden ya tiene un conductor asignado");
        }

        DriverResponse driver = obtenerConductor(request.driverId());
        if (!driver.active()) {
            throw new ConflictoException("El conductor no está activo: " + driver.id());
        }

        OrderAssignment guardada = assignmentRepository.saveAndFlush(
                OrderAssignment.builder()
                        .order(order)
                        .driverId(driver.id())
                        .build());

        log.info("Conductor {} asignado a la orden {}", driver.id(), orderId);
        return assignmentMapper.entidadAResponse(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentResponse obtenerPorOrden(UUID orderId) {
        return assignmentMapper.entidadAResponse(buscarAsignacion(orderId));
    }

    @Override
    @Transactional
    public AssignmentFileResponse agregarArchivo(UUID orderId, MultipartFile archivo, FileType tipo) {
        OrderAssignment asignacion = buscarAsignacion(orderId);

        String ruta = fileStorageService.guardar(archivo, tipo, asignacion.getId());

        AssignmentFile nuevo = AssignmentFile.builder()
                .assignment(asignacion)
                .fileType(tipo)
                .originalName(limpiarNombre(archivo.getOriginalFilename()))
                .contentType(archivo.getContentType() != null ? archivo.getContentType() : "application/octet-stream")
                .storagePath(ruta)
                .sizeBytes(archivo.getSize())
                .build();

        asignacion.agregarArchivo(nuevo);
        assignmentRepository.flush();

        log.info("Archivo {} agregado a la asignación {} de la orden {}", tipo, asignacion.getId(), orderId);
        return assignmentMapper.archivoAResponse(nuevo);
    }

    private OrderAssignment buscarAsignacion(UUID orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new RecursoNoEncontradoException("Orden no encontrada con id: " + orderId);
        }
        return assignmentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "La orden " + orderId + " no tiene conductor asignado"));
    }

    private DriverResponse obtenerConductor(UUID driverId) {
        try {
            return driverClient.obtenerPorId(driverId);
        } catch (FeignException.NotFound e) {
            throw new RecursoNoEncontradoException("Conductor no encontrado con id: " + driverId);
        } catch (FeignException.ServiceUnavailable e) {
            throw new ServicioNoDisponibleException("El servicio de conductores no está disponible");
        }
    }

    private String limpiarNombre(String nombre) {
        String limpio = StringUtils.cleanPath(nombre == null ? "archivo" : nombre);
        return limpio.length() > 255 ? limpio.substring(limpio.length() - 255) : limpio;
    }
}