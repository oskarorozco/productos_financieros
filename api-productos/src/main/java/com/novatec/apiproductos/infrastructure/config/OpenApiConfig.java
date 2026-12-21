package com.novatec.apiproductos.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI productosOpenApi(@Value("${app.openapi.server-url}") String serverUrl) {
        return new OpenAPI().info(new Info()
                .title("API de Productos")
                .version("1.0.0")
                .description("Microservicio de gestión de productos financieros"))
                .addServersItem(new Server().url(serverUrl));
    }
}
