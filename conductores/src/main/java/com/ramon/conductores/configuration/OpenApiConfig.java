package com.ramon.conductores.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI conductoresOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API de Conductores")
                .description("Microservicio de gestión de conductores - Prueba técnica PASE")
                .version("1.0.0"));
    }
}