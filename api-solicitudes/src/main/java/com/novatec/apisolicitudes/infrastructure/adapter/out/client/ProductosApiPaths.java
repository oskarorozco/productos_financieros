package com.novatec.apisolicitudes.infrastructure.adapter.out.client;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProductosApiPaths {
    public static final String BASE_V1 = "/api/v1/productos";
    public static final String CONSULTAR_POR_CODIGO = BASE_V1 + "/{codigo}";
    public static final String QUERY_SOLO_ACTIVOS = "soloActivos";
}
