package com.novatec.apiproductos.infrastructure.config;

import com.novatec.apiproductos.application.service.ProductoService;
import com.novatec.apiproductos.domain.port.in.ProductoUseCase;
import com.novatec.apiproductos.domain.port.out.ProductoEventPublisherPort;
import com.novatec.apiproductos.domain.port.out.ProductoRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {
    @Bean
    public ProductoUseCase productoUseCase(
            ProductoRepositoryPort repositoryPort,
            ProductoEventPublisherPort eventPublisherPort) {
        return new ProductoService(repositoryPort, eventPublisherPort);
    }
}
