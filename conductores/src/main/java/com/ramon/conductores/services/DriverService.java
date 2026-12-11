package com.ramon.conductores.services;

import com.ramon.commons.dto.driver.DriverRequest;
import com.ramon.commons.dto.driver.DriverResponse;

import java.util.List;
import java.util.UUID;

public interface DriverService {
    DriverResponse registrar(DriverRequest request);
    List<DriverResponse>listarActivos();
    DriverResponse obtenerPorId(UUID id);
}
