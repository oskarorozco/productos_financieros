package com.novatec.apiproductos.domain.port.out;

import com.novatec.apiproductos.domain.model.PaginaResultado;
import com.novatec.apiproductos.domain.model.Producto;
import com.novatec.apiproductos.domain.model.ProductoFiltro;

import java.util.Optional;

public interface ProductoRepositoryPort {
    boolean existePorCodigo(String codigo);
    Producto guardar(Producto producto);
    Optional<Producto> buscarPorCodigo(String codigo);
    PaginaResultado<Producto> buscarConFiltros(ProductoFiltro filtro);
}
