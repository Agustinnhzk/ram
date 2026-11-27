package com.ram.catalogo;

public class ModeloDePcNoEncontradoException extends RuntimeException {

    public ModeloDePcNoEncontradoException(String slug) {
        super("No existe el modelo de PC " + slug);
    }
}
