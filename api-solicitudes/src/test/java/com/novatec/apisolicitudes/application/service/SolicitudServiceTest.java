package com.novatec.apisolicitudes.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.novatec.apisolicitudes.domain.model.EstadoSolicitud;
import com.novatec.apisolicitudes.domain.model.Moneda;
import com.novatec.apisolicitudes.domain.model.ProductoCatalogoInfo;
import com.novatec.apisolicitudes.domain.model.Solicitud;
import com.novatec.apisolicitudes.domain.port.out.ProductoCatalogoPort;
import com.novatec.apisolicitudes.domain.port.out.SolicitudRepositoryPort;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolicitudServiceTest {

    @Mock
    private SolicitudRepositoryPort repository;

    @Mock
    private ProductoCatalogoPort productoCatalogo;

    @InjectMocks
    private SolicitudService solicitudService;

    @Test
    void creaSolicitudPendienteCuandoApiProductosRespondeProductoActivoValido() {
        ProductoCatalogoInfo respuestaProductos = new ProductoCatalogoInfo(
                "AHO-COP-002",
                new BigDecimal("50000.00"),
                Moneda.COP,
                "ACTIVO"
        );
        when(productoCatalogo.consultarPorCodigo("AHO-COP-002"))
                .thenReturn(Optional.of(respuestaProductos));
        when(repository.existeSolicitudPorClienteProductoYEstado(
                "1020304050", "AHO-COP-002", EstadoSolicitud.PENDIENTE))
                .thenReturn(false);
        when(repository.guardar(any(Solicitud.class))).thenAnswer(inv -> inv.getArgument(0));

        Solicitud creada = solicitudService.crear(
                "1020304050",
                "AHO-COP-002",
                new BigDecimal("150000.00"),
                Moneda.COP
        );

        assertEquals(EstadoSolicitud.PENDIENTE, creada.estado());
        assertNull(creada.motivoRechazo());
    }

    @Test
    void rechazaSolicitudCuandoApiProductosNoEncuentraElProducto() {
        when(productoCatalogo.consultarPorCodigo("NO-EXISTE"))
                .thenReturn(Optional.empty());
        when(repository.guardar(any(Solicitud.class))).thenAnswer(inv -> inv.getArgument(0));

        Solicitud creada = solicitudService.crear(
                "1020304050",
                "NO-EXISTE",
                new BigDecimal("100000.00"),
                Moneda.COP
        );

        assertEquals(EstadoSolicitud.RECHAZADA, creada.estado());
        assertEquals("producto no encontrado", creada.motivoRechazo());
    }

    @Test
    void rechazaSegundaSolicitudPendienteDelMismoClienteYProducto() {
        ProductoCatalogoInfo respuestaProductos = new ProductoCatalogoInfo(
                "AHO-COP-002",
                new BigDecimal("50000.00"),
                Moneda.COP,
                "ACTIVO"
        );
        when(productoCatalogo.consultarPorCodigo("AHO-COP-002"))
                .thenReturn(Optional.of(respuestaProductos));
        when(repository.existeSolicitudPorClienteProductoYEstado(
                "1020304050", "AHO-COP-002", EstadoSolicitud.PENDIENTE))
                .thenReturn(true);
        when(repository.guardar(any(Solicitud.class))).thenAnswer(inv -> inv.getArgument(0));

        Solicitud creada = solicitudService.crear(
                "1020304050",
                "AHO-COP-002",
                new BigDecimal("150000.00"),
                Moneda.COP
        );

        assertEquals(EstadoSolicitud.RECHAZADA, creada.estado());
        assertEquals("ya existe una solicitud pendiente para este cliente y producto", creada.motivoRechazo());
    }

    @Test
    void eventoRepetidoDeProductoDesactivadoNoFallaNiActualizaSiNoHayPendientes() {
        when(repository.buscarPorProductoYEstado("AHO-COP-002", EstadoSolicitud.PENDIENTE))
                .thenReturn(List.of());

        solicitudService.rechazarPendientesPorProductoDesactivado("AHO-COP-002");

        verify(repository, never()).guardarTodas(any());
    }
}
