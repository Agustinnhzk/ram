package com.ram.proyectos;

public class ProyectoNoEncontradoException extends RuntimeException {

    public ProyectoNoEncontradoException(String que) {
        super("No existe el proyecto " + que);
    }
}
