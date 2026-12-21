package com.novatec.apiproductos.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.novatec.apiproductos.domain.exception.ProductoInactivoException;
import com.novatec.apiproductos.domain.model.EstadoProducto;
import com.novatec.apiproductos.domain.model.Moneda;
import com.novatec.apiproductos.domain.model.Producto;
import com.novatec.apiproductos.domain.port.out.ProductoEventPublisherPort;
import com.novatec.apiproductos.domain.port.out.ProductoRepositoryPort;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepositoryPort repository;

    @Mock
    private ProductoEventPublisherPort eventPublisher;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void rechazaTarjetaCreditoEnUsd() {
        assertThrows(
                IllegalArgumentException.class,
                () -> Producto.builder()
                        .codigo("TDC-USD-001")
                        .nombre("Tarjeta Internacional USD")
                        .tipo("TARJETA_CREDITO")
                        .descripcion("No permitida en USD")
                        .tasaInteresAnual(new BigDecimal("24.00"))
                        .montoMinimoApertura(new BigDecimal("500.00"))
                        .moneda(Moneda.USD)
                        .estado(EstadoProducto.ACTIVO)
                        .build()
        );
    }

    @Test
    void noPermiteActualizarProductoInactivoSinReactivarlo() {
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);
        Producto inactivo = Producto.builder()
                .id(1L)
                .codigo("CDT-COP-001")
                .nombre("CDT 180 días")
                .tipo("CDT")
                .descripcion("Descripción inicial")
                .tasaInteresAnual(new BigDecimal("10.00"))
                .montoMinimoApertura(new BigDecimal("500000.00"))
                .moneda(Moneda.COP)
                .estado(EstadoProducto.INACTIVO)
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .build();

        Producto cambios = Producto.builder()
                .codigo("CDT-COP-001")
                .nombre("CDT 180 días actualizado")
                .tipo("CDT")
                .descripcion("Nueva descripción")
                .tasaInteresAnual(new BigDecimal("11.00"))
                .montoMinimoApertura(new BigDecimal("500000.00"))
                .moneda(Moneda.COP)
                .estado(EstadoProducto.INACTIVO)
                .build();

        when(repository.buscarPorCodigo("CDT-COP-001")).thenReturn(Optional.of(inactivo));

        assertThrows(
                ProductoInactivoException.class,
                () -> productoService.actualizar("CDT-COP-001", cambios)
        );
        verify(repository, never()).guardar(any());
    }

    @Test
    void desactivarProductoActivoLoMarcaInactivoYPublicaEvento() {
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);
        Producto activo = Producto.builder()
                .id(2L)
                .codigo("AHO-COP-002")
                .nombre("Cuenta Ahorros")
                .tipo("CUENTA_AHORROS")
                .descripcion("Cuenta en pesos")
                .tasaInteresAnual(new BigDecimal("6.25"))
                .montoMinimoApertura(new BigDecimal("50000.00"))
                .moneda(Moneda.COP)
                .estado(EstadoProducto.ACTIVO)
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .build();

        when(repository.buscarPorCodigo("AHO-COP-002")).thenReturn(Optional.of(activo));
        when(repository.guardar(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = productoService.desactivar("AHO-COP-002");

        assertEquals(EstadoProducto.INACTIVO, resultado.estado());
        verify(eventPublisher).publicarProductoDesactivado("AHO-COP-002");
    }

    @Test
    void desactivarProductoYaInactivoNoReenviaEvento() {
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);
        Producto inactivo = Producto.builder()
                .id(2L)
                .codigo("AHO-COP-002")
                .nombre("Cuenta Ahorros")
                .tipo("CUENTA_AHORROS")
                .descripcion("Cuenta en pesos")
                .tasaInteresAnual(new BigDecimal("6.25"))
                .montoMinimoApertura(new BigDecimal("50000.00"))
                .moneda(Moneda.COP)
                .estado(EstadoProducto.INACTIVO)
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .build();

        when(repository.buscarPorCodigo("AHO-COP-002")).thenReturn(Optional.of(inactivo));

        Producto resultado = productoService.desactivar("AHO-COP-002");

        assertEquals(EstadoProducto.INACTIVO, resultado.estado());
        verify(eventPublisher, never()).publicarProductoDesactivado(any());
    }
}
