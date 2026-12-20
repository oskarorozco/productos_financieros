package com.novatec.apiproductos.infrastructure.adapter.in.web.dto;

import com.novatec.apiproductos.domain.model.EstadoProducto;
import com.novatec.apiproductos.domain.model.Moneda;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ActualizarProductoRequest(
        @NotBlank @Size(max = 120)
        String nombre,

        @NotBlank @Size(max = 50)
        String tipo,

        String descripcion,

        @NotNull @DecimalMin("0.00") @DecimalMax("100.00")
        BigDecimal tasaInteresAnual,

        @NotNull @DecimalMin("0.00")
        BigDecimal montoMinimoApertura,

        @NotNull
        Moneda moneda,

        EstadoProducto estado
) {}
