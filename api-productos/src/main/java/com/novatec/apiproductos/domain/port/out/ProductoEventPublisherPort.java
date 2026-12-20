package com.novatec.apiproductos.domain.port.out;

public interface ProductoEventPublisherPort {
    void publicarProductoDesactivado(String codigo);
}
