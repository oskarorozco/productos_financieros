package com.novatec.apisolicitudes.domain.port.out;

import com.novatec.apisolicitudes.domain.model.EstadoSolicitud;
import com.novatec.apisolicitudes.domain.model.Solicitud;

import java.util.List;
import java.util.Optional;

public interface SolicitudRepositoryPort {
    Solicitud guardar(Solicitud solicitud);
    List<Solicitud> guardarTodas(List<Solicitud> solicitudes);
    Optional<Solicitud> buscarPorId(Long id);
    List<Solicitud> buscarPorCliente(String numeroDocumentoCliente);
    List<Solicitud> buscarPorProductoYEstado(String codigoProducto, EstadoSolicitud estado);
    boolean existeSolicitudPorClienteProductoYEstado(
            String numeroDocumentoCliente,
            String codigoProducto,
            EstadoSolicitud estado
    );
}
