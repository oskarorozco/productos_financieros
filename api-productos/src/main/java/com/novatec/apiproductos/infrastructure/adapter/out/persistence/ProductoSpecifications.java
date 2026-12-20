package com.novatec.apiproductos.infrastructure.adapter.out.persistence;

import com.novatec.apiproductos.domain.model.ProductoFiltro;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProductoSpecifications {
    public static Specification<ProductoEntity> conFiltro(ProductoFiltro filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filtro.tipo() != null && !filtro.tipo().isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("tipo")), filtro.tipo().trim().toUpperCase(Locale.ROOT)));
            }
            if (filtro.estado() != null) {
                predicates.add(cb.equal(root.get("estado"), filtro.estado()));
            }
            if (filtro.tasaMin() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("tasaInteresAnual"), filtro.tasaMin()));
            }
            if (filtro.tasaMax() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("tasaInteresAnual"), filtro.tasaMax()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
