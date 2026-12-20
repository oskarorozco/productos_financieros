package com.novatec.apiproductos.domain.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder(toBuilder = true)
public record Producto(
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
    public Producto actualizar(
            String nombre,
            String tipo,
            String descripcion,
            BigDecimal tasaInteresAnual,
            BigDecimal montoMinimoApertura,
            Moneda moneda,
            EstadoProducto estado,
            OffsetDateTime ahora
    ) {
        return this.toBuilder()
                .nombre(nombre)
                .tipo(tipo)
                .descripcion(descripcion)
                .tasaInteresAnual(tasaInteresAnual)
                .montoMinimoApertura(montoMinimoApertura)
                .moneda(moneda)
                .estado(estado != null ? estado : this.estado)
                .fechaActualizacion(ahora)
                .build();
    }

    public Producto desactivar(OffsetDateTime ahora) {
        return this.toBuilder()
                .estado(EstadoProducto.INACTIVO)
                .fechaActualizacion(ahora)
                .build();
    }
}
