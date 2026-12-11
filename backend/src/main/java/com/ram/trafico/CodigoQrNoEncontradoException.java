package com.ram.trafico;

public class CodigoQrNoEncontradoException extends RuntimeException {

    public CodigoQrNoEncontradoException(String codigo) {
        super("No existe el código " + codigo);
    }
}
