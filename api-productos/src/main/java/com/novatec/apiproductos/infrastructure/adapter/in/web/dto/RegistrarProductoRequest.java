package com.novatec.apiproductos.infrastructure.adapter.in.web.dto;

import com.novatec.apiproductos.domain.model.EstadoProducto;
import com.novatec.apiproductos.domain.model.Moneda;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record RegistrarProductoRequest(
        @Schema(example = "CDT-COP-002", description = "Código único del producto")
        @Size(max = 50, message = "no puede superar 50 caracteres")
        String codigo,

        @Schema(example = "CDT Digital Tasa Fija 360 Días")
        @Size(max = 120, message = "no puede superar 120 caracteres")
        String nombre,

        @Schema(example = "CDT", description = "En USD solo se permiten CUENTA_AHORROS o CDT")
        @Size(max = 50, message = "no puede superar 50 caracteres")
        String tipo,

        @Schema(example = "Certificado de depósito a término fijo en pesos colombianos.")
        String descripcion,

        @Schema(example = "10.75", description = "Tasa anual entre 0 y 100")
        BigDecimal tasaInteresAnual,

        @Schema(example = "500000.00", description = "Monto mínimo mayor o igual a 0")
        BigDecimal montoMinimoApertura,

        @Schema(example = "COP")
        Moneda moneda,

        @Schema(example = "ACTIVO")
        EstadoProducto estado
) {}
