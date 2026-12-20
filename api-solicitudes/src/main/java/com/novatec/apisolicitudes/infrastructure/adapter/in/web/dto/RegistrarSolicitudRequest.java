package com.novatec.apisolicitudes.infrastructure.adapter.in.web.dto;

import com.novatec.apisolicitudes.domain.model.Moneda;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegistrarSolicitudRequest(
        @Schema(example = "1020304050")
        @NotBlank @Size(max = 30)
        String numeroDocumentoCliente,

        @Schema(example = "AHO-COP-001")
        @NotBlank @Size(max = 50)
        String codigoProducto,

        @Schema(example = "100000.00")
        @NotNull @DecimalMin("0.00")
        BigDecimal montoInicial,

        @NotNull
        Moneda moneda
) {}
