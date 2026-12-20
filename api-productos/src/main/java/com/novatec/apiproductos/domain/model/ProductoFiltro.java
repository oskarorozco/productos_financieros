package com.novatec.apiproductos.domain.model;

import java.math.BigDecimal;

public record ProductoFiltro(
        String tipo,
        EstadoProducto estado,
        BigDecimal tasaMin,
        BigDecimal tasaMax,
        int page,
        int size
) {}
