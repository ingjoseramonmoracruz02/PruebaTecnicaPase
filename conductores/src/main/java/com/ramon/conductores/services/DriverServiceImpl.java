package com.ramon.conductores.services;

import com.ramon.commons.dto.driver.DriverRequest;
import com.ramon.commons.dto.driver.DriverResponse;
import com.ramon.commons.exceptions.ConflictoException;
import com.ramon.commons.exceptions.RecursoNoEncontradoException;
import com.ramon.conductores.entities.Driver;
import com.ramon.conductores.mapper.DriverMapper;
import com.ramon.conductores.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final DriverMapper driverMapper;

    @Override
    @Transactional
    public DriverResponse registrar(DriverRequest request) {
        if (driverRepository.existsByLicenseNumber(request.licenseNumber())) {
            log.warn("Intento de registrar licencia duplicada: {}", request.licenseNumber());
            throw new ConflictoException("Ya existe un conductor con la licencia: " + request.licenseNumber());
        }

        Driver guardado = driverRepository.save(driverMapper.requestAEntidad(request));
        log.info("Conductor registrado con id: {}", guardado.getId());

        return driverMapper.entidadAResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DriverResponse> listarActivos() {
        return driverRepository.findByActiveTrue()
                .stream()
                .map(driverMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DriverResponse obtenerPorId(UUID id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Conductor no encontrado con id: " + id));

        return driverMapper.entidadAResponse(driver);
    }
}