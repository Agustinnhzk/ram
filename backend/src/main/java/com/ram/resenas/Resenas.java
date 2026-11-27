package com.ram.resenas;

import java.util.List;
import java.util.UUID;

/** Puerto de entrada del módulo. Siempre sobre el taller actual. Lo que modifica: solo el Dueño. */
public interface Resenas {

    /** Para la tienda: las publicadas, de la más nueva a la más vieja. */
    List<DatosResena> publicadas();

    /** Para el sistema: todas (publicadas o no), de la más nueva a la más vieja. */
    List<DatosResena> todas();

    /** @throws IllegalArgumentException con un mensaje para mostrar, si falta algo o las estrellas no van de 1 a 5 */
    UUID crear(ResenaNueva datos);

    /** @throws ResenaNoEncontradaException si no existe en este taller */
    void editar(UUID id, ResenaNueva datos);

    void borrar(UUID id);
}
