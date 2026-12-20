package com.novatec.apiproductos.domain.exception;

public class CodigoProductoDuplicadoException extends RuntimeException{
    public CodigoProductoDuplicadoException(String codigo) {
        super("Ya existe un producto registrado con el código: " + codigo);
    }
}
