package com.novatec.apiproductos.domain.port.in;

import com.novatec.apiproductos.domain.model.PaginaResultado;
import com.novatec.apiproductos.domain.model.Producto;
import com.novatec.apiproductos.domain.model.ProductoFiltro;

public interface ProductoUseCase {
    Producto registrar(Producto producto);
    Producto consultarPorCodigo(String codigo, boolean soloActivos);
    PaginaResultado<Producto> listar(ProductoFiltro filtro);
    Producto actualizar(String codigo, Producto cambios);
    Producto desactivar(String codigo);
}
