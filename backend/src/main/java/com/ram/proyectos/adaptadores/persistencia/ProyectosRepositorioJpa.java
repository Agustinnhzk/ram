package com.ram.proyectos.adaptadores.persistencia;

import com.ram.archivos.ImagenLista;
import com.ram.proyectos.aplicacion.ProyectosRepositorio;
import com.ram.proyectos.dominio.Tecnologias;
import com.ram.proyectos.dominio.Proyecto;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
class ProyectosRepositorioJpa implements ProyectosRepositorio {

    private final ProyectoJpaRepository proyectos;
    private final FotoProyectoJpaRepository fotos;
    private final ArchivoFotoProyectoJpaRepository archivos;
    private final Clock reloj = Clock.systemUTC();

    ProyectosRepositorioJpa(ProyectoJpaRepository proyectos, FotoProyectoJpaRepository fotos, ArchivoFotoProyectoJpaRepository archivos) {
        this.proyectos = proyectos;
        this.fotos = fotos;
        this.archivos = archivos;
    }

    @Override
    public List<Proyecto> todos() {
        return proyectos.todos().stream().map(ProyectosRepositorioJpa::aDominio).toList();
    }

    @Override
    public Optional<Proyecto> porId(UUID id) {
        return proyectos.buscarPorId(id).map(ProyectosRepositorioJpa::aDominio);
    }

    @Override
    public Optional<Proyecto> porSlug(String slug) {
        return proyectos.buscarPorSlug(slug).map(ProyectosRepositorioJpa::aDominio);
    }

    @Override
    public boolean existeSlug(String slug) {
        return proyectos.existeSlug(slug);
    }

    @Override
    public void guardar(Proyecto t) {
        ProyectoJpaEntity entidad = proyectos.buscarPorId(t.id()).orElseGet(() -> new ProyectoJpaEntity(t.id(), t.slug(), t.creadoEn()));
        entidad.actualizar(t.tipo(), t.titulo(), t.cliente(), t.resumen(), t.desafio(), t.solucion(), t.resultado(),
                Tecnologias.unir(t.tecnologias()), t.enlace(), t.video(), t.fecha(), t.consentimiento(), t.publicado());
        proyectos.save(entidad);
    }

    /** Primero los archivos, después las fotos (que los archivos referencian) y al final el proyecto. */
    @Override
    public void borrar(UUID id) {
        for (FotoProyectoJpaEntity f : fotos.deProyecto(id)) {
            archivos.buscarPorId(f.getId()).ifPresent(archivos::delete);
        }
        archivos.flush();
        fotos.deleteAll(fotos.deProyecto(id));
        fotos.flush();
        proyectos.buscarPorId(id).ifPresent(proyectos::delete);
        proyectos.flush();
    }

    // ─── Fotos ───────────────────────────────────────────────────────────────────────────────

    @Override
    public List<UUID> fotosDe(UUID proyecto) {
        return fotos.deProyecto(proyecto).stream().map(FotoProyectoJpaEntity::getId).toList();
    }

    @Override
    public Map<UUID, List<UUID>> fotosDeTodos() {
        Map<UUID, List<UUID>> resultado = new LinkedHashMap<>();
        for (FotoProyectoJpaEntity f : fotos.todas()) {
            resultado.computeIfAbsent(f.getProyectoId(), k -> new ArrayList<>()).add(f.getId());
        }
        return resultado;
    }

    @Override
    public Optional<UUID> proyectoDeLaFoto(UUID foto) {
        return fotos.buscarPorId(foto).map(FotoProyectoJpaEntity::getProyectoId);
    }

    /** Primero la fila de la foto y después el archivo (que la referencia): flush entre medio, como en productos. */
    @Override
    public UUID agregarFoto(UUID proyecto, ImagenLista grande, ImagenLista chica) {
        proyectos.flush();
        UUID id = UUID.randomUUID();
        int posicion = fotos.deProyecto(proyecto).size();
        fotos.save(new FotoProyectoJpaEntity(id, proyecto, posicion, grande.ancho(), grande.alto(), reloj.instant()));
        fotos.flush();
        archivos.save(new ArchivoFotoProyectoJpaEntity(id, grande.jpeg(), chica.jpeg()));
        return id;
    }

    /** Al revés que al agregar: primero el archivo, después la foto. Y se reacomodan las posiciones. */
    @Override
    public void borrarFoto(UUID foto) {
        Optional<FotoProyectoJpaEntity> fila = fotos.buscarPorId(foto);
        if (fila.isEmpty()) {
            return;
        }
        UUID proyecto = fila.get().getProyectoId();
        // Se borra lo que se encontró (con el filtro de taller), nunca "por id a ciegas".
        archivos.buscarPorId(foto).ifPresent(archivos::delete);
        archivos.flush();
        fotos.delete(fila.get());
        fotos.flush();
        List<FotoProyectoJpaEntity> restantes = fotos.deProyecto(proyecto);
        for (int i = 0; i < restantes.size(); i++) {
            restantes.get(i).moverA(i);
        }
    }

    @Override
    public void ordenarFotos(UUID proyecto, List<UUID> nuevoOrden) {
        for (FotoProyectoJpaEntity f : fotos.deProyecto(proyecto)) {
            f.moverA(nuevoOrden.indexOf(f.getId()));
        }
    }

    @Override
    public Optional<byte[]> archivo(UUID foto, boolean chica) {
        return archivos.buscarPorId(foto).map(a -> chica ? a.getChica() : a.getGrande());
    }

    private static Proyecto aDominio(ProyectoJpaEntity e) {
        return new Proyecto(e.getId(), e.getSlug(), e.getCreadoEn(), e.getTipo(), e.getTitulo(), e.getCliente(), e.getResumen(),
                e.getDesafio(), e.getSolucion(), e.getResultado(), Tecnologias.separar(e.getTecnologias()), e.getEnlace(), e.getVideo(),
                e.getFecha(), e.isConsentimiento(), e.isPublicado());
    }
}
