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
import com.ramon.ordenes.entities.Order;
import com.ramon.ordenes.entities.OrderAssignment;
import com.ramon.ordenes.mapper.AssignmentMapper;
import com.ramon.ordenes.repository.OrderAssignmentRepository;
import com.ramon.ordenes.repository.OrderRepository;
import feign.FeignException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderAssignmentRepository assignmentRepository;

    @Mock
    private DriverClient driverClient;

    @Mock
    private FileStorageService fileStorageService;

    @Spy
    private AssignmentMapper assignmentMapper = new AssignmentMapper();

    @InjectMocks
    private AssignmentServiceImpl assignmentService;

    private static final UUID ORDER_ID = UUID.fromString("4107c401-e8db-45a9-b670-2d35b2952428");
    private static final UUID DRIVER_ID = UUID.fromString("0a0a8f77-326e-4a41-9935-8fc49ec02599");
    private static final UUID ASSIGNMENT_ID = UUID.fromString("df76032e-bfea-437f-b691-d27d33237888");

    private Order orden(OrderStatus status) {
        return Order.builder().id(ORDER_ID).status(status).origin("Polanco").destination("Santa Fe").build();
    }

    private DriverResponse conductor(boolean activo) {
        return new DriverResponse(DRIVER_ID, "Juan Pérez López", "MX-CDMX-123456", activo);
    }

    private OrderAssignment asignacion() {
        return OrderAssignment.builder().id(ASSIGNMENT_ID).order(orden(OrderStatus.CREATED)).driverId(DRIVER_ID).build();
    }

    // ---------- asignar ----------

    @Test
    @DisplayName("asignar: orden en CREATED y conductor activo -> se asigna")
    void asignar_valido_asignaConductor() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));
        when(assignmentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(driverClient.obtenerPorId(DRIVER_ID)).thenReturn(conductor(true));
        when(assignmentRepository.saveAndFlush(any(OrderAssignment.class))).thenAnswer(inv -> inv.getArgument(0));

        AssignmentResponse response = assignmentService.asignar(ORDER_ID, new AssignmentRequest(DRIVER_ID));

        assertThat(response.orderId()).isEqualTo(ORDER_ID);
        assertThat(response.driverId()).isEqualTo(DRIVER_ID);
        assertThat(response.files()).isEmpty();
    }

    @Test
    @DisplayName("asignar: si la orden no está en CREATED, lanza conflicto y no consulta al conductor")
    void asignar_ordenNoCreated_lanzaConflicto() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orden(OrderStatus.IN_TRANSIT)));

        assertThatThrownBy(() -> assignmentService.asignar(ORDER_ID, new AssignmentRequest(DRIVER_ID)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("CREATED");

        verify(driverClient, never()).obtenerPorId(any());
        verify(assignmentRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("asignar: si la orden ya tiene conductor, lanza conflicto")
    void asignar_ordenYaAsignada_lanzaConflicto() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));
        when(assignmentRepository.existsByOrderId(ORDER_ID)).thenReturn(true);

        assertThatThrownBy(() -> assignmentService.asignar(ORDER_ID, new AssignmentRequest(DRIVER_ID)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("ya tiene un conductor");
    }

    @Test
    @DisplayName("asignar: si el conductor está inactivo, lanza conflicto y no guarda")
    void asignar_conductorInactivo_lanzaConflicto() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));
        when(assignmentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(driverClient.obtenerPorId(DRIVER_ID)).thenReturn(conductor(false));

        assertThatThrownBy(() -> assignmentService.asignar(ORDER_ID, new AssignmentRequest(DRIVER_ID)))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("no está activo");

        verify(assignmentRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("asignar: si conductores responde 404, lanza RecursoNoEncontradoException")
    void asignar_conductorNoExiste_lanzaNoEncontrado() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orden(OrderStatus.CREATED)));
        when(assignmentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(driverClient.obtenerPorId(DRIVER_ID)).thenThrow(FeignException.NotFound.class);

        assertThatThrownBy(() -> assignmentService.asignar(ORDER_ID, new AssignmentRequest(DRIVER_ID)))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining(DRIVER_ID.toString());
    }

    @Test
    @DisplayName("asignar: si la orden no existe, lanza RecursoNoEncontradoException")
    void asignar_ordenNoExiste_lanzaNoEncontrado() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignmentService.asignar(ORDER_ID, new AssignmentRequest(DRIVER_ID)))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    // ---------- archivos ----------

    @Test
    @DisplayName("agregarArchivo: guarda el PDF y lo agrega a la asignación")
    void agregarArchivo_pdfValido_seAgrega() {
        OrderAssignment asignacion = asignacion();
        MockMultipartFile pdf = new MockMultipartFile(
                "archivo", "carta-porte.pdf", "application/pdf", "%PDF-1.4 contenido".getBytes());

        when(orderRepository.existsById(ORDER_ID)).thenReturn(true);
        when(assignmentRepository.findByOrderId(ORDER_ID)).thenReturn(Optional.of(asignacion));
        when(fileStorageService.guardar(eq(pdf), eq(FileType.PDF), eq(ASSIGNMENT_ID))).thenReturn("/uploads/x.pdf");

        AssignmentFileResponse response = assignmentService.agregarArchivo(ORDER_ID, pdf, FileType.PDF);

        assertThat(response.fileType()).isEqualTo(FileType.PDF);
        assertThat(response.originalName()).isEqualTo("carta-porte.pdf");
        assertThat(response.contentType()).isEqualTo("application/pdf");
        assertThat(asignacion.getFiles()).hasSize(1);
        verify(assignmentRepository).flush();
    }

    @Test
    @DisplayName("agregarArchivo: si la orden no tiene asignación, lanza 404 y no guarda el archivo")
    void agregarArchivo_sinAsignacion_lanzaNoEncontrado() {
        MockMultipartFile pdf = new MockMultipartFile("archivo", "a.pdf", "application/pdf", "%PDF".getBytes());
        when(orderRepository.existsById(ORDER_ID)).thenReturn(true);
        when(assignmentRepository.findByOrderId(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignmentService.agregarArchivo(ORDER_ID, pdf, FileType.PDF))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining("no tiene conductor asignado");

        verify(fileStorageService, never()).guardar(any(), any(), any());
    }
}