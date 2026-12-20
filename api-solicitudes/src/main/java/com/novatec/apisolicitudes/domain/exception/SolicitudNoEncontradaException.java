package com.novatec.apisolicitudes.domain.exception;

public class SolicitudNoEncontradaException extends RuntimeException {
    public SolicitudNoEncontradaException(Long id) {
        super("No existe una solicitud con el identificador: " + id);
    }
}
