package com.ram.resenas.aplicacion;

import com.ram.resenas.dominio.Resena;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Puerto de salida: las reseñas del taller actual. */
public interface ResenasRepositorio {

    /** De la más nueva a la más vieja (por fecha y, con la misma fecha, por cuándo se cargó). */
    List<Resena> todas();

    Optional<Resena> porId(UUID id);

    void guardar(Resena resena);

    void borrar(UUID id);
}
