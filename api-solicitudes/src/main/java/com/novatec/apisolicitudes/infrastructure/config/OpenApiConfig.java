package com.novatec.apisolicitudes.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI solicitudesOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API de Solicitudes")
                .version("1.0.0")
                .description("Microservicio de gestión de solicitudes de apertura"));
    }
}
