package com.ramon.commons.clients;

import com.ramon.commons.dto.driver.DriverResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "conductores", path = "/api/conductores")
public interface DriverClient {

    @GetMapping("/{id}")
    DriverResponse obtenerPorId(@PathVariable("id") UUID id);
}