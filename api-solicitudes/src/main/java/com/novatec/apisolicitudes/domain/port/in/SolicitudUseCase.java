package com.novatec.apisolicitudes.domain.port.in;

import com.novatec.apisolicitudes.domain.model.Moneda;
import com.novatec.apisolicitudes.domain.model.Solicitud;

import java.math.BigDecimal;
import java.util.List;

public interface SolicitudUseCase {
    Solicitud crear(String numeroDocumentoCliente, String codigoProducto, BigDecimal montoInicial, Moneda moneda);
    Solicitud aprobar(Long id);
    Solicitud consultarPorId(Long id);
    List<Solicitud> listarPorCliente(String numeroDocumentoCliente);
    void rechazarPendientesPorProductoDesactivado(String codigoProducto);
}
