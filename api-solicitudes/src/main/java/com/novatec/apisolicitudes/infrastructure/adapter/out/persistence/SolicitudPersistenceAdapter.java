package com.novatec.apisolicitudes.infrastructure.adapter.out.persistence;

import com.novatec.apisolicitudes.domain.model.EstadoSolicitud;
import com.novatec.apisolicitudes.domain.model.Solicitud;
import com.novatec.apisolicitudes.domain.port.out.SolicitudRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SolicitudPersistenceAdapter implements SolicitudRepositoryPort {
    private final SolicitudJpaRepository jpaRepository;

    @Override
    @Transactional
    public Solicitud guardar(Solicitud solicitud) {
        return toDomain(jpaRepository.save(toEntity(solicitud)));
    }

    @Override
    @Transactional
    public List<Solicitud> guardarTodas(List<Solicitud> solicitudes) {
        List<SolicitudEntity> entidades = solicitudes.stream()
                .map(this::toEntity)
                .toList();
        return jpaRepository.saveAll(entidades).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Solicitud> buscarPorId(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Solicitud> buscarPorCliente(String numeroDocumentoCliente) {
        return jpaRepository
                .findByNumeroDocumentoClienteOrderByFechaCreacionDesc(numeroDocumentoCliente)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Solicitud> buscarPorProductoYEstado(String codigoProducto, EstadoSolicitud estado) {
        return jpaRepository
                .findByCodigoProductoAndEstado(codigoProducto, estado)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeSolicitudPorClienteProductoYEstado(
            String numeroDocumentoCliente,
            String codigoProducto,
            EstadoSolicitud estado) {
        return jpaRepository.existsByNumeroDocumentoClienteAndCodigoProductoAndEstado(
                numeroDocumentoCliente,
                codigoProducto,
                estado
        );
    }

    private SolicitudEntity toEntity(Solicitud s) {
        return SolicitudEntity.builder()
                .id(s.id())
                .numeroDocumentoCliente(s.numeroDocumentoCliente())
                .codigoProducto(s.codigoProducto())
                .montoInicial(s.montoInicial())
                .moneda(s.moneda())
                .estado(s.estado())
                .motivoRechazo(s.motivoRechazo())
                .fechaCreacion(s.fechaCreacion())
                .fechaActualizacion(s.fechaActualizacion())
                .build();
    }

    private Solicitud toDomain(SolicitudEntity e) {
        return Solicitud.builder()
                .id(e.getId())
                .numeroDocumentoCliente(e.getNumeroDocumentoCliente())
                .codigoProducto(e.getCodigoProducto())
                .montoInicial(e.getMontoInicial())
                .moneda(e.getMoneda())
                .estado(e.getEstado())
                .motivoRechazo(e.getMotivoRechazo())
                .fechaCreacion(e.getFechaCreacion())
                .fechaActualizacion(e.getFechaActualizacion())
                .build();
    }
}
