package com.ram.catalogo;

/**
 * Cómo se cotiza la instalación de los productos de una categoría.
 *
 * @param categoria       slug de la categoría
 * @param nombreCategoria para mostrarla en el sistema
 * @param desde           precio de referencia ("Instalación desde $ X"), en pesos; null = no se muestra precio
 */
public record DatosInstalacion(String categoria, String nombreCategoria, Cuestionario cuestionario, Long desde) {
}
