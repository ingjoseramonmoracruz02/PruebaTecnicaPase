package com.ramon.ordenes.services;

import com.ramon.commons.dto.order.OrderRequest;
import com.ramon.commons.dto.order.OrderResponse;
import com.ramon.commons.dto.order.OrderStatusRequest;
import com.ramon.commons.enums.OrderStatus;
import com.ramon.commons.exceptions.ConflictoException;
import com.ramon.commons.exceptions.DatoInvalidoException;
import com.ramon.commons.exceptions.RecursoNoEncontradoException;
import com.ramon.ordenes.entities.Order;
import com.ramon.ordenes.mapper.OrderMapper;
import com.ramon.ordenes.repository.OrderAssignmentRepository;
import com.ramon.ordenes.repository.OrderRepository;
import com.ramon.ordenes.repository.OrderSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderAssignmentRepository assignmentRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse crear(OrderRequest request) {
        // saveAndFlush para que Hibernate llene createdAt/updatedAt antes de responder
        Order guardada = orderRepository.saveAndFlush(orderMapper.requestAEntidad(request));
        log.info("Orden creada con id: {}", guardada.getId());
        return orderMapper.entidadAResponse(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse obtenerPorId(UUID id) {
        return orderMapper.entidadAResponse(buscarOrden(id));
    }

    @Override
    @Transactional
    public OrderResponse cambiarEstado(UUID id, OrderStatusRequest request) {
        Order order = buscarOrden(id);
        OrderStatus actual = order.getStatus();
        OrderStatus nuevo = request.status();

        if (!actual.canTransitionTo(nuevo)) {
            log.warn("Transición inválida en orden {}: {} -> {}", id, actual, nuevo);
            throw new ConflictoException(
                    String.format("No se puede cambiar la orden de %s a %s", actual, nuevo));
        }

        if (nuevo == OrderStatus.IN_TRANSIT && !assignmentRepository.existsByOrderId(id)) {
            throw new ConflictoException("La orden debe tener un conductor asignado antes de pasar a IN_TRANSIT");
        }

        order.cambiarEstado(nuevo);
        Order actualizada = orderRepository.saveAndFlush(order);
        log.info("Orden {} cambió de {} a {}", id, actual, nuevo);
        return orderMapper.entidadAResponse(actualizada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listar(OrderStatus status, LocalDateTime desde, LocalDateTime hasta,
                                      String origin, String destination) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new DatoInvalidoException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }

        Specification<Order> filtros = Specification.allOf(
                OrderSpecifications.conStatus(status),
                OrderSpecifications.creadaDesde(desde),
                OrderSpecifications.creadaHasta(hasta),
                OrderSpecifications.origenContiene(origin),
                OrderSpecifications.destinoContiene(destination));

        return orderRepository.findAll(filtros, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(orderMapper::entidadAResponse)
                .toList();
    }

    private Order buscarOrden(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada con id: " + id));
    }
}