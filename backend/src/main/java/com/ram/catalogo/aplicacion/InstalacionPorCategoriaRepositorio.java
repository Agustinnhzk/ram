package com.ram.catalogo.aplicacion;

import com.ram.catalogo.Cuestionario;

import java.util.Map;
import java.util.UUID;

/** Puerto de salida: cómo se cotiza la instalación de cada categoría del taller actual. */
public interface InstalacionPorCategoriaRepositorio {

    /** Las configuradas, por id de categoría. */
    Map<UUID, Configuracion> todas();

    void guardar(UUID categoriaId, Configuracion configuracion);

    /** @param desde null = sin precio de referencia */
    record Configuracion(Cuestionario cuestionario, Long desde) {
    }
}
