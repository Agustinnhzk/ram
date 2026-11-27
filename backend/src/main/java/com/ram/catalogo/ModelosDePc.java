package com.ram.catalogo;

import java.util.List;

/**
 * Las PC prearmadas de Armá tu PC ("Oficina y estudio", "Gamer inicial"...), ADR-019.
 * Son siempre las mismas (se crean con el taller); desde el sistema se cambia el nombre, el texto y las piezas.
 * Siempre sobre el taller de la request actual.
 */
public interface ModelosDePc {

    /** Todos, en el orden en que se muestran, cada uno con las piezas que tiene elegidas y que siguen existiendo. */
    List<DatosModeloDePc> modelos();

    /**
     * Cambia el nombre, la descripción y las piezas. Una pieza vacía (o la GPU vacía = gráficos del procesador)
     * se manda como null o sin el tipo.
     *
     * @throws SinPermisoException             si quien lo pide no es Dueño
     * @throws ModeloDePcNoEncontradoException si no existe ese modelo
     * @throws IllegalArgumentException        si un producto no existe o no es un componente de ese tipo (el mensaje se puede mostrar)
     */
    void editar(String slug, FichaDeModeloDePc ficha);
}
