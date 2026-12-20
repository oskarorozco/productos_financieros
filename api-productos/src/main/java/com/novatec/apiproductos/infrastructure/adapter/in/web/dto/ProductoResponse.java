package com.novatec.apiproductos.infrastructure.adapter.in.web.dto;

import com.novatec.apiproductos.domain.model.EstadoProducto;
import com.novatec.apiproductos.domain.model.Moneda;
import com.novatec.apiproductos.domain.model.Producto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String tipo,
        String descripcion,
        BigDecimal tasaInteresAnual,
        BigDecimal montoMinimoApertura,
        Moneda moneda,
        EstadoProducto estado,
        OffsetDateTime fechaCreacion,
        OffsetDateTime fechaActualizacion
) {
    public static ProductoResponse fromDomain(Producto p) {
        return new ProductoResponse(
                p.id(),
                p.codigo(),
                p.nombre(),
                p.tipo(),
                p.descripcion(),
                p.tasaInteresAnual(),
                p.montoMinimoApertura(),
                p.moneda(),
                p.estado(),
                p.fechaCreacion(),
                p.fechaActualizacion()
        );
    }
}
