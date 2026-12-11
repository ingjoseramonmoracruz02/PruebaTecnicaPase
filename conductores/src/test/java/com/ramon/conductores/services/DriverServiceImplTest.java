package com.ramon.conductores.services;

import com.ramon.commons.dto.driver.DriverRequest;
import com.ramon.commons.dto.driver.DriverResponse;
import com.ramon.commons.exceptions.ConflictoException;
import com.ramon.commons.exceptions.RecursoNoEncontradoException;
import com.ramon.conductores.entities.Driver;
import com.ramon.conductores.mapper.DriverMapper;
import com.ramon.conductores.repository.DriverRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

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
class DriverServiceImplTest {

    @Mock
    private DriverRepository driverRepository;

    // Spy: usa el mapper real, así también se prueba la conversión entidad <-> DTO
    @Spy
    private DriverMapper driverMapper = new DriverMapper();

    @InjectMocks
    private DriverServiceImpl driverService;

    private static final UUID ID = UUID.fromString("0a0a8f77-326e-4a41-9935-8fc49ec02599");

    private Driver conductor(boolean activo) {
        return Driver.builder()
                .id(ID)
                .name("Juan Pérez López")
                .licenseNumber("MX-CDMX-123456")
                .active(activo)
                .build();
    }

    @Test
    @DisplayName("registrar: si la licencia no existe, guarda el conductor activo y lo regresa")
    void registrar_licenciaNueva_guardaConductor() {
        DriverRequest request = new DriverRequest("Juan Pérez López", "MX-CDMX-123456");
        when(driverRepository.existsByLicenseNumber("MX-CDMX-123456")).thenReturn(false);
        when(driverRepository.save(any(Driver.class))).thenReturn(conductor(true));

        DriverResponse response = driverService.registrar(request);

        assertThat(response.id()).isEqualTo(ID);
        assertThat(response.name()).isEqualTo("Juan Pérez López");
        assertThat(response.licenseNumber()).isEqualTo("MX-CDMX-123456");
        assertThat(response.active()).isTrue();
        verify(driverRepository).save(any(Driver.class));
    }

    @Test
    @DisplayName("registrar: un conductor nuevo nace activo aunque no se mande 'active'")
    void registrar_conductorNuevo_naceActivo() {
        DriverRequest request = new DriverRequest("Juan Pérez López", "MX-CDMX-123456");

        Driver entidad = driverMapper.requestAEntidad(request);

        assertThat(entidad.isActive()).isTrue();
        assertThat(entidad.getId()).isNull(); // el id lo genera Hibernate al guardar
    }

    @Test
    @DisplayName("registrar: si la licencia ya existe, lanza ConflictoException y no guarda")
    void registrar_licenciaDuplicada_lanzaConflicto() {
        DriverRequest request = new DriverRequest("Pedro Gómez", "MX-CDMX-123456");
        when(driverRepository.existsByLicenseNumber("MX-CDMX-123456")).thenReturn(true);

        assertThatThrownBy(() -> driverService.registrar(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("MX-CDMX-123456");

        verify(driverRepository, never()).save(any());
    }

    @Test
    @DisplayName("listarActivos: regresa los conductores activos convertidos a DTO")
    void listarActivos_regresaActivos() {
        when(driverRepository.findByActiveTrue()).thenReturn(List.of(conductor(true)));

        List<DriverResponse> activos = driverService.listarActivos();

        assertThat(activos).hasSize(1);
        assertThat(activos.get(0).active()).isTrue();
        assertThat(activos.get(0).id()).isEqualTo(ID);
    }

    @Test
    @DisplayName("listarActivos: si no hay activos, regresa una lista vacía")
    void listarActivos_sinActivos_regresaListaVacia() {
        when(driverRepository.findByActiveTrue()).thenReturn(List.of());

        assertThat(driverService.listarActivos()).isEmpty();
    }

    @Test
    @DisplayName("obtenerPorId: si existe, regresa el conductor")
    void obtenerPorId_existe_regresaConductor() {
        when(driverRepository.findById(ID)).thenReturn(Optional.of(conductor(true)));

        DriverResponse response = driverService.obtenerPorId(ID);

        assertThat(response.id()).isEqualTo(ID);
        assertThat(response.name()).isEqualTo("Juan Pérez López");
    }

    @Test
    @DisplayName("obtenerPorId: si no existe, lanza RecursoNoEncontradoException")
    void obtenerPorId_noExiste_lanzaNoEncontrado() {
        UUID inexistente = UUID.randomUUID();
        when(driverRepository.findById(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> driverService.obtenerPorId(inexistente))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessageContaining(inexistente.toString());
    }
}