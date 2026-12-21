package com.novatec.apisolicitudes.infrastructure.adapter.in.web.dto;

import com.novatec.apisolicitudes.domain.model.Moneda;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegistrarSolicitudRequest(
        @Schema(example = "1020304050", description = "Número de documento del cliente")
        @Size(max = 30, message = "no puede superar 30 caracteres")
        String numeroDocumentoCliente,

        @Schema(example = "AHO-COP-001", description = "Código del producto solicitado")
        @Size(max = 50, message = "no puede superar 50 caracteres")
        String codigoProducto,

        @Schema(example = "100000.00", description = "Monto inicial mayor o igual a 0")
        BigDecimal montoInicial,

        @Schema(example = "COP")
        Moneda moneda
) {}
