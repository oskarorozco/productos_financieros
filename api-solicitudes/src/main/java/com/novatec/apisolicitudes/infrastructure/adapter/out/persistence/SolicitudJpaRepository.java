package com.novatec.apisolicitudes.infrastructure.adapter.out.persistence;

import com.novatec.apisolicitudes.domain.model.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitudJpaRepository extends JpaRepository<SolicitudEntity, Long> {
    List<SolicitudEntity> findByNumeroDocumentoClienteOrderByFechaCreacionDesc(String numeroDocumentoCliente);

    List<SolicitudEntity> findByCodigoProductoAndEstado(String codigoProducto, EstadoSolicitud estado);

    boolean existsByNumeroDocumentoClienteAndCodigoProductoAndEstado(
            String numeroDocumentoCliente,
            String codigoProducto,
            EstadoSolicitud estado
    );
}
