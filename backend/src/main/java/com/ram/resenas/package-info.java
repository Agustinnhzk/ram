/**
 * Módulo de reseñas (ADR-019): lo que dicen los clientes, para mostrar en el inicio de la tienda.
 *
 * <p>Se cargan a mano desde el sistema (copiando las que dejan en Google) y se elige cuáles se publican.
 * No se traen solas de Google a propósito: no hace falta una cuenta de Google Cloud ni una clave de API,
 * y el taller decide qué se muestra. Como todo dato por taller, el filtro lo aplica la persistencia (ADR-005).
 */
@org.springframework.modulith.ApplicationModule(displayName = "Reseñas")
package com.ram.resenas;
