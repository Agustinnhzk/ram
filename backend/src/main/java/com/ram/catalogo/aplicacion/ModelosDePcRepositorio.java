package com.ram.catalogo.aplicacion;

import com.ram.catalogo.dominio.ModeloDePc;

import java.util.List;
import java.util.Optional;

/** Puerto de salida: las PC prearmadas del taller actual. */
public interface ModelosDePcRepositorio {

    /** Ordenados por posición. */
    List<ModeloDePc> todos();

    Optional<ModeloDePc> porSlug(String slug);

    void guardar(ModeloDePc modelo);
}
