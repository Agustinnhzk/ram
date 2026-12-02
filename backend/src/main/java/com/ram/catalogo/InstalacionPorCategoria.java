package com.ram.catalogo;

import java.util.List;

/**
 * "Quiero la instalación" en los productos que se instalan a domicilio (ADR-020): el cliente contesta unas preguntas
 * y se abre WhatsApp con todo escrito. Por cada categoría con instalación, qué preguntas y si se muestra un "desde $ X".
 * Siempre sobre el taller de la request actual.
 */
public interface InstalacionPorCategoria {

    /**
     * Una por cada categoría que se instala a domicilio, en el orden del catálogo. Si una categoría todavía no se
     * configuró (se creó después), viene con las preguntas generales y sin precio.
     */
    List<DatosInstalacion> todas();

    /**
     * @param desde null para no mostrar precio
     * @throws SinPermisoException       si quien lo pide no es Dueño
     * @throws IllegalArgumentException si la categoría no existe, no se instala a domicilio o el precio es inválido
     */
    void configurar(String categoria, Cuestionario cuestionario, Long desde);
}
