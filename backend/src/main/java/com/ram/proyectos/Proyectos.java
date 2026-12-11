package com.ram.proyectos;

import com.ram.archivos.ArchivoSubido;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Puerto de entrada del módulo. Siempre sobre el taller actual. Lo que modifica: solo el Dueño. */
public interface Proyectos {

    // ─── Tienda (sin login) ──────────────────────────────────────────────────────────────────

    /** Los publicados, del más reciente al más viejo. */
    List<DatosProyecto> publicados();

    Optional<DatosProyecto> publicado(String slug);

    /** Una foto de un proyecto PUBLICADO (JPEG). La de uno sin publicar no se ve desde la tienda. */
    Optional<byte[]> fotoPublica(UUID foto, boolean chica);

    // ─── Sistema ─────────────────────────────────────────────────────────────────────────────

    /** Todos (publicados o no), del más reciente al más viejo. */
    List<DatosProyecto> todos();

    Optional<DatosProyecto> obtener(UUID id);

    UUID crear(ProyectoNuevo datos);

    void editar(UUID id, ProyectoNuevo datos);

    /** Con sus fotos. */
    void borrar(UUID id);

    UUID agregarFoto(UUID proyecto, ArchivoSubido imagen);

    void borrarFoto(UUID proyecto, UUID foto);

    /** El nuevo orden: todas las fotos del proyecto, una vez cada una. */
    void ordenarFotos(UUID proyecto, List<UUID> orden);

    /** Cualquier foto (publicado o no), para el sistema. */
    Optional<byte[]> foto(UUID foto, boolean chica);
}
