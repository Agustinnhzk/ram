package com.ram.proyectos.aplicacion;

import com.ram.archivos.ImagenLista;
import com.ram.proyectos.dominio.Proyecto;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Puerto de salida: dónde viven los proyectos y sus fotos (en la base, como las de productos). */
public interface ProyectosRepositorio {

    /** Del más reciente al más viejo (por fecha del proyecto y, a igual fecha, por carga). */
    List<Proyecto> todos();

    Optional<Proyecto> porId(UUID id);

    Optional<Proyecto> porSlug(String slug);

    boolean existeSlug(String slug);

    void guardar(Proyecto proyecto);

    /** El proyecto con sus fotos. */
    void borrar(UUID id);

    // ─── Fotos ───────────────────────────────────────────────────────────────────────────────

    /** Las fotos de un proyecto, en orden. */
    List<UUID> fotosDe(UUID proyecto);

    /** Las de todos los proyectos del taller en una sola consulta (para los listados). */
    Map<UUID, List<UUID>> fotosDeTodos();

    /** De qué proyecto es una foto. */
    Optional<UUID> proyectoDeLaFoto(UUID foto);

    /** La agrega al final. */
    UUID agregarFoto(UUID proyecto, ImagenLista grande, ImagenLista chica);

    void borrarFoto(UUID foto);

    /** Guarda el orden (la lista tiene exactamente las fotos del proyecto). */
    void ordenarFotos(UUID proyecto, List<UUID> fotos);

    Optional<byte[]> archivo(UUID foto, boolean chica);
}
