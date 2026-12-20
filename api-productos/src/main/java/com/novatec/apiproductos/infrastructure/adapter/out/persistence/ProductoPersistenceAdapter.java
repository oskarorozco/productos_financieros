package com.novatec.apiproductos.infrastructure.adapter.out.persistence;

import com.novatec.apiproductos.domain.model.PaginaResultado;
import com.novatec.apiproductos.domain.model.Producto;
import com.novatec.apiproductos.domain.model.ProductoFiltro;
import com.novatec.apiproductos.domain.port.out.ProductoRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductoPersistenceAdapter implements ProductoRepositoryPort {

    private final ProductoJpaRepository jpaRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean existePorCodigo(String codigo) {
        return jpaRepository.existsByCodigo(codigo);
    }

    @Override
    @Transactional
    public Producto guardar(Producto producto) {
        return toDomain(jpaRepository.save(toEntity(producto)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Producto> buscarPorCodigo(String codigo) {
        return jpaRepository.findByCodigo(codigo).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaResultado<Producto> buscarConFiltros(ProductoFiltro filtro) {
        PageRequest pageable = PageRequest.of(
                filtro.page(),
                filtro.size(),
                Sort.by(Sort.Direction.ASC, "id")
        );
        Page<ProductoEntity> page = jpaRepository.findAll(
                ProductoSpecifications.conFiltro(filtro),
                pageable
        );
        return new PaginaResultado<>(
                page.getContent().stream().map(this::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    private ProductoEntity toEntity(Producto p) {
        return ProductoEntity.builder()
                .id(p.id())
                .codigo(p.codigo())
                .nombre(p.nombre())
                .tipo(p.tipo())
                .descripcion(p.descripcion())
                .tasaInteresAnual(p.tasaInteresAnual())
                .montoMinimoApertura(p.montoMinimoApertura())
                .moneda(p.moneda())
                .estado(p.estado())
                .fechaCreacion(p.fechaCreacion())
                .fechaActualizacion(p.fechaActualizacion())
                .build();
    }

    private Producto toDomain(ProductoEntity e) {
        return Producto.builder()
                .id(e.getId())
                .codigo(e.getCodigo())
                .nombre(e.getNombre())
                .tipo(e.getTipo())
                .descripcion(e.getDescripcion())
                .tasaInteresAnual(e.getTasaInteresAnual())
                .montoMinimoApertura(e.getMontoMinimoApertura())
                .moneda(e.getMoneda())
                .estado(e.getEstado())
                .fechaCreacion(e.getFechaCreacion())
                .fechaActualizacion(e.getFechaActualizacion())
                .build();
    }

}
