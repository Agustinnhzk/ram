package com.ram.proyectos;

import java.time.LocalDate;
import java.util.List;

/**
 * Lo que se carga en el formulario de un proyecto.
 *
 * @param cliente        opcional: el cliente o su rubro, como se quiera mostrar ("Consultora de seguridad laboral")
 * @param resumen        una o dos oraciones: va en la tarjeta y en la descripción para Google
 * @param resultado      opcional: qué cambió para el cliente
 * @param tecnologias    opcional: "Next.js", "Spring Boot"... (se muestran como etiquetas)
 * @param enlace         opcional: el sitio funcionando (si es web y el cliente quiere que se vea)
 * @param video          opcional: el link de un reel de Instagram o un video de YouTube
 * @param consentimiento el cliente aceptó que se publique (sin esto no se puede publicar)
 */
public record ProyectoNuevo(TipoDeProyecto tipo, String titulo, String cliente, String resumen, String desafio, String solucion,
                            String resultado, List<String> tecnologias, String enlace, String video, LocalDate fecha,
                            boolean consentimiento, boolean publicado) {
}
