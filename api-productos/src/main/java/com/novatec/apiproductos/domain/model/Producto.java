package com.novatec.apiproductos.domain.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Locale;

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
    private static final BigDecimal TASA_MINIMA = BigDecimal.ZERO;
    private static final BigDecimal TASA_MAXIMA = new BigDecimal("100");

    public Producto {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del producto es obligatorio");
        }
        codigo = codigo.trim().toUpperCase(Locale.ROOT);

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        nombre = nombre.trim();

        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo del producto es obligatorio");
        }
        tipo = tipo.trim().toUpperCase(Locale.ROOT);

        if (tasaInteresAnual == null
                || tasaInteresAnual.compareTo(TASA_MINIMA) < 0
                || tasaInteresAnual.compareTo(TASA_MAXIMA) > 0) {
            throw new IllegalArgumentException("La tasa de interés anual debe estar entre 0 y 100");
        }
        if (montoMinimoApertura == null || montoMinimoApertura.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El monto mínimo de apertura no puede ser negativo");
        }
        if (moneda == null) {
            throw new IllegalArgumentException("La moneda debe ser COP o USD");
        }
        estado = (estado == null) ? EstadoProducto.ACTIVO : estado;
    }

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
