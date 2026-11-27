package com.ram.resenas;

import java.time.LocalDate;
import java.util.UUID;

/** Una reseña tal como se muestra. */
public record DatosResena(UUID id, String autor, int estrellas, String texto, LocalDate fecha, boolean publicada) {
}
