package com.novatec.apisolicitudes.domain.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Locale;

@Builder(toBuilder = true)
public record Solicitud(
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
    public Solicitud {
        if (numeroDocumentoCliente == null || numeroDocumentoCliente.isBlank()) {
            throw new IllegalArgumentException("El número de documento del cliente es obligatorio");
        }
        numeroDocumentoCliente = numeroDocumentoCliente.trim();

        if (codigoProducto == null || codigoProducto.isBlank()) {
            throw new IllegalArgumentException("El código del producto es obligatorio");
        }
        codigoProducto = codigoProducto.trim().toUpperCase(Locale.ROOT);

        if (montoInicial == null || montoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto inicial no puede ser negativo");
        }
        if (moneda == null) {
            throw new IllegalArgumentException("La moneda debe ser COP o USD");
        }
        if (estado == null) {
            throw new IllegalArgumentException("El estado de la solicitud es obligatorio");
        }

        if (estado == EstadoSolicitud.RECHAZADA) {
            if (motivoRechazo == null || motivoRechazo.isBlank()) {
                throw new IllegalArgumentException("Una solicitud rechazada requiere un motivo");
            }
            motivoRechazo = motivoRechazo.trim();
        } else {
            motivoRechazo = null;
        }
    }

    public Solicitud aprobar(OffsetDateTime ahora) {
        return this.toBuilder()
                .estado(EstadoSolicitud.APROBADA)
                .motivoRechazo(null)
                .fechaActualizacion(ahora)
                .build();
    }

    public Solicitud rechazar(String motivo, OffsetDateTime ahora) {
        return this.toBuilder()
                .estado(EstadoSolicitud.RECHAZADA)
                .motivoRechazo(motivo)
                .fechaActualizacion(ahora)
                .build();
    }
}
