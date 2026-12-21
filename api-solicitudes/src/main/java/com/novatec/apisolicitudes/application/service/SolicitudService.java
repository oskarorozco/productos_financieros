package com.novatec.apisolicitudes.application.service;

import com.novatec.apisolicitudes.domain.exception.SolicitudNoEncontradaException;
import com.novatec.apisolicitudes.domain.exception.TransicionEstadoInvalidaException;
import com.novatec.apisolicitudes.domain.model.EstadoSolicitud;
import com.novatec.apisolicitudes.domain.model.Moneda;
import com.novatec.apisolicitudes.domain.model.ProductoCatalogoInfo;
import com.novatec.apisolicitudes.domain.model.Solicitud;
import com.novatec.apisolicitudes.domain.port.in.SolicitudUseCase;
import com.novatec.apisolicitudes.domain.port.out.ProductoCatalogoPort;
import com.novatec.apisolicitudes.domain.port.out.SolicitudRepositoryPort;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@RequiredArgsConstructor
public class SolicitudService implements SolicitudUseCase {
    private static final String MOTIVO_PRODUCTO_DESACTIVADO = "producto desactivado";

    private final SolicitudRepositoryPort repository;
    private final ProductoCatalogoPort productoCatalogo;

    @Override
    public Solicitud crear(
            String numeroDocumentoCliente,
            String codigoProducto,
            BigDecimal montoInicial,
            Moneda moneda) {
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);

        Solicitud borrador = Solicitud.builder()
                .numeroDocumentoCliente(numeroDocumentoCliente)
                .codigoProducto(codigoProducto)
                .montoInicial(montoInicial)
                .moneda(moneda)
                .estado(EstadoSolicitud.PENDIENTE)
                .fechaCreacion(ahora)
                .fechaActualizacion(ahora)
                .build();

        Optional<ProductoCatalogoInfo> productoOpt =
                productoCatalogo.consultarPorCodigo(borrador.codigoProducto());
        String motivoRechazo = validarReglas(
                borrador.numeroDocumentoCliente(),
                borrador.codigoProducto(),
                borrador.montoInicial(),
                borrador.moneda(),
                productoOpt
        );

        Solicitud finalizada = motivoRechazo == null
                ? borrador
                : borrador.rechazar(motivoRechazo, ahora);

        return repository.guardar(finalizada);
    }


    @Override
    public Solicitud aprobar(Long id) {
        Solicitud actual = consultarPorId(id);
        if (actual.estado() != EstadoSolicitud.PENDIENTE) {
            throw new TransicionEstadoInvalidaException(
                    "Solo se pueden aprobar solicitudes en estado PENDIENTE. Estado actual: " + actual.estado()
            );
        }
        return repository.guardar(actual.aprobar(OffsetDateTime.now(ZoneOffset.UTC)));
    }

    @Override
    public Solicitud consultarPorId(Long id) {
        return repository.buscarPorId(id)
                .orElseThrow(() -> new SolicitudNoEncontradaException(id));
    }

    @Override
    public List<Solicitud> listarPorCliente(String numeroDocumentoCliente) {
        return repository.buscarPorCliente(numeroDocumentoCliente.trim());
    }

    @Override
    public void rechazarPendientesPorProductoDesactivado(String codigoProducto) {
        String codigo = codigoProducto.trim().toUpperCase(Locale.ROOT);
        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);
        List<Solicitud> rechazadas = repository
                .buscarPorProductoYEstado(codigo, EstadoSolicitud.PENDIENTE)
                .stream()
                .map(solicitud -> solicitud.rechazar(MOTIVO_PRODUCTO_DESACTIVADO, ahora))
                .toList();

        if (!rechazadas.isEmpty()) {
            repository.guardarTodas(rechazadas);
        }
    }

    private String validarReglas(
            String documento,
            String codigo,
            BigDecimal montoInicial,
            Moneda moneda,
            Optional<ProductoCatalogoInfo> productoOpt) {
        if (productoOpt.isEmpty()) {
            return "producto no encontrado";
        }
        ProductoCatalogoInfo producto = productoOpt.get();
        if (!producto.estaActivo()) {
            return MOTIVO_PRODUCTO_DESACTIVADO;
        }
        if (producto.moneda() != moneda) {
            return "moneda no coincide con la del producto (" + producto.moneda() + ")";
        }
        if (montoInicial.compareTo(producto.montoMinimoApertura()) < 0) {
            return "monto inicial inferior al mínimo de apertura (" + producto.montoMinimoApertura() + ")";
        }
        if (repository.existeSolicitudPorClienteProductoYEstado(documento, codigo, EstadoSolicitud.PENDIENTE)) {
            return "ya existe una solicitud pendiente para este cliente y producto";
        }
        return null;
    }
}
