package com.ram.proyectos;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Un proyecto, con sus fotos (ids, en orden: la primera es la principal). */
public record DatosProyecto(UUID id, String slug, TipoDeProyecto tipo, String titulo, String cliente, String resumen, String desafio,
                            String solucion, String resultado, List<String> tecnologias, String enlace, String video, LocalDate fecha,
                            boolean consentimiento, boolean publicado, List<UUID> fotos) {
}
