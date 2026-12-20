package com.novatec.apisolicitudes.domain.port.out;

import com.novatec.apisolicitudes.domain.model.ProductoCatalogoInfo;

import java.util.Optional;

public interface ProductoCatalogoPort {
    Optional<ProductoCatalogoInfo> consultarPorCodigo(String codigoProducto);
}
