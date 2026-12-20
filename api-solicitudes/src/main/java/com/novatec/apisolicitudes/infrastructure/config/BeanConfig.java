package com.novatec.apisolicitudes.infrastructure.config;

import com.novatec.apisolicitudes.application.service.SolicitudService;
import com.novatec.apisolicitudes.domain.port.in.SolicitudUseCase;
import com.novatec.apisolicitudes.domain.port.out.ProductoCatalogoPort;
import com.novatec.apisolicitudes.domain.port.out.SolicitudRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {
    @Bean
    public SolicitudUseCase solicitudUseCase(
            SolicitudRepositoryPort repositoryPort,
            ProductoCatalogoPort productoCatalogoPort) {
        return new SolicitudService(repositoryPort, productoCatalogoPort);
    }
}
