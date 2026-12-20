package com.novatec.apiproductos.application.service;

import com.novatec.apiproductos.domain.exception.CodigoProductoDuplicadoException;
import com.novatec.apiproductos.domain.exception.ProductoNoEncontradoException;
import com.novatec.apiproductos.domain.model.EstadoProducto;
import com.novatec.apiproductos.domain.model.PaginaResultado;
import com.novatec.apiproductos.domain.model.Producto;
import com.novatec.apiproductos.domain.model.ProductoFiltro;
import com.novatec.apiproductos.domain.port.in.ProductoUseCase;
import com.novatec.apiproductos.domain.port.out.ProductoEventPublisherPort;
import com.novatec.apiproductos.domain.port.out.ProductoRepositoryPort;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;

@RequiredArgsConstructor
public class ProductoService implements ProductoUseCase {

    private final ProductoRepositoryPort repository;
    private final ProductoEventPublisherPort eventPublisher;

    @Override
    public Producto registrar(Producto producto) {
        String codigoNormalizado = normalizarCodigo(producto.codigo());
        if (repository.existePorCodigo(codigoNormalizado)) {
            throw new CodigoProductoDuplicadoException(codigoNormalizado);
        }
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);
        Producto nuevo = producto.toBuilder()
                .id(null)
                .codigo(codigoNormalizado)
                .nombre(producto.nombre().trim())
                .tipo(producto.tipo().trim())
                .estado(producto.estado() != null ? producto.estado() : EstadoProducto.ACTIVO)
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .build();
        return repository.guardar(nuevo);
    }

    @Override
    public Producto consultarPorCodigo(String codigo, boolean soloActivos) {
        String codigoNormalizado = normalizarCodigo(codigo);
        return repository.buscarPorCodigo(codigoNormalizado)
                .filter(p -> !soloActivos || p.estado() == EstadoProducto.ACTIVO)
                .orElseThrow(() -> new ProductoNoEncontradoException(codigoNormalizado));
    }

    @Override
    public PaginaResultado<Producto> listar(ProductoFiltro filtro) {
        if (filtro.tasaMin() != null && filtro.tasaMax() != null
                && filtro.tasaMin().compareTo(filtro.tasaMax()) > 0) {
            throw new IllegalArgumentException("tasaMin no puede ser mayor que tasaMax");
        }
        return repository.buscarConFiltros(filtro);
    }

    @Override
    public Producto actualizar(String codigo, Producto cambios) {
        Producto actual = consultarPorCodigo(codigo, false);
        Producto actualizado = actual.actualizar(
                cambios.nombre().trim(),
                cambios.tipo().trim(),
                cambios.descripcion(),
                cambios.tasaInteresAnual(),
                cambios.montoMinimoApertura(),
                cambios.moneda(),
                cambios.estado(),
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        return repository.guardar(actualizado);
    }

    @Override
    public Producto desactivar(String codigo) {
        Producto actual = consultarPorCodigo(codigo, false);
        if (actual.estado() == EstadoProducto.INACTIVO) {
            return actual;
        }
        Producto desactivado = repository.guardar(actual.desactivar(OffsetDateTime.now(ZoneOffset.UTC)));
        eventPublisher.publicarProductoDesactivado(desactivado.codigo());
        return desactivado;
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }
}
