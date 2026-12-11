package com.ramon.ordenes.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI ordenesOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API de Órdenes de Transporte")
                .description("Microservicio de órdenes, cambios de estado y asignación de conductores - Prueba técnica PASE")
                .version("1.0.0"));
    }
}