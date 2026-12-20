package com.novatec.apisolicitudes.domain.model;

import java.math.BigDecimal;

public record ProductoCatalogoInfo(
        String codigo,
        BigDecimal montoMinimoApertura,
        Moneda moneda,
        String estado
) {
    public boolean estaActivo() {
        return "ACTIVO".equalsIgnoreCase(estado);
    }
}
