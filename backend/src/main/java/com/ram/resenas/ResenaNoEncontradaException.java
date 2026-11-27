package com.ram.resenas;

public class ResenaNoEncontradaException extends RuntimeException {

    public ResenaNoEncontradaException(String que) {
        super("No existe la reseña " + que);
    }
}
