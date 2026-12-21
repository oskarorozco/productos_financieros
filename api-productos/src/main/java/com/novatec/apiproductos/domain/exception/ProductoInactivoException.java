package com.novatec.apiproductos.domain.exception;

public class ProductoInactivoException extends RuntimeException{
    public ProductoInactivoException(String codigo) {
        super("El producto " + codigo + " está INACTIVO y no se puede actualizar hasta que se reactive");
    }
}
