package com.ram.catalogo;

/**
 * Qué preguntas se le hacen al cliente en "Quiero la instalación" (ADR-020). Las preguntas en sí están en la tienda
 * (web/src/lib/instalacion.ts): acá solo se elige el juego que corresponde a cada categoría.
 */
public enum Cuestionario {
    CAMARAS,
    ALARMAS,
    /** Las de cámaras y las de alarmas juntas, para una categoría de kits combinados. */
    CAMARAS_Y_ALARMAS,
    /** Lugar, qué necesita y zona: para cualquier otra cosa que se instale. */
    GENERAL
}
