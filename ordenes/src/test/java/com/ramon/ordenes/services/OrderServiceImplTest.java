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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderAssignmentRepository assignmentRepository;

    @Spy
    private OrderMapper orderMapper = new OrderMapper();

    @InjectMocks
    private OrderServiceImpl orderService;

    private static final UUID ID = UUID.fromString("032e35c4-7940-451f-bdf7-0b4194582b7f");

    private Order orden(OrderStatus status) {
        return Order.builder()
                .id(ID)
                .status(status)
                .origin("Av. Insurgentes Sur 1602, CDMX")
                .destination("Aeropuerto Internacional, CDMX")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("crear: la orden nace en CREATED")
    void crear_ordenNueva_naceEnCreated() {
        OrderRequest request = new OrderRequest("Av. Insurgentes Sur 1602, CDMX", "Aeropuerto Internacional, CDMX");
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.crear(request);

        assertThat(response.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(response.origin()).isEqualTo("Av. Insurgentes Sur 1602, CDMX");
        assertThat(response.destination()).isEqualTo("Aeropuerto Internacional, CDMX");
    }

    @Test
    @DisplayName("obtenerPorId: si existe, regresa la orden")
    void obtenerPorId_existe_regresaOrden() {
        when(orderRepository.findById(ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));

        assertThat(orderService.obtenerPorId(ID).id()).isEqualTo(ID);
    }

    @Test
    @DisplayName("obtenerPorId: si no existe, lanza RecursoNoEncontradoException")
    void obtenerPorId_noExiste_lanzaNoEncontrado() {
        when(orderRepository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.obtenerPorId(ID))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    @DisplayName("cambiarEstado: CREATED -> CANCELLED es válido")
    void cambiarEstado_transicionValida_actualiza() {
        when(orderRepository.findById(ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.cambiarEstado(ID, new OrderStatusRequest(OrderStatus.CANCELLED));

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("cambiarEstado: CREATED -> IN_TRANSIT con conductor asignado es válido")
    void cambiarEstado_aTransitoConConductor_actualiza() {
        when(orderRepository.findById(ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));
        when(assignmentRepository.existsByOrderId(ID)).thenReturn(true);
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.cambiarEstado(ID, new OrderStatusRequest(OrderStatus.IN_TRANSIT));

        assertThat(response.status()).isEqualTo(OrderStatus.IN_TRANSIT);
    }

    @Test
    @DisplayName("cambiarEstado: no puede pasar a IN_TRANSIT sin conductor asignado")
    void cambiarEstado_aTransitoSinConductor_lanzaConflicto() {
        when(orderRepository.findById(ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));
        when(assignmentRepository.existsByOrderId(ID)).thenReturn(false);

        assertThatThrownBy(() -> orderService.cambiarEstado(ID, new OrderStatusRequest(OrderStatus.IN_TRANSIT)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("conductor asignado");

        verify(orderRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("cambiarEstado: DELIVERED -> CANCELLED no está permitido")
    void cambiarEstado_transicionInvalida_lanzaConflicto() {
        when(orderRepository.findById(ID)).thenReturn(Optional.of(orden(OrderStatus.DELIVERED)));

        assertThatThrownBy(() -> orderService.cambiarEstado(ID, new OrderStatusRequest(OrderStatus.CANCELLED)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("DELIVERED")
                .hasMessageContaining("CANCELLED");

        verify(orderRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("listar: regresa las órdenes que cumplen los filtros")
    void listar_conFiltros_regresaOrdenes() {
        when(orderRepository.findAll(ArgumentMatchers.<Specification<Order>>any(), any(Sort.class)))
                .thenReturn(List.of(orden(OrderStatus.CREATED)));

        List<OrderResponse> resultado = orderService.listar(OrderStatus.CREATED, null, null, "insurgentes", null);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).status()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    @DisplayName("listar: si 'desde' es posterior a 'hasta', lanza DatoInvalidoException")
    void listar_rangoFechasInvalido_lanzaDatoInvalido() {
        LocalDateTime desde = LocalDateTime.of(2026, 12, 31, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2026, 12, 1, 0, 0);

        assertThatThrownBy(() -> orderService.listar(null, desde, hasta, null, null))
                .isInstanceOf(DatoInvalidoException.class);
    }
}