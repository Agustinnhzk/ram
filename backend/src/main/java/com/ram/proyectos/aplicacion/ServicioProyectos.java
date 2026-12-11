package com.ram.proyectos.aplicacion;

import com.ram.archivos.ArchivoSubido;
import com.ram.archivos.ImagenLista;
import com.ram.archivos.Imagenes;
import com.ram.proyectos.DatosProyecto;
import com.ram.proyectos.SinPermisoException;
import com.ram.proyectos.ProyectoNoEncontradoException;
import com.ram.proyectos.ProyectoNuevo;
import com.ram.proyectos.Proyectos;
import com.ram.proyectos.dominio.Proyecto;
import com.ram.usuarios.Rol;
import com.ram.usuarios.SesionActual;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** El portfolio de software (ADR-022). Cargar, editar, publicar y las fotos: solo el Dueño. */
public class ServicioProyectos implements Proyectos {

    static final int FOTOS_MAXIMAS = 8;
    static final int LADO_GRANDE = 1600;
    static final int LADO_CHICA = 600;

    private final ProyectosRepositorio proyectos;
    private final SesionActual sesion;
    private final Clock reloj;
    private final ZoneId zona;

    public ServicioProyectos(ProyectosRepositorio proyectos, SesionActual sesion, Clock reloj, ZoneId zona) {
        this.proyectos = Objects.requireNonNull(proyectos);
        this.sesion = Objects.requireNonNull(sesion);
        this.reloj = Objects.requireNonNull(reloj);
        this.zona = Objects.requireNonNull(zona);
    }

    // ─── Tienda ──────────────────────────────────────────────────────────────────────────────

    @Override
    public List<DatosProyecto> publicados() {
        Map<UUID, List<UUID>> fotos = proyectos.fotosDeTodos();
        return proyectos.todos().stream().filter(Proyecto::publicado)
                .map(t -> aDatos(t, fotos.getOrDefault(t.id(), List.of()))).toList();
    }

    @Override
    public Optional<DatosProyecto> publicado(String slug) {
        return proyectos.porSlug(slug).filter(Proyecto::publicado).map(this::conFotos);
    }

    @Override
    public Optional<byte[]> fotoPublica(UUID foto, boolean chica) {
        boolean deUnPublicado = proyectos.proyectoDeLaFoto(foto).flatMap(proyectos::porId).map(Proyecto::publicado).orElse(false);
        return deUnPublicado ? proyectos.archivo(foto, chica) : Optional.empty();
    }

    // ─── Sistema ─────────────────────────────────────────────────────────────────────────────

    @Override
    public List<DatosProyecto> todos() {
        Map<UUID, List<UUID>> fotos = proyectos.fotosDeTodos();
        return proyectos.todos().stream().map(t -> aDatos(t, fotos.getOrDefault(t.id(), List.of()))).toList();
    }

    @Override
    public Optional<DatosProyecto> obtener(UUID id) {
        return proyectos.porId(id).map(this::conFotos);
    }

    @Override
    public UUID crear(ProyectoNuevo datos) {
        exigirDueno();
        Proyecto nuevo = Proyecto.nuevo(datos, hoy(), reloj.instant(), proyectos::existeSlug);
        proyectos.guardar(nuevo);
        return nuevo.id();
    }

    @Override
    public void editar(UUID id, ProyectoNuevo datos) {
        exigirDueno();
        Proyecto proyecto = buscar(id);
        proyecto.editar(datos, hoy());
        proyectos.guardar(proyecto);
    }

    @Override
    public void borrar(UUID id) {
        exigirDueno();
        buscar(id);
        proyectos.borrar(id);
    }

    @Override
    public UUID agregarFoto(UUID proyecto, ArchivoSubido imagen) {
        exigirDueno();
        buscar(proyecto);
        Objects.requireNonNull(imagen, "Falta la foto");
        if (proyectos.fotosDe(proyecto).size() >= FOTOS_MAXIMAS) {
            throw new IllegalArgumentException("Cada proyecto puede tener hasta " + FOTOS_MAXIMAS + " fotos");
        }
        // Preparar la foto la vuelve a guardar como JPEG sin el EXIF: no queda la ubicación GPS del celular.
        ImagenLista grande = Imagenes.preparar(imagen, LADO_GRANDE);
        ImagenLista chica = Imagenes.preparar(imagen, LADO_CHICA);
        return proyectos.agregarFoto(proyecto, grande, chica);
    }

    @Override
    public void borrarFoto(UUID proyecto, UUID foto) {
        exigirDueno();
        buscar(proyecto);
        if (!proyectos.fotosDe(proyecto).contains(foto)) {
            throw new IllegalArgumentException("Esa foto no es de este proyecto");
        }
        proyectos.borrarFoto(foto);
    }

    @Override
    public void ordenarFotos(UUID proyecto, List<UUID> orden) {
        exigirDueno();
        buscar(proyecto);
        List<UUID> actuales = proyectos.fotosDe(proyecto);
        if (orden == null || orden.size() != actuales.size() || !new HashSet<>(orden).equals(new HashSet<>(actuales))) {
            throw new IllegalArgumentException("El orden tiene que incluir todas las fotos del proyecto, una vez cada una");
        }
        proyectos.ordenarFotos(proyecto, orden);
    }

    @Override
    public Optional<byte[]> foto(UUID foto, boolean chica) {
        return proyectos.archivo(foto, chica);
    }

    // ─── Ayudas ──────────────────────────────────────────────────────────────────────────────

    private Proyecto buscar(UUID id) {
        return proyectos.porId(id).orElseThrow(() -> new ProyectoNoEncontradoException(String.valueOf(id)));
    }

    private void exigirDueno() {
        if (!sesion.requerido().tieneAlgunRol(Rol.DUENO)) {
            throw new SinPermisoException("Solo el dueño puede cargar y publicar proyectos");
        }
    }

    private LocalDate hoy() {
        return LocalDate.ofInstant(reloj.instant(), zona);
    }

    private DatosProyecto conFotos(Proyecto t) {
        return aDatos(t, proyectos.fotosDe(t.id()));
    }

    private static DatosProyecto aDatos(Proyecto p, List<UUID> fotos) {
        return new DatosProyecto(p.id(), p.slug(), p.tipo(), p.titulo(), p.cliente(), p.resumen(), p.desafio(), p.solucion(),
                p.resultado(), p.tecnologias(), p.enlace(), p.video(), p.fecha(), p.consentimiento(), p.publicado(), List.copyOf(fotos));
    }
}
