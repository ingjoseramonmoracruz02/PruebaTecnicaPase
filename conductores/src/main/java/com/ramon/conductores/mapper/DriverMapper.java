package com.ramon.conductores.mapper;

import com.ramon.commons.dto.driver.DriverRequest;
import com.ramon.commons.dto.driver.DriverResponse;
import com.ramon.commons.mapper.CommonMapper;
import com.ramon.conductores.entities.Driver;
import org.springframework.stereotype.Component;

@Component
public class DriverMapper implements CommonMapper<DriverRequest, DriverResponse, Driver> {

    @Override
    public Driver requestAEntidad(DriverRequest request) {
        return request == null
                ? null
                : Driver.builder()
                .name(request.name())
                .licenseNumber(request.licenseNumber())
                .build();
    }

    @Override
    public DriverResponse entidadAResponse(Driver entidad) {
        return entidad == null
                ? null
                : new DriverResponse(
                        entidad.getId(),
                entidad.getName(),
                entidad.getLicenseNumber(),
                entidad.isActive()
        );
    }
}
