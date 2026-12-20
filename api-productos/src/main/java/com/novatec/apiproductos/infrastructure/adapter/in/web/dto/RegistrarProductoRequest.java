package com.novatec.apiproductos.infrastructure.adapter.in.web.dto;

import com.novatec.apiproductos.domain.model.EstadoProducto;
import com.novatec.apiproductos.domain.model.Moneda;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record RegistrarProductoRequest(
        @Schema(example = "AHO-COP-001")
        @NotBlank @Size(max = 50)
        String codigo,

        @Schema(example = "Cuenta de Ahorros Tradicional")
        @NotBlank @Size(max = 120)
        String nombre,

        @Schema(example = "CUENTA_AHORROS")
        @NotBlank @Size(max = 50)
        String tipo,

        @Schema(example = "Cuenta de ahorros en pesos colombianos")
        String descripcion,

        @Schema(example = "4.50")
        @NotNull
        @DecimalMin("0.00") @DecimalMax("100.00")
        BigDecimal tasaInteresAnual,

        @Schema(example = "50000.00")
        @NotNull @DecimalMin("0.00")
        BigDecimal montoMinimoApertura,

        @NotNull
        Moneda moneda,

        @Schema(example = "ACTIVO")
        EstadoProducto estado
) {}
