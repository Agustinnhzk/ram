package com.ram.resenas;

import java.time.LocalDate;

/**
 * Lo que se carga en el formulario de una reseña.
 *
 * @param autor     como firmó el cliente ("Laura G.")
 * @param estrellas de 1 a 5
 * @param fecha     cuándo la escribió; null = hoy. No puede ser futura.
 * @param publicada si se muestra en la tienda
 */
public record ResenaNueva(String autor, int estrellas, String texto, LocalDate fecha, boolean publicada) {
}
