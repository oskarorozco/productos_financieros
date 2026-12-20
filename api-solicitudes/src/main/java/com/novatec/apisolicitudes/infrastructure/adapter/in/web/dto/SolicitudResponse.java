package com.novatec.apisolicitudes.infrastructure.adapter.in.web.dto;

import com.novatec.apisolicitudes.domain.model.EstadoSolicitud;
import com.novatec.apisolicitudes.domain.model.Moneda;
import com.novatec.apisolicitudes.domain.model.Solicitud;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SolicitudResponse(
        Long id,
        String numeroDocumentoCliente,
        String codigoProducto,
        BigDecimal montoInicial,
        Moneda moneda,
        EstadoSolicitud estado,
        String motivoRechazo,
        OffsetDateTime fechaCreacion,
        OffsetDateTime fechaActualizacion
) {
    public static SolicitudResponse fromDomain(Solicitud s) {
        return new SolicitudResponse(
                s.id(),
                s.numeroDocumentoCliente(),
                s.codigoProducto(),
                s.montoInicial(),
                s.moneda(),
                s.estado(),
                s.motivoRechazo(),
                s.fechaCreacion(),
                s.fechaActualizacion()
        );
    }
}
